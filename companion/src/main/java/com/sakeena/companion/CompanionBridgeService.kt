package com.sakeena.companion

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.sakeena.companion.ws.CompanionNotificationPayload
import com.sakeena.companion.ws.CompanionWebSocketServer
import com.sakeena.companion.ws.ReceivedItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class CompanionBridgeService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopServer()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val token = intent?.getStringExtra(EXTRA_TOKEN).orEmpty().ifBlank { "123456" }
        val port = intent?.getIntExtra(EXTRA_PORT, CompanionWebSocketServer.DEFAULT_PORT)
            ?: CompanionWebSocketServer.DEFAULT_PORT

        createChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle(getString(R.string.notif_running_title))
            .setContentText(getString(R.string.notif_running_text, port))
            .setOngoing(true)
            .build()
        startForeground(NOTIF_ID, notification)

        startServer(port, token)
        return START_STICKY
    }

    override fun onDestroy() {
        stopServer()
        super.onDestroy()
    }

    private fun startServer(port: Int, token: String) {
        stopServer()
        val srv = CompanionWebSocketServer(
            port = port,
            pairingToken = token,
            currentNotificationsProvider = { CompanionNotificationListener.notifications.value },
            onClientCountChanged = { count -> _connectedClients.value = count },
            onIncomingShare = { text ->
                recordIncoming("share", text)
            },
            onIncomingClipboard = { text ->
                recordIncoming("clipboard", text)
                runCatching {
                    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Sakina", text))
                }
            }
        )
        runCatching {
            srv.start()
            server = srv
            _running.value = true
        }.onFailure {
            _running.value = false
        }
    }

    private fun recordIncoming(type: String, text: String) {
        val next = listOf(
            ReceivedItem(UUID.randomUUID().toString(), type, text, System.currentTimeMillis())
        ) + _receivedItems.value
        _receivedItems.value = next.take(30)
    }

    private fun stopServer() {
        runCatching { server?.stop() }
        server = null
        _running.value = false
        _connectedClients.value = 0
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.notif_channel_desc)
            }
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        const val ACTION_START = "com.sakeena.companion.START"
        const val ACTION_STOP = "com.sakeena.companion.STOP"
        const val EXTRA_TOKEN = "token"
        const val EXTRA_PORT = "port"
        private const val CHANNEL_ID = "sakina_companion_bridge"
        private const val NOTIF_ID = 4102

        @Volatile
        private var server: CompanionWebSocketServer? = null

        private val _running = MutableStateFlow(false)
        val running: StateFlow<Boolean> = _running.asStateFlow()

        private val _connectedClients = MutableStateFlow(0)
        val connectedClients: StateFlow<Int> = _connectedClients.asStateFlow()

        private val _receivedItems = MutableStateFlow<List<ReceivedItem>>(emptyList())
        val receivedItems: StateFlow<List<ReceivedItem>> = _receivedItems.asStateFlow()

        fun broadcastLatest(items: List<CompanionNotificationPayload>) {
            server?.broadcastNotifications(items)
        }

        fun pushClipboard(text: String) {
            server?.broadcastClipboard(text)
        }
    }
}
