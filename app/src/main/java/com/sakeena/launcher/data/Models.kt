package com.sakeena.launcher.data

import kotlinx.serialization.Serializable

@Serializable
enum class AppMode {
    TABLET_LAUNCHER,
    PHONE_BRIDGE
}

@Serializable
enum class ThemePreset {
    DARK_GLASS,
    CALM_LIGHT,
    PURE_BLACK,
    EMERALD_MIST
}

@Serializable
enum class AppLanguage {
    AR,
    EN
}

@Serializable
enum class TaskPriority {
    NORMAL,
    HIGH,
    FOCUS
}

@Serializable
data class TaskItem(
    val id: String,
    val title: String,
    val done: Boolean = false,
    val priority: TaskPriority = TaskPriority.NORMAL,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class QuickNote(
    val id: String,
    val title: String,
    val body: String,
    val pinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class ScheduleBlock(
    val id: String,
    val title: String,
    val startTime: String, // "09:30"
    val endTime: String = "",
    val tag: String = "",
    val isFromCalendar: Boolean = false
)

@Serializable
data class PairedPhoneConfig(
    val host: String = "",
    val port: Int = 8765,
    val pin: String = "",
    val deviceName: String = "Honor 60",
    val autoConnect: Boolean = true
)

@Serializable
data class WellnessState(
    val dateKey: String = "",
    val waterCups: Int = 0,
    val waterGoal: Int = 8,
    val focusSessionsToday: Int = 0,
    val tasbihCount: Int = 0,
    val eyeRestEnabled: Boolean = true,
    val waterReminderEnabled: Boolean = true,
    val companionEnabled: Boolean = true,
    val dhikrIntervalMinutes: Int = 2
)

@Serializable
data class LauncherPreferences(
    val modeConfigured: Boolean = false,
    val appMode: AppMode = AppMode.TABLET_LAUNCHER,
    val theme: ThemePreset = ThemePreset.DARK_GLASS,
    val language: AppLanguage = AppLanguage.AR,
    val cityId: String = "cairo",
    val useSystemWallpaper: Boolean = false,
    val pinnedPackages: List<String> = emptyList(),
    val pairedPhone: PairedPhoneConfig = PairedPhoneConfig(),
    val wellness: WellnessState = WellnessState(),
    val bridgePin: String = ""
)
