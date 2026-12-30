package com.sakeena.launcher.voice

import com.sakeena.launcher.system.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed class AssistantAction {
    data object None : AssistantAction()
    data class LaunchApp(val packageName: String) : AssistantAction()
    data object OpenFocusScreen : AssistantAction()
    data object OpenDrawer : AssistantAction()
    data object OpenSettings : AssistantAction()
    data object OpenRecents : AssistantAction()
    data object OpenSearch : AssistantAction()
    data object OpenSpiritual : AssistantAction()
}

data class AssistantReply(
    val text: String,
    val action: AssistantAction = AssistantAction.None
)

/**
 * Pluggable backend contract for Sakina Voice Assistant.
 * Ships with a LocalStubAssistantBackend and an HttpAssistantBackend so users can connect any API later.
 *
 * NOTE on continuous wake-word listening:
 * Always-on hotword / wake-word detection is intentionally out of scope for v3.0.0 because running
 * continuous raw AudioRecord capture in a third-party launcher drains tablet battery and conflicts with
 * Android microphone focus (voice calls, recordings, system assistant) without privileged DSP hotword enrollment.
 */
interface AssistantBackend {
    suspend fun respond(
        utterance: String,
        languageTag: String,
        installedApps: List<InstalledAppInfo>
    ): AssistantReply
}

class LocalStubAssistantBackend : AssistantBackend {

    override suspend fun respond(
        utterance: String,
        languageTag: String,
        installedApps: List<InstalledAppInfo>
    ): AssistantReply {
        val raw = utterance.trim()
        val lower = raw.lowercase()
        val isArabic = languageTag.startsWith("ar", ignoreCase = true) || raw.any { it in '\u0600'..'\u06FF' }

        // Time query
        if (lower.contains("الساعة") || lower.contains("الوقت") || lower.contains("time")) {
            val timeStr = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm", Locale.US))
            return AssistantReply(
                text = if (isArabic) "الساعة الآن $timeStr" else "The current time is $timeStr."
            )
        }

        // Adhkar, Quran verses & prayer times
        if (lower.contains("أذكار") || lower.contains("اذكار") || lower.contains("دعاء") ||
            lower.contains("آية") || lower.contains("ايه") || lower.contains("تسبيح") ||
            lower.contains("صلاة") || lower.contains("مواقيت") ||
            lower.contains("adhkar") || lower.contains("prayer") || lower.contains("quran")
        ) {
            return AssistantReply(
                text = if (isArabic) "تم فتح أذكار وآيات السكينة ومواقيت الصلاة." else "Opening Sakina Adhkar, verses, and prayer times.",
                action = AssistantAction.OpenSpiritual
            )
        }

        // Built-in launcher navigation commands
        if (lower.contains("تركيز") || lower.contains("focus")) {
            return AssistantReply(
                text = if (isArabic) "حاضر، سأفتح شاشة التركيز." else "Opening Focus screen.",
                action = AssistantAction.OpenFocusScreen
            )
        }
        if (lower.contains("درج") || lower.contains("كل التطبيقات") || lower.contains("drawer")) {
            return AssistantReply(
                text = if (isArabic) "تم فتح درج التطبيقات." else "Opening the app drawer.",
                action = AssistantAction.OpenDrawer
            )
        }
        if (lower.contains("إعدادات") || lower.contains("اعدادات") || lower.contains("settings")) {
            return AssistantReply(
                text = if (isArabic) "جارٍ فتح إعدادات سكينة." else "Opening Sakina settings.",
                action = AssistantAction.OpenSettings
            )
        }
        if (lower.contains("الأخيرة") || lower.contains("الاخيرة") || lower.contains("النوافذ") || lower.contains("recent")) {
            return AssistantReply(
                text = if (isArabic) "عرض النوافذ الأخيرة." else "Showing recent windows.",
                action = AssistantAction.OpenRecents
            )
        }
        if (lower.contains("ابحث") || lower.contains("بحث") || lower.contains("search")) {
            return AssistantReply(
                text = if (isArabic) "تم فتح البحث الشامل." else "Opening global search.",
                action = AssistantAction.OpenSearch
            )
        }

        // Launch installed app ("افتح ..." / "شغل ..." / "open ..." / "launch ...")
        val appQuery = extractAppTarget(raw)
        if (!appQuery.isNullOrBlank()) {
            val matched = installedApps.firstOrNull { app ->
                app.label.contains(appQuery, ignoreCase = true) ||
                    app.packageName.substringAfterLast('.').contains(appQuery, ignoreCase = true)
            }
            if (matched != null) {
                return AssistantReply(
                    text = if (isArabic) "حاضر، جارٍ فتح ${matched.label}." else "Opening ${matched.label}.",
                    action = AssistantAction.LaunchApp(matched.packageName)
                )
            }
            return AssistantReply(
                text = if (isArabic) "لم أجد تطبيقًا باسم $appQuery على التابلت." else "I couldn't find an installed app named $appQuery."
            )
        }

        return AssistantReply(
            text = if (isArabic) {
                "سمعتك: «$raw». يمكنك قول: افتح كروم، الساعة كام، افتح شاشة التركيز، أو ربط API خارجي من الإعدادات."
            } else {
                "Heard: \"$raw\". Try saying \"open Chrome\", \"what time is it\", \"open focus\", or configure an HTTP backend in Settings."
            }
        )
    }

