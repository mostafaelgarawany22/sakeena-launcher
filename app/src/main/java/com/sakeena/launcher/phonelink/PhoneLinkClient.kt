package com.sakeena.launcher.phonelink

import com.sakeena.launcher.notifications.ActiveNotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

enum class PhoneLinkState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

@Serializable
data class WireNotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val postTime: Long
)

@Serializable
data class PhoneLinkEnvelope(
    val type: String,
    val text: String = "",
    val items: List<WireNotificationItem> = emptyList()
)

object PhoneLinkProtocol {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encodeShare(text: String): String =
        json.encodeToString(PhoneLinkEnvelope(type = "share", text = text))

    fun encodeClipboard(text: String): String =
        json.encodeToString(PhoneLinkEnvelope(type = "clipboard", text = text))

    fun decode(raw: String): PhoneLinkEnvelope? =
        runCatching { json.decodeFromString<PhoneLinkEnvelope>(raw) }.getOrNull()
}

/**
 * Optional tablet-side WebSocket client for pairing with the Sakina Companion phone app.
 * Never opens a socket unless explicitly enabled and connected by the user.
 */
object PhoneLinkClient {

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .pingInterval(20, TimeUnit.SECONDS)
        .build()

    @Volatile
    private var socket: WebSocket? = null

    private val _state = MutableStateFlow(PhoneLinkState.DISCONNECTED)
    val state: StateFlow<PhoneLinkState> = _state.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private val _mirroredNotifications = MutableStateFlow<List<ActiveNotificationItem>>(emptyList())
    val mirroredNotifications: StateFlow<List<ActiveNotificationItem>> = _mirroredNotifications.asStateFlow()

    private val _lastReceivedClipboard = MutableStateFlow<String?>(null)
    val lastReceivedClipboard: StateFlow<String?> = _lastReceivedClipboard.asStateFlow()

    fun connect(wsUrl: String, pairingToken: String) {
        val cleanUrl = wsUrl.trim()
        if (!cleanUrl.startsWith("ws://", ignoreCase = true) && !cleanUrl.startsWith("wss://", ignoreCase = true)) {
            _state.value = PhoneLinkState.ERROR
            _lastError.value = "ws://..."
            return
        }
        disconnect()
        _state.value = PhoneLinkState.CONNECTING
        _lastError.value = null

        val request = runCatching {
            Request.Builder()
                .url(cleanUrl)
                .apply {
                    if (pairingToken.isNotBlank()) {
                        header("X-Sakina-Token", pairingToken.trim())
                    }
                }
                .build()
        }.getOrElse { err ->
            _state.value = PhoneLinkState.ERROR
            _lastError.value = err.message ?: "URL"
            return
        }

        socket = okHttp.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (socket === webSocket) {
                    _state.value = PhoneLinkState.CONNECTED
                    _lastError.value = null
                }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                val env = PhoneLinkProtocol.decode(text) ?: return
                when (env.type) {
                    "notifications" -> {
                        _mirroredNotifications.value = env.items.map { item ->
                            ActiveNotificationItem(
                                key = "phone_${item.key}",
                                packageName = item.packageName,
                                appName = item.appName,
                                title = item.title,
                                text = item.text,
                                postTime = item.postTime,
                                fromPhone = true
                            )
                        }
                    }

                    "clipboard" -> {
                        if (env.text.isNotBlank()) {
                            _lastReceivedClipboard.value = env.text
                        }
                    }
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
                if (socket === webSocket) {
                    socket = null
                    _state.value = PhoneLinkState.DISCONNECTED
                    _mirroredNotifications.value = emptyList()
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (socket === webSocket) {
                    socket = null
                    _state.value = PhoneLinkState.DISCONNECTED
                    _mirroredNotifications.value = emptyList()
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (socket === webSocket) {
                    socket = null
                    _state.value = PhoneLinkState.ERROR
                    _lastError.value = response?.code?.let { "HTTP $it" } ?: (t.message ?: "IO")
                    _mirroredNotifications.value = emptyList()
                }
            }
        })
    }

    fun disconnect() {
        val current = socket
        socket = null
        runCatching { current?.close(1000, "User disconnect") }
        _state.value = PhoneLinkState.DISCONNECTED
        _lastError.value = null
        _mirroredNotifications.value = emptyList()
    }

    fun sendShare(text: String): Boolean {
        val clean = text.trim()
        val ws = socket ?: return false
        if (clean.isEmpty() || _state.value != PhoneLinkState.CONNECTED) return false
        return ws.send(PhoneLinkProtocol.encodeShare(clean))
    }

    fun sendClipboardStub(text: String): Boolean {
        val clean = text.trim()
        val ws = socket ?: return false
        if (clean.isEmpty() || _state.value != PhoneLinkState.CONNECTED) return false
        return ws.send(PhoneLinkProtocol.encodeClipboard(clean))
    }
}
