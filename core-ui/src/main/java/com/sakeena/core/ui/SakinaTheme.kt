package com.sakeena.core.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val IbmPlexArabicFamily = FontFamily(
    Font(R.font.ibm_plex_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_arabic_bold, FontWeight.Bold)
)

val CairoFamily = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_regular, FontWeight.Medium),
    Font(R.font.cairo_regular, FontWeight.SemiBold),
    Font(R.font.cairo_regular, FontWeight.Bold)
)

val TajawalFamily = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_regular, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.SemiBold),
    Font(R.font.tajawal_bold, FontWeight.Bold)
)

val AmiriSerifFamily = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal),
    Font(R.font.amiri_regular, FontWeight.Bold)
)

val AmiriQuranFamily = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal)
)

val ArefRuqaaFamily = FontFamily(
    Font(R.font.aref_ruqaa_regular, FontWeight.Normal),
    Font(R.font.aref_ruqaa_regular, FontWeight.Bold)
)

val ReemKufiFamily = FontFamily(
    Font(R.font.reem_kufi_bold, FontWeight.Normal),
    Font(R.font.reem_kufi_bold, FontWeight.Bold)
)

val OrbitronFamily = FontFamily(
    Font(R.font.orbitron_bold, FontWeight.Normal),
    Font(R.font.orbitron_bold, FontWeight.Bold)
)

val PlayfairDisplayFamily = FontFamily(
    Font(R.font.playfair_display_bold, FontWeight.Normal),
    Font(R.font.playfair_display_bold, FontWeight.Bold)
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono_bold, FontWeight.Normal),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold)
)

fun fontFamilyFor(choice: FontChoice): FontFamily = when (choice) {
    FontChoice.IBM_PLEX_ARABIC -> IbmPlexArabicFamily
    FontChoice.CAIRO -> CairoFamily
    FontChoice.TAJAWAL -> TajawalFamily
    FontChoice.AMIRI_SERIF -> AmiriSerifFamily
    FontChoice.AREF_RUQAA -> ArefRuqaaFamily
    FontChoice.REEM_KUFI -> ReemKufiFamily
    FontChoice.ORBITRON -> OrbitronFamily
    FontChoice.PLAYFAIR_DISPLAY -> PlayfairDisplayFamily
    FontChoice.JETBRAINS_MONO -> JetBrainsMonoFamily
    FontChoice.SYSTEM_SANS -> FontFamily.SansSerif
    FontChoice.MONOSPACE -> FontFamily.Monospace
}

@Immutable
data class SakinaTokens(
    val isDark: Boolean,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val dockBackground: Color,
    val drawerBackground: Color,
    val statusBarTint: Color,
    val cornerRadius: Dp,
    val glassBlurEnabled: Boolean,
    val badgeBg: Color,
    val badgeText: Color,
    val warning: Color,
    val danger: Color,
    val success: Color
)

val LocalSakinaThemeConfig = staticCompositionLocalOf { ThemeConfig() }
val LocalSakinaTokens = staticCompositionLocalOf { buildTokens(ThemeConfig(), isDark = true) }

