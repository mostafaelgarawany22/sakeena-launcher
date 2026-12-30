package com.sakeena.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeConfigTest {

    @Test
    fun themeJsonRoundTripAndClamping() {
        val original = ThemeConfig(
            mode = ThemeMode.LIGHT,
            accentHex = "#38BDF8",
            dockBgHex = "#101827",
            dockAlpha = 0.72f,
            drawerBgHex = "#0B111E",
            drawerAlpha = 0.88f,
            cornerRadiusDp = 20f,
            fontChoice = FontChoice.AMIRI_SERIF,
            glassBlurEnabled = true,
            statusBarContrast = StatusBarContrast.DARK_ICONS,
            statusBarTintHex = "#33000000",
            hideStatusBarOnDesktop = true
        )
        val encoded = ThemeJsonCodec.encode(original)
        val decoded = ThemeJsonCodec.decode(encoded).getOrThrow()
        assertEquals(original, decoded)
    }

    @Test
    fun hexCodecValidatesAndNormalizes() {
        assertTrue(ColorHexCodec.isValidHex("#5eead4"))
        assertTrue(ColorHexCodec.isValidHex("80101827"))
        assertFalse(ColorHexCodec.isValidHex("#ZZZZZZ"))
        assertEquals("#5EEAD4", ColorHexCodec.normalizeHex("5eead4", "#000000"))
        assertEquals("#000000", ColorHexCodec.normalizeHex("invalid", "#000000"))
    }
}
