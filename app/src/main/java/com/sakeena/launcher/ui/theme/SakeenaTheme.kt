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
    bgGlow = Color(0x222DD4BF),
    cardBg = Color(0xB8141E2D),
    cardBgElevated = Color(0xE01B283B),
    cardBorder = Color(0x24FFFFFF),
    islandBg = Color(0xEB0E1624),
    islandBorder = Color(0x335EEAD4),
    dockBg = Color(0xD9101927),
    textPrimary = Color(0xFFF3F6FA),
    textSecondary = Color(0xFFAAB8C9),
    textMuted = Color(0xFF708196),
    accent = Color(0xFF5EEAD4),
    accentSoft = Color(0x245EEAD4),
    gold = Color(0xFFE7C27D),
    goldSoft = Color(0x24E7C27D),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171)
)

private val CalmLightPalette = SakeenaPalette(
    isDark = false,
    bgTop = Color(0xFFF4F2EC),
    bgBottom = Color(0xFFE8EFEA),
    bgGlow = Color(0x1F0D9488),
    cardBg = Color(0xEBFFFFFF),
    cardBgElevated = Color(0xFFFDFCF9),
    cardBorder = Color(0x1F0F172A),
    islandBg = Color(0xF5FFFFFF),
    islandBorder = Color(0x330F766E),
    dockBg = Color(0xEBFFFFFF),
    textPrimary = Color(0xFF14212B),
    textSecondary = Color(0xFF4B5E6D),
    textMuted = Color(0xFF7D8E9B),
    accent = Color(0xFF0F766E),
    accentSoft = Color(0x1A0F766E),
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
    bgGlow = Color(0x185EEAD4),
    cardBg = Color(0xFF0D1015),
    cardBgElevated = Color(0xFF151922),
    cardBorder = Color(0x22FFFFFF),
    islandBg = Color(0xFF0A0D12),
    islandBorder = Color(0x385EEAD4),
    dockBg = Color(0xF00A0D12),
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
    bgBottom = Color(0xFF0D231E),
    bgGlow = Color(0x2634D399),
    cardBg = Color(0xBA0D221D),
    cardBgElevated = Color(0xE013302A),
    cardBorder = Color(0x26A7F3D0),
    islandBg = Color(0xEB071915),
    islandBorder = Color(0x406EE7B7),
    dockBg = Color(0xDE091D19),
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

val LocalSakeenaPalette = staticCompositionLocalOf { DarkGlassPalette }

fun paletteFor(preset: ThemePreset): SakeenaPalette = when (preset) {
    ThemePreset.DARK_GLASS -> DarkGlassPalette
    ThemePreset.CALM_LIGHT -> CalmLightPalette
    ThemePreset.PURE_BLACK -> PureBlackPalette
    ThemePreset.EMERALD_MIST -> EmeraldMistPalette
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
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val palette = paletteFor(preset)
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