fun buildTokens(config: ThemeConfig, isDark: Boolean): SakinaTokens {
    val accent = ColorHexCodec.parseOrDefault(config.accentHex, Color(0xFF5EEAD4))
    val onAccent = if (accent.luminance() > 0.45f) Color(0xFF06161B) else Color.White
    val dockBase = ColorHexCodec.parseOrDefault(config.dockBgHex, if (isDark) Color(0xFF101827) else Color(0xFFFFFFFF))
    val drawerBase = ColorHexCodec.parseOrDefault(config.drawerBgHex, if (isDark) Color(0xFF0B111E) else Color(0xFFF6F7F9))
    val statusTint = ColorHexCodec.parseOrDefault(config.statusBarTintHex, Color.Transparent)
    val glassFactor = if (config.glassBlurEnabled) 0.80f else 0.96f

    return if (isDark) {
        SakinaTokens(
            isDark = true,
            accent = accent,
            onAccent = onAccent,
            accentSoft = accent.copy(alpha = 0.20f),
            surface = Color(0xFF131C2B).copy(alpha = glassFactor),
            surfaceElevated = Color(0xFF1B273A).copy(alpha = (glassFactor + 0.08f).coerceAtMost(0.98f)),
            border = Color(0x2BFFFFFF),
            textPrimary = Color(0xFFF3F6FA),
            textSecondary = Color(0xFFB3C0D1),
            textMuted = Color(0xFF7B8BA0),
            dockBackground = dockBase.copy(alpha = config.dockAlpha.coerceIn(0.20f, 1.0f)),
            drawerBackground = drawerBase.copy(alpha = config.drawerAlpha.coerceIn(0.25f, 1.0f)),
            statusBarTint = statusTint,
            cornerRadius = config.cornerRadiusDp.coerceIn(0f, 32f).dp,
            glassBlurEnabled = config.glassBlurEnabled,
            badgeBg = Color(0xFFEF4444),
            badgeText = Color.White,
            warning = Color(0xFFFBBF24),
            danger = Color(0xFFF87171),
            success = Color(0xFF4ADE80)
        )
    } else {
        SakinaTokens(
            isDark = false,
            accent = accent,
            onAccent = onAccent,
            accentSoft = accent.copy(alpha = 0.16f),
            surface = Color(0xFFFFFFFF).copy(alpha = glassFactor + 0.06f),
            surfaceElevated = Color(0xFFF4F6F9).copy(alpha = 0.96f),
            border = Color(0x220F172A),
            textPrimary = Color(0xFF111827),
            textSecondary = Color(0xFF475569),
            textMuted = Color(0xFF64748B),
            dockBackground = dockBase.copy(alpha = config.dockAlpha.coerceIn(0.20f, 1.0f)),
            drawerBackground = drawerBase.copy(alpha = config.drawerAlpha.coerceIn(0.25f, 1.0f)),
            statusBarTint = statusTint,
            cornerRadius = config.cornerRadiusDp.coerceIn(0f, 32f).dp,
            glassBlurEnabled = config.glassBlurEnabled,
            badgeBg = Color(0xFFDC2626),
            badgeText = Color.White,
            warning = Color(0xFFD97706),
            danger = Color(0xFFDC2626),
            success = Color(0xFF16A34A)
        )
    }
}

private fun buildTypography(family: FontFamily): Typography = Typography(
    displayLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Light, fontSize = 64.sp, lineHeight = 72.sp),
    displaySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 30.sp),
    headlineSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelMedium = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp)
)

@Composable
fun SakinaTheme(
    config: ThemeConfig,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (config.mode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val tokens = buildTokens(config, isDark)
    val family = fontFamilyFor(config.fontChoice)
    val r = tokens.cornerRadius

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.onAccent,
            secondary = tokens.accent,
            background = Color(0xFF0A0F18),
            surface = tokens.surfaceElevated,
            onBackground = tokens.textPrimary,
            onSurface = tokens.textPrimary,
            outline = tokens.border
        )
    } else {
        lightColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.onAccent,
            secondary = tokens.accent,
            background = Color(0xFFF3F5F8),
            surface = tokens.surfaceElevated,
            onBackground = tokens.textPrimary,
            onSurface = tokens.textPrimary,
            outline = tokens.border
        )
    }

    val shapes = Shapes(
        small = RoundedCornerShape((r.value * 0.55f).dp),
        medium = RoundedCornerShape(r),
        large = RoundedCornerShape((r.value * 1.25f).coerceAtMost(36f).dp)
    )

    CompositionLocalProvider(
        LocalSakinaThemeConfig provides config,
        LocalSakinaTokens provides tokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(family),
            shapes = shapes,
            content = content
        )
    }
}
