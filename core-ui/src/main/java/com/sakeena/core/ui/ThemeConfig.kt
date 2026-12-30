package com.sakeena.core.ui

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

@Serializable
enum class FontChoice {
    IBM_PLEX_ARABIC,
    SYSTEM_SANS,
    AMIRI_SERIF,
    MONOSPACE
}

@Serializable
enum class StatusBarContrast {
    AUTO,
    LIGHT_ICONS,
    DARK_ICONS
}

@Serializable
data class ThemeConfig(
    val mode: ThemeMode = ThemeMode.DARK,
    val accentHex: String = "#5EEAD4",
    val dockBgHex: String = "#101827",
    val dockAlpha: Float = 0.84f,
    val drawerBgHex: String = "#0B111E",
    val drawerAlpha: Float = 0.92f,
    val cornerRadiusDp: Float = 18f,
    val fontChoice: FontChoice = FontChoice.IBM_PLEX_ARABIC,
    val glassBlurEnabled: Boolean = true,
    val statusBarContrast: StatusBarContrast = StatusBarContrast.AUTO,
    val statusBarTintHex: String = "#00000000",
    val hideStatusBarOnDesktop: Boolean = false
)

object AccentPresets {
    val swatches: List<String> = listOf(
        "#5EEAD4", // Calm Teal
        "#38BDF8", // Sky Blue
        "#818CF8", // Soft Indigo
        "#C4B5FD", // Lavender
        "#FDA4AF", // Sakura Rose
        "#FDBA74", // Warm Coral
        "#E7C27D", // Warm Gold
        "#6EE7B7", // Emerald Mint
        "#F472B6", // Orchid Pink
        "#94A3B8"  // Cool Slate
    )

    val panelBgSwatches: List<String> = listOf(
        "#101827",
        "#0B111E",
        "#000000",
        "#091D19",
        "#1A142D",
        "#211812",
        "#FFFFFF",
        "#F4F2EC",
        "#EDF4EE",
        "#FDF2F5"
    )
}

object ColorHexCodec {
    fun parseOrDefault(hex: String, fallback: Color): Color {
        val cleaned = hex.trim().removePrefix("#")
        val parsed = when (cleaned.length) {
            6 -> cleaned.toLongOrNull(16)?.let { 0xFF000000L or it }
            8 -> cleaned.toLongOrNull(16)
            else -> null
        } ?: return fallback
        return Color(parsed.toInt())
    }

    fun isValidHex(hex: String): Boolean {
        val cleaned = hex.trim().removePrefix("#")
        return (cleaned.length == 6 || cleaned.length == 8) && cleaned.all {
            it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F'
        }
    }

    fun normalizeHex(hex: String, fallback: String): String {
        val cleaned = hex.trim().removePrefix("#").uppercase()
        return if (isValidHex(cleaned)) "#$cleaned" else fallback
    }
}

object ThemeJsonCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    fun encode(config: ThemeConfig): String = json.encodeToString(config)

    fun decode(raw: String): Result<ThemeConfig> = runCatching {
        val parsed = json.decodeFromString<ThemeConfig>(raw)
        parsed.copy(
            accentHex = ColorHexCodec.normalizeHex(parsed.accentHex, "#5EEAD4"),
            dockBgHex = ColorHexCodec.normalizeHex(parsed.dockBgHex, "#101827"),
            drawerBgHex = ColorHexCodec.normalizeHex(parsed.drawerBgHex, "#0B111E"),
            statusBarTintHex = ColorHexCodec.normalizeHex(parsed.statusBarTintHex, "#00000000"),
            dockAlpha = parsed.dockAlpha.coerceIn(0.20f, 1.0f),
            drawerAlpha = parsed.drawerAlpha.coerceIn(0.25f, 1.0f),
            cornerRadiusDp = parsed.cornerRadiusDp.coerceIn(0f, 32f)
        )
    }
}
