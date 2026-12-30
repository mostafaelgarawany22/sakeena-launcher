package com.sakeena.launcher.data

import com.sakeena.core.ui.FontChoice
import com.sakeena.core.ui.ThemeConfig
import kotlinx.serialization.Serializable

@Serializable
enum class SideBoardEdge {
    RIGHT,
    LEFT,
    HIDDEN
}

@Serializable
data class GridConfig(
    val desktopCols: Int = 7,
    val desktopRows: Int = 5,
    val drawerCols: Int = 6,
    val drawerRows: Int = 5,
    val iconSizeDp: Int = 50,
    val labelSizeSp: Int = 12,
    val showLabels: Boolean = true,
    val dockMaxIcons: Int = 7,
    val dockAutoHide: Boolean = false,
    val centerTaskbarIcons: Boolean = true,
    val floatingTaskbar: Boolean = false,
    val lockDesktop: Boolean = false,
    val sideBoardEdge: SideBoardEdge = SideBoardEdge.RIGHT,
    val sideBoardHandleAlpha: Float = 0.86f
)

@Serializable
enum class WallpaperCropMode {
    FILL,
    FIT
}

@Serializable
enum class WallpaperPreset {
    WIN11_BLOOM_DARK,
    SAKINA_EMERALD_BLOOM,
    WIN11_BLOOM_LIGHT,
    MIDNIGHT_AURORA,
    WARM_SAND_HORIZON,
    OCEAN_DEEP_GLASS,
    ROSE_QUARTZ_BLOOM,
    ROYAL_GOLD_NOIR,
    FOREST_MIST_CALM,
    CUSTOM_GRADIENT
}

@Serializable
data class WallpaperConfig(
    val preset: WallpaperPreset = WallpaperPreset.WIN11_BLOOM_DARK,
    val customStartHex: String = "#061634",
    val customEndHex: String = "#0F766E",
    val customImagePath: String = "",
    val useSystemWallpaper: Boolean = false,
    val cropMode: WallpaperCropMode = WallpaperCropMode.FILL,
    val scrollWithPages: Boolean = true,
    val ambientMotion: Boolean = true,
    val blurDp: Float = 0f,
    val dimAlpha: Float = 0.08f
)

@Serializable
enum class ClockStyle {
    WIN11_HERO,
    NOVA_GLASS_PILL,
    ANALOG_CLASSIC,
    FLIP_CLOCK,
    VERTICAL_EDITORIAL,
    NEON_CYBER,
    CALLIGRAPHY_SAKINA,
    MINIMAL_RING,
    SPLIT_DUOTONE,
    KUFI_GEOMETRIC,
    BINARY_MATRIX,
    GLASS_DIGITAL_WIDE
}

@Serializable
data class ClockConfig(
    val style: ClockStyle = ClockStyle.WIN11_HERO,
    val fontChoice: FontChoice = FontChoice.PLAYFAIR_DISPLAY,
    val scale: Float = 1.0f,
    val showSeconds: Boolean = false,
    val use24Hour: Boolean = true,
    val transparentBackground: Boolean = true,
    val customColorHex: String = "#F8FAFC",
    val secondaryColorHex: String = "#60CDFF",
    val useAccentColor: Boolean = false
)

@Serializable
enum class DesktopItemType {
    APP_SHORTCUT,
    FOLDER,
    BUILTIN_CLOCK,
    BUILTIN_MUSIC,
    BUILTIN_NOTES,
    BUILTIN_POMODORO,
    BUILTIN_CALCULATOR,
    BUILTIN_TASKS,
    BUILTIN_SYSTEM,
    BUILTIN_FOCUS,
    BUILTIN_WEATHER,
    BUILTIN_ADHKAR,
    BUILTIN_PRAYER,
    ANDROID_WIDGET
}

@Serializable
data class DesktopItem(
    val id: String,
    val type: DesktopItemType,
    val page: Int = 0,
    val col: Int = 0,
    val row: Int = 0,
    val spanX: Int = 1,
    val spanY: Int = 1,
    val packageName: String = "",
    val folderId: String = "",
    val label: String = "",
    val appWidgetId: Int = -1
)

@Serializable
data class AppFolder(
    val id: String,
    val name: String,
    val packages: List<String> = emptyList()
)

@Serializable
data class IconOverrideEntry(
    val iconPackPackage: String = "",
    val drawableName: String = ""
)

@Serializable
enum class GestureActionType {
    NONE,
    OPEN_DRAWER,
    OPEN_RECENTS,
    OPEN_FOCUS_SCREEN,
    OPEN_SEARCH,
    OPEN_VOICE_ASSISTANT,
    EXPAND_NOTIFICATIONS,
    OPEN_SETTINGS,
    LAUNCH_APP
}

@Serializable
data class GestureBinding(
    val action: GestureActionType = GestureActionType.NONE,
    val targetPackage: String = ""
)

@Serializable
data class GestureConfig(
    val swipeUp: GestureBinding = GestureBinding(GestureActionType.NONE),
    val swipeDown: GestureBinding = GestureBinding(GestureActionType.EXPAND_NOTIFICATIONS),
    val twoFingerSwipe: GestureBinding = GestureBinding(GestureActionType.OPEN_RECENTS),
    val doubleTap: GestureBinding = GestureBinding(GestureActionType.OPEN_FOCUS_SCREEN),
    val longPress: GestureBinding = GestureBinding(GestureActionType.NONE)
)

@Serializable
enum class VoiceBackendType {
    LOCAL_STUB,
    HTTP
}

@Serializable
data class VoiceConfig(
    val showFloatingMic: Boolean = true,
    val languageTag: String = "ar-EG",
    val backendType: VoiceBackendType = VoiceBackendType.LOCAL_STUB,
    val httpEndpoint: String = "",
    val httpApiKey: String = ""
)

@Serializable
data class PhoneLinkConfig(
    val enabled: Boolean = false,
    val wsUrl: String = "",
    val pairingToken: String = "123456"
)

@Serializable
data class SpiritualConfig(
    val showTopAdhkarBanner: Boolean = true,
    val showInFocusScreen: Boolean = true,
    val cityId: String = "cairo",
    val tasbihCount: Int = 0,
    val tasbihPhraseIndex: Int = 0
)

@Serializable
data class QuickTaskItem(
    val id: String,
    val title: String,
    val done: Boolean = false
)

@Serializable
data class MiniAppsState(
    val stickyNoteText: String = "",
    val tasks: List<QuickTaskItem> = emptyList()
)

@Serializable
data class LauncherConfig(
    val configVersion: Int = 5,
    val theme: ThemeConfig = ThemeConfig(),
    val grid: GridConfig = GridConfig(),
    val wallpaper: WallpaperConfig = WallpaperConfig(),
    val clock: ClockConfig = ClockConfig(),
    val desktopPages: Int = 1,
    val desktopSeeded: Boolean = false,
    val desktopItems: List<DesktopItem> = emptyList(),
    val dockPackages: List<String> = emptyList(),
    val folders: List<AppFolder> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val iconPackPackage: String = "",
    val perAppIconOverrides: Map<String, IconOverrideEntry> = emptyMap(),
    val gestures: GestureConfig = GestureConfig(),
    val badgesEnabled: Boolean = true,
    val voice: VoiceConfig = VoiceConfig(),
    val phoneLink: PhoneLinkConfig = PhoneLinkConfig(),
    val spiritual: SpiritualConfig = SpiritualConfig(),
    val miniApps: MiniAppsState = MiniAppsState()
)
