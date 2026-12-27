package com.sakeena.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.sakeena.launcher.R
import com.sakeena.launcher.data.AccentOverride
import com.sakeena.launcher.data.AppLanguage
import com.sakeena.launcher.data.ThemePreset
import com.sakeena.launcher.i18n.ArabicStrings
import com.sakeena.launcher.i18n.EnglishStrings
import com.sakeena.launcher.i18n.LocalStrings

val IbmPlexArabicFont = FontFamily(
    Font(R.font.ibm_plex_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_arabic_bold, FontWeight.Bold)
)

val QuranFont = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal)
)

val AmiriFont = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal)
)

@Immutable
data class SakeenaPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgBottom: Color,
    val bgGlow: Color,
    val cardBg: Color,
    val cardBgElevated: Color,
    val cardBorder: Color,
    val islandBg: Color,
    val islandBorder: Color,
    val dockBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val gold: Color,
    val goldSoft: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

private val DarkGlassPalette = SakeenaPalette(
    isDark = true,
    bgTop = Color(0xFF0A0F18),
    bgBottom = Color(0xFF121C2B),
    bgGlow = Color(0x282DD4BF),
    cardBg = Color(0xFF141E2D),
    cardBgElevated = Color(0xFF1B283B),
    cardBorder = Color(0x26FFFFFF),
    islandBg = Color(0xEB0E1624),
    islandBorder = Color(0x385EEAD4),
    dockBg = Color(0xDF101927),
    textPrimary = Color(0xFFF3F6FA),
    textSecondary = Color(0xFFAAB8C9),
    textMuted = Color(0xFF708196),
    accent = Color(0xFF5EEAD4),
    accentSoft = Color(0x265EEAD4),
    gold = Color(0xFFE7C27D),
    goldSoft = Color(0x24E7C27D),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171)
)

private val CalmLightPalette = SakeenaPalette(
    isDark = false,
    bgTop = Color(0xFFF4F2EC),
    bgBottom = Color(0xFFE6EEEA),
    bgGlow = Color(0x220D9488),
    cardBg = Color(0xFFFFFFFF),
    cardBgElevated = Color(0xFFF7F6F2),
    cardBorder = Color(0x1F0F172A),
    islandBg = Color(0xF6FFFFFF),
    islandBorder = Color(0x380F766E),
    dockBg = Color(0xF0FFFFFF),
    textPrimary = Color(0xFF14212B),
    textSecondary = Color(0xFF4B5E6D),
    textMuted = Color(0xFF7D8E9B),
    accent = Color(0xFF0F766E),
    accentSoft = Color(0x1B0F766E),
    gold = Color(0xFFA16207),
    goldSoft = Color(0x1CA16207),
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    danger = Color(0xFFDC2626)
)

private val PureBlackPalette = SakeenaPalette(
    isDark = true,
    bgTop = Color(0xFF000000),
    bgBottom = Color(0xFF05070A),
    bgGlow = Color(0x1D5EEAD4),
    cardBg = Color(0xFF0D1015),
    cardBgElevated = Color(0xFF161B24),
    cardBorder = Color(0x24FFFFFF),
    islandBg = Color(0xF20A0D12),
    islandBorder = Color(0x3D5EEAD4),
    dockBg = Color(0xF20A0D12),
    textPrimary = Color(0xFFF5F7FA),
    textSecondary = Color(0xFFA1AEBE),
    textMuted = Color(0xFF667385),
    accent = Color(0xFF5EEAD4),
    accentSoft = Color(0x245EEAD4),
    gold = Color(0xFFE5BE73),
    goldSoft = Color(0x22E5BE73),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171)
)

private val EmeraldMistPalette = SakeenaPalette(
    isDark = true,
    bgTop = Color(0xFF061311),
    bgBottom = Color(0xFF0E2620),
    bgGlow = Color(0x2B34D399),
    cardBg = Color(0xFF0D221D),
    cardBgElevated = Color(0xFF13302A),
    cardBorder = Color(0x28A7F3D0),
    islandBg = Color(0xEE071915),
    islandBorder = Color(0x426EE7B7),
    dockBg = Color(0xE2091D19),
    textPrimary = Color(0xFFECFDF5),
    textSecondary = Color(0xFFA7C9BD),
    textMuted = Color(0xFF6D9487),
    accent = Color(0xFF6EE7B7),
    accentSoft = Color(0x266EE7B7),
    gold = Color(0xFFF0CF85),
    goldSoft = Color(0x24F0CF85),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFCD34D),
    danger = Color(0xFFFCA5A5)
)

