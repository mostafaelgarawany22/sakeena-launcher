package com.sakeena.companion

import com.sakeena.companion.ws.CompanionEnvelope
import com.sakeena.companion.ws.CompanionNotificationPayload
import com.sakeena.companion.ws.CompanionWebSocketServer
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class CompanionWebSocketServerTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun rfc6455AcceptKeyMatchesStandardVector() {
        // RFC 6455 Section 4.2.2 test vector
        assertEquals(
            "s3pPLMBiTxaQ9kYGzzhZRbK+xOo=",
            CompanionWebSocketServer.computeAcceptKey("dGhlIHNhbXBsZSBub25jZQ==")
        )
    }

    @Test
    fun rejectsUnauthorizedTokenAndMirrorsNotificationsAndSharesWithOkHttp() {
        val sampleNotifs = listOf(
            CompanionNotificationPayload(
                key = "k1",
                packageName = "com.whatsapp",
                appName = "WhatsApp",
                title = "Ahmed",
                text = "السلام عليكم",
                postTime = 1735480000000L
            )
        )
        val receivedShare = AtomicReference<String?>(null)
        val receivedClip = AtomicReference<String?>(null)
        val shareLatch = CountDownLatch(1)
        val clipLatch = CountDownLatch(1)

        val server = CompanionWebSocketServer(
            port = 0,
            pairingToken = "secret99",
            currentNotificationsProvider = { sampleNotifs },
            onIncomingShare = {
                receivedShare.set(it)
                shareLatch.countDown()
            },
            onIncomingClipboard = {
                receivedClip.set(it)
                clipLatch.countDown()
            }
        )
        server.start()

        val client = OkHttpClient()
        try {
            val url = "ws://127.0.0.1:${server.actualPort}"

            // 1. Verify wrong token is rejected with HTTP 401
            val rejectLatch = CountDownLatch(1)
            val rejectCode = AtomicReference<Int?>(null)
            client.newWebSocket(
                Request.Builder().url(url).header("X-Sakina-Token", "wrong").build(),
                object : WebSocketListener() {
                    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                        rejectCode.set(response?.code)
                        rejectLatch.countDown()
                    }
                }
            )
            assertTrue(rejectLatch.await(5, TimeUnit.SECONDS))
            assertEquals(401, rejectCode.get())

            // 2. Verify valid token connects, receives notifications, and delivers share + clipboard
            val notifLatch = CountDownLatch(1)
            val receivedPayload = AtomicReference<String?>(null)
            val ws = client.newWebSocket(
                Request.Builder().url(url).header("X-Sakina-Token", "secret99").build(),
                object : WebSocketListener() {
                    override fun onMessage(webSocket: WebSocket, text: String) {
                        receivedPayload.set(text)
                        notifLatch.countDown()
                    }
                }
            )

            assertTrue(notifLatch.await(5, TimeUnit.SECONDS))
            val env = json.decodeFromString<CompanionEnvelope>(receivedPayload.get()!!)
            assertEquals("notifications", env.type)
            assertEquals(1, env.items.size)
            assertEquals("السلام عليكم", env.items.first().text)

            assertTrue(ws.send(json.encodeToString(CompanionEnvelope(type = "share", text = "https://example.com/doc"))))
            assertTrue(ws.send(json.encodeToString(CompanionEnvelope(type = "clipboard", text = "Tablet clipboard text"))))

            assertTrue(shareLatch.await(5, TimeUnit.SECONDS))
            assertTrue(clipLatch.await(5, TimeUnit.SECONDS))
            assertEquals("https://example.com/doc", receivedShare.get())
            assertEquals("Tablet clipboard text", receivedClip.get())
            assertNotNull(receivedPayload.get())

            ws.close(1000, "test done")
        } finally {
            server.stop()
            client.dispatcher.executorService.shutdown()
        }
    }
}
