package com.sakeena.companion.ws

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.EOFException
import java.io.OutputStream
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.security.MessageDigest
import java.util.Base64
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Serializable
data class CompanionNotificationPayload(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTime: Long
)

@Serializable
data class CompanionEnvelope(
    val type: String,
    val text: String = "",
    val items: List<CompanionNotificationPayload> = emptyList()
)

data class ReceivedItem(
    val id: String,
    val type: String,
    val text: String,
    val timestamp: Long
)

/**
 * Lightweight RFC 6455 WebSocket server running on the paired phone over local Wi-Fi.
 * Authenticates connecting tablets with X-Sakina-Token (or ?token=...) and broadcasts
 * live phone notification snapshots plus receives "Send to Phone" & clipboard stub payloads.
 */
class CompanionWebSocketServer(
    private val port: Int = DEFAULT_PORT,
    private val pairingToken: String = "123456",
    private val currentNotificationsProvider: () -> List<CompanionNotificationPayload>,
    private val onClientCountChanged: (Int) -> Unit = {},
    private val onIncomingShare: (String) -> Unit = {},
    private val onIncomingClipboard: (String) -> Unit = {}
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val running = AtomicBoolean(false)
    private val executor = Executors.newCachedThreadPool { r ->
        Thread(r, "sakina-companion-ws").apply { isDaemon = true }
    }
    private val clients = CopyOnWriteArrayList<ClientSession>()

    @Volatile
    private var serverSocket: ServerSocket? = null

    val actualPort: Int
        get() = serverSocket?.localPort ?: port

    val isRunning: Boolean
        get() = running.get()

    val connectedClients: Int
        get() = clients.size

    fun start() {
        if (!running.compareAndSet(false, true)) return
        val ss = ServerSocket(port)
        serverSocket = ss
        executor.execute {
            while (running.get()) {
                val sock = runCatching { ss.accept() }.getOrNull() ?: break
                executor.execute { handleClient(sock) }
            }
        }
    }

    fun stop() {
        if (!running.compareAndSet(true, false)) return
        runCatching { serverSocket?.close() }
        serverSocket = null
        clients.forEach { it.close() }
        clients.clear()
        onClientCountChanged(0)
        executor.shutdownNow()
    }

    fun broadcastNotifications(items: List<CompanionNotificationPayload>) {
        val frame = json.encodeToString(CompanionEnvelope(type = "notifications", items = items))
        broadcastText(frame)
    }

    fun broadcastClipboard(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val frame = json.encodeToString(CompanionEnvelope(type = "clipboard", text = clean))
        broadcastText(frame)
    }

    private fun broadcastText(message: String) {
        val dead = mutableListOf<ClientSession>()
        for (client in clients) {
            if (!client.sendText(message)) {
                dead.add(client)
            }
        }
        if (dead.isNotEmpty()) {
            clients.removeAll(dead.toSet())
            onClientCountChanged(clients.size)
        }
    }

    private fun handleClient(socket: Socket) {
        socket.tcpNoDelay = true
        val input = BufferedInputStream(socket.getInputStream())
        val output = socket.getOutputStream()

        val req = readHttpHandshake(input)
        if (req == null) {
            runCatching { socket.close() }
            return
        }

        val expectedToken = pairingToken.trim()
        val suppliedToken = req.headers["x-sakina-token"] ?: req.queryToken
        if (expectedToken.isNotEmpty() && suppliedToken != expectedToken) {
            runCatching {
                output.write(
                    "HTTP/1.1 401 Unauthorized\r\nContent-Length: 0\r\nConnection: close\r\n\r\n"
                        .toByteArray(Charsets.US_ASCII)
                )
                output.flush()
            }
            runCatching { socket.close() }
            return
        }

        val wsKey = req.headers["sec-websocket-key"]
        if (wsKey.isNullOrBlank()) {
            runCatching {
                output.write(
                    "HTTP/1.1 400 Bad Request\r\nContent-Length: 0\r\nConnection: close\r\n\r\n"
                        .toByteArray(Charsets.US_ASCII)
                )
                output.flush()
            }
            runCatching { socket.close() }
            return
        }

        val accept = computeAcceptKey(wsKey)
        val response = buildString {
            append("HTTP/1.1 101 Switching Protocols\r\n")
            append("Upgrade: websocket\r\n")
            append("Connection: Upgrade\r\n")
            append("Sec-WebSocket-Accept: ").append(accept).append("\r\n\r\n")
        }
        runCatching {
            output.write(response.toByteArray(Charsets.US_ASCII))
            output.flush()
        }.onFailure {
            runCatching { socket.close() }
            return
        }

        val session = ClientSession(socket, output)
        clients.add(session)
        onClientCountChanged(clients.size)

        // Immediately send current phone notifications snapshot upon connection
        val initial = json.encodeToString(
            CompanionEnvelope(type = "notifications", items = currentNotificationsProvider())
        )
        session.sendText(initial)

        val dis = DataInputStream(input)
        try {
            while (running.get() && !socket.isClosed) {
                val b0 = try {
                    dis.readUnsignedByte()
                } catch (_: EOFException) {
                    break
                }
                val b1 = dis.readUnsignedByte()
                val opcode = b0 and 0x0F
                val masked = (b1 and 0x80) != 0
                var len = (b1 and 0x7F).toLong()
                if (len == 126L) {
                    len = dis.readUnsignedShort().toLong()
                } else if (len == 127L) {
                    len = dis.readLong()
                }
                if (len < 0L || len > MAX_FRAME_BYTES) break

                val mask = if (masked) ByteArray(4).also { dis.readFully(it) } else null
                val payload = ByteArray(len.toInt())
                dis.readFully(payload)
                if (mask != null) {
                    for (i in payload.indices) {
                        payload[i] = (payload[i].toInt() xor mask[i % 4].toInt()).toByte()
                    }
                }

                when (opcode) {
                    0x1 -> { // Text frame
                        val text = payload.toString(Charsets.UTF_8)
                        val env = runCatching { json.decodeFromString<CompanionEnvelope>(text) }.getOrNull()
                        when (env?.type) {
                            "share" -> if (env.text.isNotBlank()) onIncomingShare(env.text)
                            "clipboard" -> if (env.text.isNotBlank()) onIncomingClipboard(env.text)
                        }
                    }

                    0x8 -> { // Close frame
                        session.sendControlFrame(0x8, ByteArray(0))
                        break
                    }

                    0x9 -> { // Ping -> reply Pong
                        session.sendControlFrame(0xA, payload)
                    }

                    0xA -> Unit // Pong
                }
            }
        } catch (_: Exception) {
            // Client disconnected
        } finally {
            clients.remove(session)
            session.close()
            onClientCountChanged(clients.size)
        }
    }

    private data class HandshakeRequest(
        val headers: Map<String, String>,
        val queryToken: String?
    )

    private fun readHttpHandshake(input: BufferedInputStream): HandshakeRequest? {
        val raw = ByteArrayOutputStream()
        var state = 0
        while (raw.size() < 8192) {
            val b = input.read()
            if (b == -1) return null
            raw.write(b)
            state = when {
                state == 0 && b == '\r'.code -> 1
                state == 1 && b == '\n'.code -> 2
                state == 2 && b == '\r'.code -> 3
                state == 3 && b == '\n'.code -> 4
                else -> 0
            }
            if (state == 4) break
        }
        val text = raw.toString(Charsets.ISO_8859_1.name())
        val lines = text.split("\r\n").filter { it.isNotBlank() }
        if (lines.isEmpty()) return null

        val path = lines.first().split(' ').getOrNull(1).orEmpty()
        val queryToken = path.substringAfter('?', "").split('&').firstNotNullOfOrNull { pair ->
            val eq = pair.indexOf('=')
            if (eq > 0 && pair.substring(0, eq) == "token") {
                runCatching { URLDecoder.decode(pair.substring(eq + 1), "UTF-8") }.getOrNull()
            } else null
        }

        val headers = mutableMapOf<String, String>()
        lines.drop(1).forEach { line ->
            val colon = line.indexOf(':')
            if (colon > 0) {
                headers[line.substring(0, colon).trim().lowercase()] = line.substring(colon + 1).trim()
            }
        }
        return HandshakeRequest(headers, queryToken)
    }

    private class ClientSession(
        private val socket: Socket,
        private val out: OutputStream
    ) {
        @Synchronized
        fun sendText(text: String): Boolean =
            sendFrame(0x1, text.toByteArray(Charsets.UTF_8))

        @Synchronized
        fun sendControlFrame(opcode: Int, payload: ByteArray): Boolean =
            sendFrame(opcode, payload)

        private fun sendFrame(opcode: Int, payload: ByteArray): Boolean {
            return runCatching {
                val header = ByteArrayOutputStream(10)
                header.write(0x80 or (opcode and 0x0F))
                val len = payload.size
                when {
                    len < 126 -> header.write(len)
                    len <= 0xFFFF -> {
                        header.write(126)
                        header.write((len ushr 8) and 0xFF)
                        header.write(len and 0xFF)
                    }

                    else -> {
                        header.write(127)
                        val l = len.toLong()
                        for (shift in 56 downTo 0 step 8) {
                            header.write(((l ushr shift) and 0xFFL).toInt())
                        }
                    }
                }
                out.write(header.toByteArray())
                out.write(payload)
                out.flush()
                true
            }.getOrDefault(false)
        }

        fun close() {
            runCatching { socket.close() }
        }
    }

    companion object {
        const val DEFAULT_PORT = 8766
        private const val WS_MAGIC_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"
        private const val MAX_FRAME_BYTES = 2 * 1024 * 1024L

        fun computeAcceptKey(clientKey: String): String {
            val sha1 = MessageDigest.getInstance("SHA-1")
                .digest((clientKey.trim() + WS_MAGIC_GUID).toByteArray(Charsets.US_ASCII))
            return Base64.getEncoder().encodeToString(sha1)
        }
    }
}
