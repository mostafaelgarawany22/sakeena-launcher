package com.sakeena.launcher.ui.theme

import com.sakeena.launcher.data.AccentOverride
import com.sakeena.launcher.data.ThemePreset
import com.sakeena.launcher.data.WallpaperPreset
import com.sakeena.launcher.i18n.ArabicStrings
import com.sakeena.launcher.i18n.EnglishStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeAndModelTest {

    @Test
    fun allTenThemesAndNineAccentsProduceValidPalettes() {
        assertEquals(10, ThemePreset.entries.size)
        assertEquals(9, AccentOverride.entries.size)
        assertEquals(10, WallpaperPreset.entries.size)

        ThemePreset.entries.forEach { preset ->
            assertTrue(ArabicStrings.themeName(preset).isNotBlank())
            assertTrue(EnglishStrings.themeName(preset).isNotBlank())
            AccentOverride.entries.forEach { acc ->
                val p = paletteFor(preset, acc, 0.72f)
                assertTrue(p.cardBg.alpha in 0.70f..0.74f)
                if (acc != AccentOverride.THEME_DEFAULT) {
                    assertNotNull(accentColorFor(acc, p.isDark))
                }
            }
        }
    }

    @Test
    fun allWallpapersHaveBilingualLabels() {
        WallpaperPreset.entries.forEach { wp ->
            assertTrue(ArabicStrings.wallpaperName(wp).isNotBlank())
            assertTrue(EnglishStrings.wallpaperName(wp).isNotBlank())
        }
    }
}
