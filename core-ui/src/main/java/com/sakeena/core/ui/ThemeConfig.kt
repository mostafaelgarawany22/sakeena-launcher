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
    CAIRO,
    TAJAWAL,
    AMIRI_SERIF,
    AREF_RUQAA,
    REEM_KUFI,
    ORBITRON,
    PLAYFAIR_DISPLAY,
    JETBRAINS_MONO,
    SYSTEM_SANS,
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
    val accentHex: String = "#60CDFF",
    val dockBgHex: String = "#141A26",
    val dockAlpha: Float = 0.80f,
    val drawerBgHex: String = "#111722",
    val drawerAlpha: Float = 0.90f,
    val cornerRadiusDp: Float = 12f,
    val fontChoice: FontChoice = FontChoice.CAIRO,
    val glassBlurEnabled: Boolean = true,
    val statusBarContrast: StatusBarContrast = StatusBarContrast.AUTO,
    val statusBarTintHex: String = "#00000000",
    val hideStatusBarOnDesktop: Boolean = false
)

object AccentPresets {
    val swatches: List<String> = listOf(
        "#60CDFF", // Windows 11 Sky Blue
        "#0078D4", // Windows 11 Fluent Blue
        "#5EEAD4", // Sakina Calm Teal
        "#34D399", // Emerald Mist
        "#818CF8", // Soft Indigo
        "#C4B5FD", // Midnight Lavender
        "#F472B6", // Sakura Rose
        "#FB923C", // Sunset Amber
        "#E7C27D", // Warm Gold
        "#94A3B8"  // Cool Slate
    )

    val panelBgSwatches: List<String> = listOf(
        "#141A26",
        "#111722",
        "#0A0F1A",
        "#081B18",
        "#1A142D",
        "#211812",
        "#FFFFFF",
        "#F3F6FA",
        "#EDF4EE",
        "#F8F5F0"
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
