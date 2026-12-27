package com.sakeena.launcher.bridge

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PhoneNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        refreshActive()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        if (instance === this) instance = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        refreshActive()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        refreshActive()
    }

    private fun refreshActive() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        val pm = packageManager
        val list = active
            .filter { sbn ->
                sbn.packageName != packageName &&
                    !sbn.isOngoing &&
                    (sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY) == 0
            }
            .sortedByDescending { it.postTime }
            .take(30)
            .mapNotNull { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                    ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString()?.trim().orEmpty()
                if (title.isBlank() && text.isBlank()) return@mapNotNull null

                val appLabel = runCatching {
                    val info = pm.getApplicationInfo(sbn.packageName, 0)
                    pm.getApplicationLabel(info).toString()
                }.getOrDefault(sbn.packageName.substringAfterLast('.'))

                PhoneNotificationDto(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    appName = appLabel,
                    title = title,
                    text = text,
                    postTime = sbn.postTime,
                    otpCode = OtpExtractor.extract(title, text)
                )
            }
        _notifications.value = list
    }

    fun dismissKey(key: String): Boolean {
        return runCatching {
            cancelNotification(key)
            refreshActive()
            true
        }.getOrDefault(false)
    }

    companion object {
        @Volatile
        private var instance: PhoneNotificationListener? = null

        private val _notifications = MutableStateFlow<List<PhoneNotificationDto>>(emptyList())
        val notifications: StateFlow<List<PhoneNotificationDto>> = _notifications.asStateFlow()

        fun dismissNotification(key: String): Boolean = instance?.dismissKey(key) ?: false

        fun isEnabled(context: Context): Boolean {
            val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
                ?: return false
            val cn = ComponentName(context, PhoneNotificationListener::class.java)
            return flat.split(':').any {
                ComponentName.unflattenFromString(it) == cn
            }
        }
    }
}