private val WarmSandPalette = SakeenaPalette(
    isDark = false,
    bgTop = Color(0xFFF8F1E5),
    bgBottom = Color(0xFFEDE0CC),
    bgGlow = Color(0x26D97706),
    cardBg = Color(0xFFFFFCF7),
    cardBgElevated = Color(0xFFF6EDE0),
    cardBorder = Color(0x2478350F),
    islandBg = Color(0xF6FFFBF4),
    islandBorder = Color(0x3DB45309),
    dockBg = Color(0xF0FFFBF4),
    textPrimary = Color(0xFF2B2118),
    textSecondary = Color(0xFF6A5644),
    textMuted = Color(0xFF9A8470),
    accent = Color(0xFFB45309),
    accentSoft = Color(0x1EB45309),
    gold = Color(0xFF92400E),
    goldSoft = Color(0x1C92400E),
    success = Color(0xFF15803D),
    warning = Color(0xFFD97706),
    danger = Color(0xFFDC2626)
)

private val MidnightLavenderPalette = SakeenaPalette(
    isDark = true,
    bgTop = Color(0xFF110D1D),
    bgBottom = Color(0xFF1D1633),
    bgGlow = Color(0x2CA78BFA),
    cardBg = Color(0xFF1A142D),
    cardBgElevated = Color(0xFF241C3D),
    cardBorder = Color(0x28DDD6FE),
    islandBg = Color(0xEE140F24),
    islandBorder = Color(0x45C4B5FD),
    dockBg = Color(0xE2161027),
    textPrimary = Color(0xFFF5F3FF),
    textSecondary = Color(0xFFC4B8E0),
    textMuted = Color(0xFF887AA8),
    accent = Color(0xFFC4B5FD),
    accentSoft = Color(0x28C4B5FD),
    gold = Color(0xFFF2D08B),
    goldSoft = Color(0x24F2D08B),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFCD34D),
    danger = Color(0xFFFCA5A5)
)

private val OceanDuskPalette = SakeenaPalette(
    isDark = true,
    bgTop = Color(0xFF071321),
    bgBottom = Color(0xFF0F253E),
    bgGlow = Color(0x2B38BDF8),
    cardBg = Color(0xFF0D2036),
    cardBgElevated = Color(0xFF142D4A),
    cardBorder = Color(0x28BAE6FD),
    islandBg = Color(0xEE08182A),
    islandBorder = Color(0x4238BDF8),
    dockBg = Color(0xE20A1B2F),
    textPrimary = Color(0xFFF0F9FF),
    textSecondary = Color(0xFFA7C6DE),
    textMuted = Color(0xFF6B8FAD),
    accent = Color(0xFF38BDF8),
    accentSoft = Color(0x2638BDF8),
    gold = Color(0xFFF3CE83),
    goldSoft = Color(0x24F3CE83),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171)
)

private val SoftSakuraPalette = SakeenaPalette(
    isDark = false,
    bgTop = Color(0xFFFDF2F5),
    bgBottom = Color(0xFFF6E3EA),
    bgGlow = Color(0x22E11D48),
    cardBg = Color(0xFFFFFBFD),
    cardBgElevated = Color(0xFFFAEBF0),
    cardBorder = Color(0x249F1239),
    islandBg = Color(0xF6FFFBFD),
    islandBorder = Color(0x38BE123C),
    dockBg = Color(0xF0FFFBFD),
    textPrimary = Color(0xFF2D1620),
    textSecondary = Color(0xFF6E4758),
    textMuted = Color(0xFF9F7A8B),
    accent = Color(0xFFBE185D),
    accentSoft = Color(0x1ABE185D),
    gold = Color(0xFFB45309),
    goldSoft = Color(0x1BB45309),
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    danger = Color(0xFFDC2626)
)

private val AmberCoffeePalette = SakeenaPalette(
    isDark = true,
    bgTop = Color(0xFF16100C),
    bgBottom = Color(0xFF261C15),
    bgGlow = Color(0x2AD97706),
    cardBg = Color(0xFF211812),
    cardBgElevated = Color(0xFF2E221A),
    cardBorder = Color(0x28FDE68A),
    islandBg = Color(0xEE1A120E),
    islandBorder = Color(0x45F59E0B),
    dockBg = Color(0xE41D1510),
    textPrimary = Color(0xFFFAF4EC),
    textSecondary = Color(0xFFD2C0AF),
    textMuted = Color(0xFF98826F),
    accent = Color(0xFFF5B96B),
    accentSoft = Color(0x28F5B96B),
    gold = Color(0xFFFCD34D),
    goldSoft = Color(0x24FCD34D),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFFCA5A5)
)

