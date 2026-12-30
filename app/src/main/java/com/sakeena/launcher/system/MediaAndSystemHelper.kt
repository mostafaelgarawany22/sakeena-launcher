package com.sakeena.launcher.system

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import android.view.KeyEvent
import com.sakeena.launcher.notifications.SakinaNotificationListener

data class NowPlayingState(
    val title: String = "",
    val artist: String = "",
    val packageName: String = "",
    val isPlaying: Boolean = false,
    val albumArt: Bitmap? = null,
    val hasActiveSession: Boolean = false
)

data class SystemTelemetry(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val wifiConnected: Boolean = false,
    val ramUsedPercent: Int = 0,
    val ramAvailableGb: Float = 0f,
    val storageFreeGb: Float = 0f,
    val volumePercent: Int = 50
)

/**
 * Real system media controller (MediaSessionManager when Notification Access is granted,
 * with universal AudioManager media key fallback so play/pause/next/prev always work)
 * plus live tablet telemetry for Windows 11 System Tray, Quick Settings, and System Monitor widget.
 */
object MediaAndSystemHelper {

    private fun getActiveController(context: Context): MediaController? {
        if (!SakinaNotificationListener.isEnabled(context)) return null
        return runCatching {
            val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val cn = ComponentName(context, SakinaNotificationListener::class.java)
            val controllers = msm.getActiveSessions(cn)
            controllers.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
                ?: controllers.firstOrNull()
        }.getOrNull()
    }

    fun queryNowPlaying(context: Context): NowPlayingState {
        val controller = getActiveController(context)
        if (controller != null) {
            val meta = controller.metadata
            val state = controller.playbackState
            val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?: ""
            val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                ?: ""
            val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            return NowPlayingState(
                title = title,
                artist = artist,
                packageName = controller.packageName.orEmpty(),
                isPlaying = state?.state == PlaybackState.STATE_PLAYING,
                albumArt = art,
                hasActiveSession = true
            )
        }
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return NowPlayingState(isPlaying = am.isMusicActive, hasActiveSession = false)
    }

    fun playPause(context: Context) {
        val controller = getActiveController(context)
        if (controller != null) {
            val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
            if (playing) controller.transportControls.pause() else controller.transportControls.play()
            return
        }
        dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
    }

    fun skipNext(context: Context) {
        val controller = getActiveController(context)
        if (controller != null) {
            controller.transportControls.skipToNext()
            return
        }
        dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
    }

    fun skipPrevious(context: Context) {
        val controller = getActiveController(context)
        if (controller != null) {
            controller.transportControls.skipToPrevious()
            return
        }
        dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
    }

    private fun dispatchMediaKey(context: Context, keyCode: Int) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val now = SystemClock.uptimeMillis()
            am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0))
            am.dispatchMediaKeyEvent(KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    fun setMusicVolumePercent(context: Context, percent: Int) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt().coerceIn(0, max)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun queryTelemetry(context: Context): SystemTelemetry {
        val batteryIntent = runCatching {
            context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        }.getOrNull()
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val wifi = runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val caps = cm.getNetworkCapabilities(cm.activeNetwork)
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }.getOrDefault(false)

        val (ramPct, ramAvailGb) = runCatching {
            val actMgr = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mi = ActivityManager.MemoryInfo()
            actMgr.getMemoryInfo(mi)
            val used = ((mi.totalMem - mi.availMem).toFloat() / mi.totalMem.coerceAtLeast(1L) * 100f).toInt()
            val availGb = mi.availMem / (1024f * 1024f * 1024f)
            used.coerceIn(0, 100) to availGb
        }.getOrDefault(0 to 0f)

        val freeGb = runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            stat.availableBytes / (1024f * 1024f * 1024f)
        }.getOrDefault(0f)

        val volPct = runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            (cur * 100) / max
        }.getOrDefault(50)

        return SystemTelemetry(
            batteryPercent = pct,
            isCharging = charging,
            wifiConnected = wifi,
            ramUsedPercent = ramPct,
            ramAvailableGb = ramAvailGb,
            storageFreeGb = freeGb,
            volumePercent = volPct
        )
    }
}
