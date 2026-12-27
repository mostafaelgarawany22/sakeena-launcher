package com.sakeena.launcher.bridge

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class BridgeServerClientTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun otpExtractorDetectsArabicAndEnglishCodes() {
        assertEquals("482910", OtpExtractor.extract("Bank SMS", "رمز التحقق الخاص بك هو 482910 لا تشاركه"))
        assertEquals("7392", OtpExtractor.extract("Verification", "Your OTP code is 7392."))
        assertNull(OtpExtractor.extract("WhatsApp", "نتقابل الساعة 5 النهاردة إن شاء الله"))
    }

    @Test
    fun endToEndBridgeServerAndClientSyncFilesClipboardAndAuth() = runBlocking {
        val rootDir = tempFolder.newFolder("phone_storage")
        val downloadDir = File(rootDir, "Download").apply { mkdirs() }
        val uploadDir = File(downloadDir, "SakeenaBridge").apply { mkdirs() }
        val sampleFile = File(downloadDir, "lecture_notes.txt").apply {
            writeText("Sakeena Bridge test content — مرحبا من Honor 60!")
        }

        var clipboardText = "Initial phone clipboard"
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        val delegate = object : BridgeBackendDelegate {
            override val rootStorageDir: File = rootDir
            override val uploadTargetDir: File = uploadDir
            override fun getDeviceInfo() = PhoneDeviceInfo(
                model = "Honor 60",
                manufacturer = "HONOR",
                androidVersion = "14",
                batteryPercent = 84,
                isCharging = false,
                freeStorageMb = 42000,
                totalStorageMb = 128000,
                mediaPlaying = false,
                ipAddress = "127.0.0.1",
                port = 0
            )
            override fun getNotifications() = listOf(
                PhoneNotificationDto(
                    key = "n1",
                    packageName = "com.whatsapp",
                    appName = "WhatsApp",
                    title = "Verification",
                    text = "كود التفعيل 591204",
                    postTime = 1000L,
                    otpCode = OtpExtractor.extract("Verification", "كود التفعيل 591204")
                )
            )
            override fun dismissNotification(key: String) = key == "n1"
            override fun getClipboard() = ClipboardPayload(clipboardText)
            override fun setClipboard(text: String) { clipboardText = text }
            override fun getInstalledApps() = listOf(RemoteAppItem("WhatsApp", "com.whatsapp"))
            override fun launchApp(packageName: String) = packageName == "com.whatsapp"
            override fun openUrl(url: String) = url.startsWith("http")
            override fun ringPhone() = true
            override fun mediaAction(command: String) = command == "play_pause"
            override fun guessMimeType(file: File) = "text/plain"
            override fun onActivityEvent(summary: String) {}
        }

        val pin = "654321"
        val server = BridgeHttpServer(pinProvider = { pin }, delegate = delegate, scope = scope)
        val port = server.start(0)
        val client = BridgeClient()

        try {
            // 1. Rejects invalid PIN
            val badAuth = client.fetchInfo("127.0.0.1", port, "000000")
            assertTrue("Should fail with wrong PIN", badAuth.isFailure)

            // 2. Fetches Honor 60 info with valid PIN
            val info = client.fetchInfo("127.0.0.1", port, pin).getOrThrow()
            assertEquals("Honor 60", info.model)
            assertEquals(84, info.batteryPercent)

            // 3. Fetches Notifications with extracted OTP
            val notifs = client.fetchNotifications("127.0.0.1", port, pin).getOrThrow()
            assertEquals(1, notifs.size)
            assertEquals("591204", notifs.first().otpCode)

            // 4. Two-way clipboard sync
            assertEquals("Initial phone clipboard", client.pullClipboard("127.0.0.1", port, pin).getOrThrow().text)
            assertTrue(client.pushClipboard("127.0.0.1", port, pin, "من التابلت للـ Honor 60").getOrThrow())
            assertEquals("من التابلت للـ Honor 60", client.pullClipboard("127.0.0.1", port, pin).getOrThrow().text)

            // 5. Lists files & blocks directory traversal
            val listing = client.listFiles("127.0.0.1", port, pin, "@downloads").getOrThrow()
            assertTrue(listing.items.any { it.name == "lecture_notes.txt" })
            assertTrue("Traversal must fail", client.listFiles("127.0.0.1", port, pin, "../../etc").isFailure)

            // 6. Downloads file from Honor 60 to Tablet
            val downloaded = File(tempFolder.newFolder("tablet_dl"), "lecture_notes.txt")
            val resultFile = client.downloadFile("127.0.0.1", port, pin, "Download/lecture_notes.txt", downloaded).getOrThrow()
            assertEquals(sampleFile.readText(), resultFile.readText())

            // 7. Uploads file from Tablet to Honor 60
            val tabletSource = tempFolder.newFile("summary.pdf").apply { writeText("PDF_SAMPLE_DATA_123") }
            assertTrue(client.uploadFile("127.0.0.1", port, pin, tabletSource).getOrThrow())
            val uploadedCopy = File(uploadDir, "summary.pdf")
            assertTrue("Uploaded file should exist on phone", uploadedCopy.exists())
            assertEquals("PDF_SAMPLE_DATA_123", uploadedCopy.readText())

            // 8. Actions
            assertTrue(client.ringPhone("127.0.0.1", port, pin).getOrThrow())
            assertTrue(client.launchApp("127.0.0.1", port, pin, "com.whatsapp").getOrThrow())
            assertFalse(client.launchApp("127.0.0.1", port, pin, "com.unknown").getOrDefault(false))
        } finally {
            server.stop()
            scope.cancel()
        }
    }
}
