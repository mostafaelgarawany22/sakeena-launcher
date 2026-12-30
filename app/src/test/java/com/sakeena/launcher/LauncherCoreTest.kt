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
            theme = ThemeConfig(mode = ThemeMode.LIGHT, accentHex = "#0F766E", cornerRadiusDp = 14f, fontChoice = FontChoice.AMIRI_SERIF),
            grid = GridConfig(desktopCols = 7, desktopRows = 5, drawerCols = 8, drawerRows = 6, dockAutoHide = true),
            desktopPages = 3,
            desktopItems = listOf(
                DesktopItem("i1", DesktopItemType.APP_SHORTCUT, page = 1, col = 2, row = 3, packageName = "com.example.notes", label = "Notes"),
                DesktopItem("w1", DesktopItemType.BUILTIN_CLOCK, page = 0, col = 0, row = 0, spanX = 3, spanY = 2)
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
}
