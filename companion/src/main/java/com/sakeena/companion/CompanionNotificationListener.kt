package com.sakeena.companion

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.sakeena.companion.ws.CompanionNotificationPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Listens for active phone notifications and feeds CompanionBridgeState
 * so the foreground WebSocket server forwards them to the paired Sakina tablet.
 */
class CompanionNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        publishSnapshot()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        publishSnapshot()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        publishSnapshot()
    }

    private fun publishSnapshot() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        val pm = packageManager
        val items = active
            .filter { sbn ->
                sbn.packageName != packageName &&
                    !sbn.isOngoing &&
                    (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY) == 0
            }
            .sortedByDescending { it.postTime }
            .mapNotNull { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                    ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()
                if (title.isBlank() && text.isBlank()) return@mapNotNull null
                val appName = runCatching {
                    pm.getApplicationLabel(pm.getApplicationInfo(sbn.packageName, 0)).toString()
                }.getOrDefault(sbn.packageName.substringAfterLast('.'))
                CompanionNotificationPayload(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    appName = appName,
                    title = title,
                    text = text,
                    postTime = sbn.postTime
                )
            }
            .take(30)

        _notifications.value = items
        CompanionBridgeService.broadcastLatest(items)
    }

    companion object {
        private val _notifications = MutableStateFlow<List<CompanionNotificationPayload>>(emptyList())
        val notifications: StateFlow<List<CompanionNotificationPayload>> = _notifications.asStateFlow()

        fun isEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
                ?: return false
            val cn = ComponentName(context, CompanionNotificationListener::class.java)
            return enabled.split(':').any { ComponentName.unflattenFromString(it) == cn }
        }
    }
}