private val SagePaperPalette = SakeenaPalette(
    isDark = false,
    bgTop = Color(0xFFEDF4EE),
    bgBottom = Color(0xFFDDE9DF),
    bgGlow = Color(0x22047857),
    cardBg = Color(0xFFFBFEFB),
    cardBgElevated = Color(0xFFEEF5EF),
    cardBorder = Color(0x22065F46),
    islandBg = Color(0xF6FBFEFB),
    islandBorder = Color(0x3A047857),
    dockBg = Color(0xF0FBFEFB),
    textPrimary = Color(0xFF14271E),
    textSecondary = Color(0xFF456354),
    textMuted = Color(0xFF769484),
    accent = Color(0xFF047857),
    accentSoft = Color(0x1B047857),
    gold = Color(0xFF9A6700),
    goldSoft = Color(0x1C9A6700),
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    danger = Color(0xFFDC2626)
)

val LocalSakeenaPalette = staticCompositionLocalOf { DarkGlassPalette }

fun accentColorFor(override: AccentOverride, isDark: Boolean): Color? = when (override) {
    AccentOverride.THEME_DEFAULT -> null
    AccentOverride.TEAL -> if (isDark) Color(0xFF5EEAD4) else Color(0xFF0F766E)
    AccentOverride.GOLD -> if (isDark) Color(0xFFE7C27D) else Color(0xFFA16207)
    AccentOverride.SKY -> if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7)
    AccentOverride.LAVENDER -> if (isDark) Color(0xFFC4B5FD) else Color(0xFF7C3AED)
    AccentOverride.ROSE -> if (isDark) Color(0xFFFDA4AF) else Color(0xFFBE123C)
    AccentOverride.EMERALD -> if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
    AccentOverride.CORAL -> if (isDark) Color(0xFFFDBA74) else Color(0xFFC2410C)
    AccentOverride.INDIGO -> if (isDark) Color(0xFF818CF8) else Color(0xFF4338CA)
}

fun paletteFor(
    preset: ThemePreset,
    accentOverride: AccentOverride = AccentOverride.THEME_DEFAULT,
    cardOpacity: Float = 0.78f
): SakeenaPalette {
    val base = when (preset) {
        ThemePreset.DARK_GLASS -> DarkGlassPalette
        ThemePreset.CALM_LIGHT -> CalmLightPalette
        ThemePreset.PURE_BLACK -> PureBlackPalette
        ThemePreset.EMERALD_MIST -> EmeraldMistPalette
        ThemePreset.WARM_SAND -> WarmSandPalette
        ThemePreset.MIDNIGHT_LAVENDER -> MidnightLavenderPalette
        ThemePreset.OCEAN_DUSK -> OceanDuskPalette
        ThemePreset.SOFT_SAKURA -> SoftSakuraPalette
        ThemePreset.AMBER_COFFEE -> AmberCoffeePalette
        ThemePreset.SAGE_PAPER -> SagePaperPalette
    }
    val alpha = cardOpacity.coerceIn(0.38f, 0.96f)
    val customAccent = accentColorFor(accentOverride, base.isDark)
    val finalAccent = customAccent ?: base.accent
    return base.copy(
        cardBg = base.cardBg.copy(alpha = alpha),
        cardBgElevated = base.cardBgElevated.copy(alpha = (alpha + 0.08f).coerceAtMost(0.98f)),
        accent = finalAccent,
        accentSoft = finalAccent.copy(alpha = if (base.isDark) 0.18f else 0.13f),
        islandBorder = finalAccent.copy(alpha = if (base.isDark) 0.30f else 0.25f)
    )
}

private val SakeenaTypography = Typography(
    displaySmall = TextStyle(fontFamily = IbmPlexArabicFont, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = IbmPlexArabicFont, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontFamily = IbmPlexArabicFont, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = IbmPlexArabicFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontFamily = IbmPlexArabicFont, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = IbmPlexArabicFont, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = IbmPlexArabicFont, fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = IbmPlexArabicFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelMedium = TextStyle(fontFamily = IbmPlexArabicFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = IbmPlexArabicFont, fontWeight = FontWeight.Medium, fontSize = 10.5.sp, lineHeight = 14.sp)
)

@Composable
fun SakeenaTheme(
    preset: ThemePreset,
    accentOverride: AccentOverride,
    cardOpacity: Float,
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(preset, accentOverride, cardOpacity)
    val layoutDirection = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = if (language == AppLanguage.AR) ArabicStrings else EnglishStrings

    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            secondary = palette.gold,
            background = palette.bgTop,
            surface = palette.cardBgElevated,
            onPrimary = Color(0xFF04201C),
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            outline = palette.cardBorder
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            secondary = palette.gold,
            background = palette.bgTop,
            surface = palette.cardBgElevated,
            onPrimary = Color.White,
            onBackground = palette.textPrimary,
            onSurface = palette.textPrimary,
            outline = palette.cardBorder
        )
    }

    CompositionLocalProvider(
        LocalSakeenaPalette provides palette,
        LocalLayoutDirection provides layoutDirection,
        LocalStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SakeenaTypography,
            content = content
        )
    }
}
