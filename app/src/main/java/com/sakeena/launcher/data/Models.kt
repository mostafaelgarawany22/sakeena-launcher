package com.sakeena.launcher.data

import kotlinx.serialization.Serializable

@Serializable
enum class ThemePreset {
    DARK_GLASS,
    CALM_LIGHT,
    PURE_BLACK,
    EMERALD_MIST,
    WARM_SAND,
    MIDNIGHT_LAVENDER,
    OCEAN_DUSK,
    SOFT_SAKURA,
    AMBER_COFFEE,
    SAGE_PAPER
}

@Serializable
enum class AccentOverride {
    THEME_DEFAULT,
    TEAL,
    GOLD,
    SKY,
    LAVENDER,
    ROSE,
    EMERALD,
    CORAL,
    INDIGO
}

@Serializable
enum class WallpaperPreset {
    THEME_GRADIENT,
    AURORA_DAWN,
    CALM_DUNES,
    MISTY_PEAKS,
    ISLAMIC_GEOMETRIC,
    STARRY_NIGHT,
    OCEAN_SILK,
    BOTANICAL_LIGHT,
    CUSTOM_PHOTO,
    SYSTEM_WALLPAPER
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
    val startTime: String,
    val endTime: String = "",
    val tag: String = "",
    val isFromCalendar: Boolean = false
)

@Serializable
data class LocalFileItem(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModified: Long,
    val mimeType: String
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
    val dhikrIntervalMinutes: Int = 2
)

@Serializable
data class LauncherPreferences(
    val theme: ThemePreset = ThemePreset.DARK_GLASS,
    val accentOverride: AccentOverride = AccentOverride.THEME_DEFAULT,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.AURORA_DAWN,
    val customWallpaperPath: String = "",
    val wallpaperDim: Float = 0.25f,
    val cardOpacity: Float = 0.78f,
    val language: AppLanguage = AppLanguage.AR,
    val cityId: String = "cairo",
    val pinnedPackages: List<String> = emptyList(),
    val wellness: WellnessState = WellnessState()
)
