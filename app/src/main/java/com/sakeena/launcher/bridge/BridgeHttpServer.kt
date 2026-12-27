package com.sakeena.launcher.bridge

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

interface BridgeBackendDelegate {
    val rootStorageDir: File
    val uploadTargetDir: File
    fun getDeviceInfo(): PhoneDeviceInfo
    fun getNotifications(): List<PhoneNotificationDto>
    fun dismissNotification(key: String): Boolean
    fun getClipboard(): ClipboardPayload
    fun setClipboard(text: String)
    fun getInstalledApps(): List<RemoteAppItem>
    fun launchApp(packageName: String): Boolean
    fun openUrl(url: String): Boolean
    fun ringPhone(): Boolean
    fun mediaAction(command: String): Boolean
    fun guessMimeType(file: File): String
    fun onActivityEvent(summary: String)
}

/**
 * Lightweight, streaming HTTP/1.1 local LAN server for Honor 60 <-> Honor Pad X9 sync.
 * Uses zero external web server dependencies and streams file uploads/downloads directly
 * to disk so memory footprint stays minimal even for large files.
 */
class BridgeHttpServer(
    private val pinProvider: () -> String,
    private val delegate: BridgeBackendDelegate,
    private val scope: CoroutineScope
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null

    val boundPort: Int
        get() = serverSocket?.localPort ?: BridgeConstants.DEFAULT_PORT

    fun start(preferredPort: Int = BridgeConstants.DEFAULT_PORT): Int {
        stop()
        val socket = runCatching { ServerSocket(preferredPort) }
            .getOrElse { ServerSocket(0) }
        serverSocket = socket

        acceptJob = scope.launch(Dispatchers.IO) {
            while (isActive && !socket.isClosed) {
                val client = runCatching { socket.accept() }.getOrNull() ?: break
                launch(Dispatchers.IO) {
                    handleClient(client)
                }
            }
        }
        return socket.localPort
    }

    fun stop() {
        acceptJob?.cancel()
        acceptJob = null
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    private fun handleClient(socket: Socket) {
        socket.use { s ->
            s.soTimeout = 25_000
            val input = BufferedInputStream(s.getInputStream())
            val output = BufferedOutputStream(s.getOutputStream())

            val requestLine = readAsciiLine(input) ?: return
            val parts = requestLine.split(' ')
            if (parts.size < 2) return
            val method = parts[0].uppercase()
            val fullTarget = parts[1]

            val headers = mutableMapOf<String, String>()
            while (true) {
                val line = readAsciiLine(input) ?: break
                if (line.isEmpty()) break
                val colon = line.indexOf(':')
                if (colon > 0) {
                    headers[line.substring(0, colon).trim().lowercase()] =
                        line.substring(colon + 1).trim()
                }
            }

            val queryIndex = fullTarget.indexOf('?')
            val path = if (queryIndex >= 0) fullTarget.substring(0, queryIndex) else fullTarget
            val queryParams = if (queryIndex >= 0) parseQuery(fullTarget.substring(queryIndex + 1)) else emptyMap()

            // Public unauthenticated ping for LAN device verification
            if (method == "GET" && path == "/api/ping") {
                val info = delegate.getDeviceInfo()
                writeJson(output, 200, json.encodeToString(PingResponse(true, info.model, info.manufacturer)))
                return
            }

            // All data & control endpoints require 6-digit Pairing PIN
            val expectedPin = pinProvider()
            val providedPin = headers[BridgeConstants.HEADER_TOKEN.lowercase()].orEmpty()
            if (expectedPin.isNotBlank() && providedPin != expectedPin) {
                writeJson(output, 401, json.encodeToString(ActionResponse(false, "Invalid pairing PIN")))
                return
            }

            val contentLength = headers["content-length"]?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L

            when {
                method == "GET" && path == "/api/info" -> {
                    writeJson(output, 200, json.encodeToString(delegate.getDeviceInfo()))
                }

                method == "GET" && path == "/api/notifications" -> {
                    writeJson(output, 200, json.encodeToString(delegate.getNotifications()))
                }

                method == "POST" && path == "/api/notifications/dismiss" -> {
                    val body = readFixedBytes(input, contentLength.coerceAtMost(64_000L))
                    val req = runCatching { json.decodeFromString<ActionRequest>(body) }.getOrNull()
                    val ok = req?.value?.let { delegate.dismissNotification(it) } ?: false
                    writeJson(output, 200, json.encodeToString(ActionResponse(ok)))
                }

                method == "GET" && path == "/api/clipboard" -> {
                    delegate.onActivityEvent("Clipboard synced to tablet")
                    writeJson(output, 200, json.encodeToString(delegate.getClipboard()))
                }

                method == "POST" && path == "/api/clipboard" -> {
                    val body = readFixedBytes(input, contentLength.coerceAtMost(512_000L))
                    val payload = runCatching { json.decodeFromString<ClipboardPayload>(body) }.getOrNull()
                    if (payload != null) {
                        delegate.setClipboard(payload.text)
                        delegate.onActivityEvent("Received clipboard from tablet")
                        writeJson(output, 200, json.encodeToString(ActionResponse(true)))
                    } else {
                        writeJson(output, 400, json.encodeToString(ActionResponse(false, "Bad clipboard JSON")))
                    }
                }

                method == "GET" && path == "/api/files" -> {
                    val requested = queryParams["path"].orEmpty()
                    val dir = resolveSafeFile(requested)
                    if (dir == null || !dir.exists() || !dir.isDirectory) {
                        writeJson(output, 404, json.encodeToString(ActionResponse(false, "Directory unavailable")))
                    } else {
                        val children = (dir.listFiles() ?: emptyArray())
                            .filter { !it.name.startsWith(".") }
                            .sortedWith(compareByDescending<File> { it.isDirectory }.thenByDescending { it.lastModified() })
                            .take(250)
                            .map { f ->
                                RemoteFileItem(
                                    name = f.name,
                                    path = relativePathOf(f),
                                    isDirectory = f.isDirectory,
                                    sizeBytes = if (f.isDirectory) 0L else f.length(),
                                    lastModified = f.lastModified(),
                                    mimeType = if (f.isDirectory) "inode/directory" else delegate.guessMimeType(f)
                                )
                            }
                        val relCurrent = relativePathOf(dir)
                        val parentRel = if (relCurrent.isEmpty()) null else relativePathOf(dir.parentFile ?: delegate.rootStorageDir)
                        writeJson(output, 200, json.encodeToString(RemoteFilesResponse(relCurrent, parentRel, children)))
                    }
                }

                method == "GET" && path == "/api/files/download" -> {
                    val requested = queryParams["path"].orEmpty()
                    val file = resolveSafeFile(requested)
                    if (file == null || !file.exists() || !file.isFile) {
                        writeJson(output, 404, json.encodeToString(ActionResponse(false, "File not found")))
                    } else {
                        delegate.onActivityEvent("Sent file: ${file.name}")
                        streamFileResponse(output, file, delegate.guessMimeType(file))
                    }
                }

                method == "POST" && path == "/api/files/upload" -> {
                    val rawName = headers[BridgeConstants.HEADER_FILENAME.lowercase()]
                        ?.let { runCatching { URLDecoder.decode(it, "UTF-8") }.getOrDefault(it) }
                        ?.ifBlank { null }
                        ?: "tablet_file_${System.currentTimeMillis()}"
                    val safeName = sanitizeFilename(rawName)
                    val targetDir = delegate.uploadTargetDir
                    if (!targetDir.exists()) targetDir.mkdirs()
                    val outFile = uniqueFile(targetDir, safeName)
                    FileOutputStream(outFile).use { fos ->
                        copyExact(input, fos, contentLength)
                    }
                    delegate.onActivityEvent("Received file: ${outFile.name}")
                    writeJson(output, 200, json.encodeToString(ActionResponse(true, outFile.absolutePath)))
                }

                method == "GET" && path == "/api/apps" -> {
                    writeJson(output, 200, json.encodeToString(delegate.getInstalledApps()))
                }

                method == "POST" && path == "/api/actions/launch-app" -> {
                    val body = readFixedBytes(input, contentLength.coerceAtMost(32_000L))
                    val req = runCatching { json.decodeFromString<ActionRequest>(body) }.getOrNull()
                    val ok = req?.value?.let { delegate.launchApp(it) } ?: false
                    if (ok) delegate.onActivityEvent("Opened app: ${req?.value}")
                    writeJson(output, 200, json.encodeToString(ActionResponse(ok)))
                }

                method == "POST" && path == "/api/actions/open-url" -> {
                    val body = readFixedBytes(input, contentLength.coerceAtMost(32_000L))
                    val req = runCatching { json.decodeFromString<ActionRequest>(body) }.getOrNull()
                    val ok = req?.value?.let { delegate.openUrl(it) } ?: false
                    if (ok) delegate.onActivityEvent("Opened link from tablet")
                    writeJson(output, 200, json.encodeToString(ActionResponse(ok)))
                }

                method == "POST" && path == "/api/actions/ring" -> {
                    val ok = delegate.ringPhone()
                    delegate.onActivityEvent("Ring alert from tablet")
                    writeJson(output, 200, json.encodeToString(ActionResponse(ok)))
                }

                method == "POST" && path == "/api/actions/media" -> {
                    val body = readFixedBytes(input, contentLength.coerceAtMost(16_000L))
                    val req = runCatching { json.decodeFromString<ActionRequest>(body) }.getOrNull()
                    val ok = req?.value?.let { delegate.mediaAction(it) } ?: false
                    writeJson(output, 200, json.encodeToString(ActionResponse(ok)))
                }

                else -> {
                    writeJson(output, 404, json.encodeToString(ActionResponse(false, "Unknown route")))
                }
            }
        }
    }

    private fun resolveSafeFile(requestedPath: String): File? {
        val rootCanonical = runCatching { delegate.rootStorageDir.canonicalFile }.getOrNull() ?: return null
        val mapped = when (requestedPath.trim()) {
            "", "@root" -> rootCanonical
            "@downloads" -> File(rootCanonical, "Download")
            "@documents" -> File(rootCanonical, "Documents")
            "@pictures" -> File(rootCanonical, "Pictures")
            else -> File(rootCanonical, requestedPath.trimStart('/'))
        }
        val candidate = runCatching { mapped.canonicalFile }.getOrNull() ?: return null
        return if (candidate == rootCanonical || candidate.path.startsWith(rootCanonical.path + File.separator)) {
            candidate
        } else {
            null
        }
    }

    private fun relativePathOf(file: File): String {
        val rootPath = runCatching { delegate.rootStorageDir.canonicalPath }.getOrDefault(delegate.rootStorageDir.path)
        val filePath = runCatching { file.canonicalPath }.getOrDefault(file.path)
        return if (filePath == rootPath) "" else filePath.removePrefix(rootPath).trimStart(File.separatorChar)
    }

    private fun sanitizeFilename(name: String): String {
        return name.replace(Regex("""[/\\:*?"<>|]"""), "_").take(120).ifBlank { "file.bin" }
    }

    private fun uniqueFile(dir: File, name: String): File {
        var f = File(dir, name)
        if (!f.exists()) return f
        val dot = name.lastIndexOf('.')
        val base = if (dot > 0) name.substring(0, dot) else name
        val ext = if (dot > 0) name.substring(dot) else ""
        var i = 1
        while (f.exists()) {
            f = File(dir, "${base}_$i$ext")
            i++
        }
        return f
    }

    private fun readAsciiLine(input: InputStream): String? {
        val buf = ByteArrayOutputStream()
        var b = input.read()
        if (b == -1) return null
        while (b != -1) {
            if (b == '\n'.code) break
            if (b != '\r'.code) buf.write(b)
            b = input.read()
        }
        return buf.toString(StandardCharsets.UTF_8.name())
    }

    private fun readFixedBytes(input: InputStream, length: Long): String {
        if (length <= 0) return ""
        val out = ByteArrayOutputStream(length.toInt())
        copyExact(input, out, length)
        return out.toString(StandardCharsets.UTF_8.name())
    }

    private fun copyExact(input: InputStream, output: java.io.OutputStream, totalBytes: Long) {
        val buffer = ByteArray(16 * 1024)
        var remaining = totalBytes
        while (remaining > 0) {
            val toRead = minOf(buffer.size.toLong(), remaining).toInt()
            val n = input.read(buffer, 0, toRead)
            if (n <= 0) break
            output.write(buffer, 0, n)
            remaining -= n
        }
        output.flush()
    }

    private fun parseQuery(query: String): Map<String, String> {
        if (query.isBlank()) return emptyMap()
        return query.split('&').mapNotNull { pair ->
            val idx = pair.indexOf('=')
            if (idx <= 0) return@mapNotNull null
            val k = runCatching { URLDecoder.decode(pair.substring(0, idx), "UTF-8") }.getOrDefault("")
            val v = runCatching { URLDecoder.decode(pair.substring(idx + 1), "UTF-8") }.getOrDefault("")
            k to v
        }.toMap()
    }

    private fun writeJson(output: BufferedOutputStream, statusCode: Int, jsonText: String) {
        val bytes = jsonText.toByteArray(StandardCharsets.UTF_8)
        val statusText = when (statusCode) {
            200 -> "OK"
            400 -> "Bad Request"
            401 -> "Unauthorized"
            404 -> "Not Found"
            else -> "Error"
        }
        val header = buildString {
            append("HTTP/1.1 $statusCode $statusText\r\n")
            append("Content-Type: application/json; charset=utf-8\r\n")
            append("Content-Length: ${bytes.size}\r\n")
            append("Connection: close\r\n\r\n")
        }
        output.write(header.toByteArray(StandardCharsets.US_ASCII))
        output.write(bytes)
        output.flush()
    }

    private fun streamFileResponse(output: BufferedOutputStream, file: File, mimeType: String) {
        val header = buildString {
            append("HTTP/1.1 200 OK\r\n")
            append("Content-Type: $mimeType\r\n")
            append("Content-Length: ${file.length()}\r\n")
            append("Connection: close\r\n\r\n")
        }
        output.write(header.toByteArray(StandardCharsets.US_ASCII))
        FileInputStream(file).use { fis ->
            val buf = ByteArray(32 * 1024)
            while (true) {
                val n = fis.read(buf)
                if (n <= 0) break
                output.write(buf, 0, n)
            }
        }
        output.flush()
    }
}
