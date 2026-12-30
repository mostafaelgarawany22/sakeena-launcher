package com.sakeena.launcher

import com.sakeena.core.ui.FontChoice
import com.sakeena.core.ui.ThemeConfig
import com.sakeena.core.ui.ThemeMode
import com.sakeena.launcher.data.AppFolder
import com.sakeena.launcher.data.DesktopItem
import com.sakeena.launcher.data.DesktopItemType
import com.sakeena.launcher.data.GestureActionType
import com.sakeena.launcher.data.GestureBinding
import com.sakeena.launcher.data.GestureConfig
import com.sakeena.launcher.data.GridConfig
import com.sakeena.launcher.data.IconOverrideEntry
import com.sakeena.launcher.data.LauncherConfig
import com.sakeena.launcher.iconpacks.IconPackManager
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LauncherCoreTest {

    @Test
    fun fullBackupConfigRoundTripPreservesAllSettings() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val original = LauncherConfig(
            theme = ThemeConfig(mode = ThemeMode.LIGHT, accentHex = "#0F766E", cornerRadiusDp = 12f, fontChoice = FontChoice.CAIRO),
            grid = GridConfig(desktopCols = 7, desktopRows = 5, drawerCols = 8, drawerRows = 6, dockAutoHide = true, centerTaskbarIcons = true),
            wallpaper = com.sakeena.launcher.data.WallpaperConfig(preset = com.sakeena.launcher.data.WallpaperPreset.SAKINA_EMERALD_BLOOM),
            clock = com.sakeena.launcher.data.ClockConfig(
                style = com.sakeena.launcher.data.ClockStyle.FLIP_CLOCK,
                fontChoice = FontChoice.ORBITRON,
                showSeconds = true,
                transparentBackground = false
            ),
            miniApps = com.sakeena.launcher.data.MiniAppsState(
                stickyNoteText = "Review Honor Pad X9 setup",
                tasks = listOf(com.sakeena.launcher.data.QuickTaskItem("t1", "Finish lecture notes", false))
            ),
            desktopPages = 3,
            desktopItems = listOf(
                DesktopItem("i1", DesktopItemType.APP_SHORTCUT, page = 1, col = 2, row = 3, packageName = "com.example.notes", label = "Notes"),
                DesktopItem("w1", DesktopItemType.BUILTIN_CLOCK, page = 0, col = 0, row = 0, spanX = 3, spanY = 2),
                DesktopItem("w2", DesktopItemType.BUILTIN_MUSIC, page = 0, col = 4, row = 0, spanX = 2, spanY = 1)
            ),
            folders = listOf(AppFolder("f1", "Work", listOf("com.example.notes"))),
            hiddenPackages = setOf("com.example.hidden"),
            iconPackPackage = "com.example.iconpack",
            perAppIconOverrides = mapOf("com.example.notes" to IconOverrideEntry("com.example.iconpack", "ic_notes")),
            gestures = GestureConfig(doubleTap = GestureBinding(GestureActionType.LAUNCH_APP, "com.example.notes"))
        )

        val serialized = json.encodeToString(original)
        val restored = json.decodeFromString<LauncherConfig>(serialized)
        assertEquals(original, restored)
    }

    @Test
    fun appFilterXmlParserHandlesNovaAndAdwEntriesSafely() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <item component="ComponentInfo{com.android.chrome/com.google.android.apps.chrome.Main}" drawable="chrome_alt" />
                <item component="ComponentInfo{com.whatsapp/com.whatsapp.Main}" drawable="whatsapp_flat" />
                <item component="malformed" drawable="" />
            </resources>
        """.trimIndent()

        val map = IconPackManager.parseAppFilterXmlText(xml)
        assertEquals("chrome_alt", map["com.android.chrome/com.google.android.apps.chrome.Main"])
        assertEquals("chrome_alt", map["com.android.chrome"])
        assertEquals("whatsapp_flat", map["com.whatsapp"])
        assertTrue(IconPackManager.parseAppFilterXmlText("<broken").isEmpty())
    }

    @Test
    fun localVoiceAssistantHandlesArabicAndEnglishCommands() = kotlinx.coroutines.runBlocking {
        val backend = com.sakeena.launcher.voice.LocalStubAssistantBackend()
        val apps = listOf(
            com.sakeena.launcher.system.InstalledAppInfo("com.android.chrome", "Main", "Chrome"),
            com.sakeena.launcher.system.InstalledAppInfo("com.google.android.youtube", "Main", "YouTube")
        )
        val arLaunch = backend.respond("افتح Chrome", "ar-EG", apps)
        assertEquals(com.sakeena.launcher.voice.AssistantAction.LaunchApp("com.android.chrome"), arLaunch.action)

        val focusReply = backend.respond("افتح شاشة التركيز", "ar-EG", apps)
        assertEquals(com.sakeena.launcher.voice.AssistantAction.OpenFocusScreen, focusReply.action)

        val adhkarReply = backend.respond("افتح الأذكار ومواقيت الصلاة", "ar-EG", apps)
        assertEquals(com.sakeena.launcher.voice.AssistantAction.OpenSpiritual, adhkarReply.action)

        val timeReply = backend.respond("what time is it", "en-US", apps)
        assertTrue(timeReply.text.contains(":"))
    }

    @Test
    fun phoneLinkProtocolEncodesAndDecodesWireFrames() {
        val shareJson = com.sakeena.launcher.phonelink.PhoneLinkProtocol.encodeShare("https://sakina.app")
        val decodedShare = com.sakeena.launcher.phonelink.PhoneLinkProtocol.decode(shareJson)
        assertEquals("share", decodedShare?.type)
        assertEquals("https://sakina.app", decodedShare?.text)

        val clipJson = com.sakeena.launcher.phonelink.PhoneLinkProtocol.encodeClipboard("Copied text")
        val decodedClip = com.sakeena.launcher.phonelink.PhoneLinkProtocol.decode(clipJson)
        assertEquals("clipboard", decodedClip?.type)
        assertEquals("Copied text", decodedClip?.text)
    }

    @Test
    fun v410DefaultsAndEnglishDigitsUnderArabicLocale() = kotlinx.coroutines.runBlocking {
        val defaults = LauncherConfig()
        assertEquals(5, defaults.configVersion)
        assertEquals(1, defaults.desktopPages)
        assertEquals(GestureActionType.NONE, defaults.gestures.swipeUp.action)
        assertEquals(com.sakeena.launcher.data.SideBoardEdge.RIGHT, defaults.grid.sideBoardEdge)
        assertEquals(false, defaults.grid.lockDesktop)
        assertEquals(false, defaults.grid.floatingTaskbar)
        assertEquals(true, defaults.wallpaper.ambientMotion)

        val prevLocale = java.util.Locale.getDefault()
        try {
            java.util.Locale.setDefault(java.util.Locale("ar", "EG"))
            val backend = com.sakeena.launcher.voice.LocalStubAssistantBackend()
            val reply = backend.respond("الساعة كام", "ar-EG", emptyList())
            assertTrue("Expected ASCII HH:mm digits in: ${reply.text}", Regex("""\d{2}:\d{2}""").containsMatchIn(reply.text))
            assertTrue("Must not contain Arabic-Indic digits", reply.text.none { it in '\u0660'..'\u0669' })

            // Spotlight math evaluator must also produce ASCII English digits under Arabic locale
            assertEquals("110", com.sakeena.launcher.ui.search.QuickMathEvaluator.evaluateOrNull("25*4+10"))
            assertEquals("25", com.sakeena.launcher.ui.search.QuickMathEvaluator.evaluateOrNull("(120 - 20) / 4"))
            assertEquals("7.5", com.sakeena.launcher.ui.search.QuickMathEvaluator.evaluateOrNull("15 ÷ 2"))
            assertEquals(null, com.sakeena.launcher.ui.search.QuickMathEvaluator.evaluateOrNull("10 / 0"))
            assertEquals(null, com.sakeena.launcher.ui.search.QuickMathEvaluator.evaluateOrNull("chrome"))
        } finally {
            java.util.Locale.setDefault(prevLocale)
        }
    }

    @Test
    fun openMeteoWeatherJsonParsesCleanly() {
        val sampleJson = """
            {
              "latitude": 30.04,
              "longitude": 31.23,
              "current": {
                "temperature_2m": 23.6,
                "apparent_temperature": 22.9,
                "is_day": 1,
                "weather_code": 0,
                "wind_speed_10m": 14.2
              }
            }
        """.trimIndent()
        val parsed = com.sakeena.launcher.system.WeatherService.parseOpenMeteoJson("cairo", sampleJson, 123456L)
        assertTrue(parsed != null)
        assertEquals(24, parsed!!.tempC)
        assertEquals(23, parsed.feelsLikeC)
        assertEquals(14, parsed.windKmh)
        assertEquals("24°C", parsed.tempLabel())
        assertEquals("Clear Sky", parsed.conditionLabel(arabic = false))
        assertEquals("صافٍ ومشمس", parsed.conditionLabel(arabic = true))
    }
}