    private fun extractAppTarget(raw: String): String? {
        val prefixes = listOf("افتح تطبيق ", "افتح ", "شغل تطبيق ", "شغل ", "شغّل ", "open app ", "open ", "launch ")
        val lower = raw.lowercase()
        for (p in prefixes) {
            if (lower.startsWith(p)) {
                return raw.substring(p.length).trim()
            }
        }
        return null
    }
}

@Serializable
private data class HttpAssistantPayload(
    val prompt: String,
    val language: String
)

class HttpAssistantBackend(
    private val endpointUrl: String,
    private val apiKey: String
) : AssistantBackend {

    private val json = Json { ignoreUnknownKeys = true }
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    override suspend fun respond(
        utterance: String,
        languageTag: String,
        installedApps: List<InstalledAppInfo>
    ): AssistantReply = withContext(Dispatchers.IO) {
        val url = endpointUrl.trim()
        if (url.isBlank()) {
            return@withContext LocalStubAssistantBackend().respond(utterance, languageTag, installedApps)
        }
        runCatching {
            val payload = json.encodeToString(HttpAssistantPayload(utterance, languageTag))
            val reqBuilder = Request.Builder()
                .url(url)
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
            if (apiKey.isNotBlank()) {
                reqBuilder.header("Authorization", "Bearer ${apiKey.trim()}")
            }
            client.newCall(reqBuilder.build()).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val body = resp.body?.string().orEmpty()
                val text = parseFlexibleReply(body).ifBlank { body.take(240) }
                AssistantReply(text = text)
            }
        }.getOrElse { err ->
            val isAr = languageTag.startsWith("ar", ignoreCase = true)
            AssistantReply(
                text = if (isAr) "تعذر الاتصال بالخادم الصوتي (${err.message})." else "HTTP assistant error (${err.message})."
            )
        }
    }

    private fun parseFlexibleReply(body: String): String {
        val obj = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull() ?: return ""
        obj["reply"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["text"]?.jsonPrimitive?.contentOrNull?.let { return it }
        obj["message"]?.jsonPrimitive?.contentOrNull?.let { return it }
        // Support OpenAI-style responses seamlessly
        return runCatching {
            obj["choices"]?.jsonArray?.firstOrNull()?.jsonObject
                ?.get("message")?.jsonObject
                ?.get("content")?.jsonPrimitive?.contentOrNull.orEmpty()
        }.getOrDefault("")
    }
}
