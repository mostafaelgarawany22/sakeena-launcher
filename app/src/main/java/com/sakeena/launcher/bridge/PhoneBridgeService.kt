package com.sakeena.launcher.bridge

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.Uri
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.StatFs
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.webkit.MimeTypeMap
import androidx.core.app.NotificationCompat
import com.sakeena.launcher.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface

data class BridgeServiceState(
    val isRunning: Boolean = false,
    val ipAddress: String = "",
    val port: Int = BridgeConstants.DEFAULT_PORT,
    val pin: String = "",
    val lastEvent: String = "",
    val sharedClipboard: String = ""
)

class PhoneBridgeService : Service(), BridgeBackendDelegate {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var httpServer: BridgeHttpServer? = null
    private var nsdManager: NsdManager? = null
    private var registrationListener: NsdManager.RegistrationListener? = null
    private var currentPin: String = "123456"

    override val rootStorageDir: File
        get() = Environment.getExternalStorageDirectory()

    override val uploadTargetDir: File
        get() = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
            "SakeenaBridge"
        )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        currentPin = intent?.getStringExtra(EXTRA_PIN)?.takeIf { it.isNotBlank() } ?: currentPin
        ensureChannel()
        val ip = detectLocalIpv4()
        startForeground(NOTIF_ID, buildNotification(ip, BridgeConstants.DEFAULT_PORT, currentPin))

        if (httpServer == null) {
            val server = BridgeHttpServer(
                pinProvider = { currentPin },
                delegate = this,
                scope = serviceScope
            )
            val boundPort = server.start(BridgeConstants.DEFAULT_PORT)
            httpServer = server
            registerMdns(boundPort)
            _state.value = _state.value.copy(
                isRunning = true,
                ipAddress = ip,
                port = boundPort,
                pin = currentPin,
                lastEvent = "Bridge ready on $ip:$boundPort"
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm.notify(NOTIF_ID, buildNotification(ip, boundPort, currentPin))
        }

        return START_STICKY
    }

    override fun onDestroy() {
        unregisterMdns()
        httpServer?.stop()
        httpServer = null
        serviceScope.cancel()
        _state.value = _state.value.copy(isRunning = false)
        super.onDestroy()
    }

    private fun registerMdns(port: Int) {
        runCatching {
            val manager = getSystemService(Context.NSD_SERVICE) as NsdManager
            nsdManager = manager
            val info = NsdServiceInfo().apply {
                serviceName = "Sakeena-${Build.MODEL}".replace(" ", "-")
                serviceType = BridgeConstants.SERVICE_TYPE
                setPort(port)
            }
            val listener = object : NsdManager.RegistrationListener {
                override fun onServiceRegistered(serviceInfo: NsdServiceInfo?) {}
                override fun onRegistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {}
                override fun onServiceUnregistered(serviceInfo: NsdServiceInfo?) {}
                override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo?, errorCode: Int) {}
            }
            registrationListener = listener
            manager.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun unregisterMdns() {
        val listener = registrationListener ?: return
        runCatching { nsdManager?.unregisterService(listener) }
        registrationListener = null
    }

    override fun getDeviceInfo(): PhoneDeviceInfo {
        val batteryIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val percent = if (level >= 0 && scale > 0) (level * 100) / scale else 0
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val stat = runCatching { StatFs(rootStorageDir.path) }.getOrNull()
        val freeMb = (stat?.availableBytes ?: 0L) / (1024L * 1024L)
        val totalMb = (stat?.totalBytes ?: 0L) / (1024L * 1024L)
        val audio = getSystemService(Context.AUDIO_SERVICE) as? AudioManager

        return PhoneDeviceInfo(
            model = Build.MODEL,
            manufacturer = Build.MANUFACTURER,
            androidVersion = Build.VERSION.RELEASE,
            batteryPercent = percent,
            isCharging = charging,
            freeStorageMb = freeMb,
            totalStorageMb = totalMb,
            mediaPlaying = audio?.isMusicActive == true,
            ipAddress = detectLocalIpv4(),
            port = httpServer?.boundPort ?: BridgeConstants.DEFAULT_PORT
        )
    }

    override fun getNotifications(): List<PhoneNotificationDto> = PhoneNotificationListener.notifications.value

    override fun dismissNotification(key: String): Boolean = PhoneNotificationListener.dismissNotification(key)

    override fun getClipboard(): ClipboardPayload {
        var text = _state.value.sharedClipboard
        val latch = java.util.concurrent.CountDownLatch(1)
        mainHandler.post {
            runCatching {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()
                if (!clip.isNullOrBlank()) {
                    text = clip
                    _state.value = _state.value.copy(sharedClipboard = clip)
                }
            }
            latch.countDown()
        }
        runCatching { latch.await(400, java.util.concurrent.TimeUnit.MILLISECONDS) }
        return ClipboardPayload(text = text)
    }

    override fun setClipboard(text: String) {
        _state.value = _state.value.copy(sharedClipboard = text)
        mainHandler.post {
            runCatching {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Sakeena Bridge", text))
            }
        }
    }

    override fun getInstalledApps(): List<RemoteAppItem> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .mapNotNull { ri ->
                val pkg = ri.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == packageName) return@mapNotNull null
                RemoteAppItem(
                    label = ri.loadLabel(packageManager).toString(),
                    packageName = pkg
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    override fun launchApp(packageName: String): Boolean {
        return runCatching {
            val launch = packageManager.getLaunchIntentForPackage(packageName) ?: return false
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launch)
            true
        }.getOrDefault(false)
    }

    override fun openUrl(url: String): Boolean {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        return runCatching {
            val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(viewIntent)
            true
        }.getOrDefault(false)
    }

    override fun ringPhone(): Boolean {
        return runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(this, uri)
            ringtone?.play()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400), -1))
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400), -1))
            }
            serviceScope.launch {
                kotlinx.coroutines.delay(3500)
                runCatching { ringtone?.stop() }
            }
            true
        }.getOrDefault(false)
    }

    override fun mediaAction(command: String): Boolean {
        val keyCode = when (command) {
            "play_pause" -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
            "next" -> KeyEvent.KEYCODE_MEDIA_NEXT
            "prev" -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            else -> return false
        }
        return runCatching {
            val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
            audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
            true
        }.getOrDefault(false)
    }

    override fun guessMimeType(file: File): String {
        val ext = file.extension.lowercase()
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
    }

    override fun onActivityEvent(summary: String) {
        _state.value = _state.value.copy(lastEvent = summary)
    }

    private fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Sakeena Honor Bridge",
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(ip: String, port: Int, pin: String): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, PhoneBridgeService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setContentTitle("جسر سكينة يعمل • $ip:$port")
            .setContentText("رمز الربط للتابلت: $pin")
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(android.R.drawable.ic_media_pause, "إيقاف", stopIntent)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "sakeena_bridge_channel"
        private const val NOTIF_ID = 4092
        const val ACTION_STOP = "com.sakeena.launcher.STOP_BRIDGE"
        const val EXTRA_PIN = "extra_pin"

        private val _state = MutableStateFlow(BridgeServiceState())
        val state: StateFlow<BridgeServiceState> = _state.asStateFlow()

        fun updateSharedClipboard(text: String) {
            _state.value = _state.value.copy(sharedClipboard = text)
        }

        fun start(context: Context, pin: String) {
            val intent = Intent(context, PhoneBridgeService::class.java).putExtra(EXTRA_PIN, pin)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            context.startService(Intent(context, PhoneBridgeService::class.java).setAction(ACTION_STOP))
        }

        fun detectLocalIpv4(): String {
            return runCatching {
                NetworkInterface.getNetworkInterfaces()?.toList()
                    ?.filter { it.isUp && !it.isLoopback }
                    ?.sortedByDescending { it.name.startsWith("wlan") || it.name.startsWith("ap") }
                    ?.flatMap { it.inetAddresses.toList() }
                    ?.firstOrNull { addr -> addr is Inet4Address && !addr.isLoopbackAddress }
                    ?.hostAddress
                    ?: "127.0.0.1"
            }.getOrDefault("127.0.0.1")
        }
    }
}
