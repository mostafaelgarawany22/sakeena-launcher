package com.sakeena.launcher.voice

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.VoiceBackendType
import com.sakeena.launcher.data.VoiceConfig
import com.sakeena.launcher.system.InstalledAppInfo
import com.sakeena.launcher.ui.settings.SettingsChip
import com.sakeena.launcher.ui.settings.SettingsSwitchRow
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun VoiceAssistantOverlay(
    voiceConfig: VoiceConfig,
    installedApps: List<InstalledAppInfo>,
    onRequestMicPermission: () -> Unit,
    onExecuteAction: (AssistantAction) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalSakinaTokens.current
    val scope = rememberCoroutineScope()

    var listening by remember { mutableStateOf(false) }
    var thinking by remember { mutableStateOf(false) }
    var transcript by remember { mutableStateOf("") }
    var replyText by remember { mutableStateOf("") }
    var typedInput by remember { mutableStateOf("") }

    val backend: AssistantBackend = remember(voiceConfig) {
        when (voiceConfig.backendType) {
            VoiceBackendType.LOCAL_STUB -> LocalStubAssistantBackend()
            VoiceBackendType.HTTP -> HttpAssistantBackend(voiceConfig.httpEndpoint, voiceConfig.httpApiKey)
        }
    }

    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var recognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    DisposableEffect(voiceConfig.languageTag) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.forLanguageTag(voiceConfig.languageTag)
            }
        }
        tts = engine
        val sr = if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
        recognizer = sr
        onDispose {
            runCatching { sr?.destroy() }
            runCatching { engine?.stop(); engine?.shutdown() }
        }
    }

    fun submitUtterance(text: String) {
        if (text.isBlank()) return
        transcript = text
        thinking = true
        scope.launch {
            val reply = backend.respond(text, voiceConfig.languageTag, installedApps)
            thinking = false
            replyText = reply.text
            runCatching {
                tts?.speak(reply.text, TextToSpeech.QUEUE_FLUSH, null, "sakina_reply")
            }
            if (reply.action != AssistantAction.None) {
                onExecuteAction(reply.action)
            }
        }
    }

    fun startListening() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            onRequestMicPermission()
            replyText = context.getString(R.string.voice_mic_permission)
            return
        }
        val sr = recognizer
        if (sr == null) {
            replyText = context.getString(R.string.voice_stt_unavailable)
            return
        }
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { listening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { listening = false }
            override fun onError(error: Int) { listening = false }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) transcript = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
            override fun onResults(results: Bundle?) {
                listening = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) submitUtterance(spoken)
            }
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceConfig.languageTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, voiceConfig.languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        listening = true
        runCatching { sr.startListening(intent) }.onFailure { listening = false }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable { onDismiss() }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.cornerRadius))
                .background(tokens.surface)
                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                .clickable(enabled = false) {}
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(stringResource(R.string.voice_title), style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
                    Text(voiceConfig.languageTag, style = MaterialTheme.typography.labelSmall, color = tokens.accent)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.clip(CircleShape).background(tokens.surfaceElevated)) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.action_close), tint = tokens.textPrimary)
                }
            }

            // Central Mic Orb
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(if (listening) tokens.danger else tokens.accent)
                    .clickable {
                        if (listening) {
                            runCatching { recognizer?.stopListening() }
                            listening = false
                        } else {
                            startListening()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (listening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = stringResource(R.string.voice_tap_to_speak),
                    tint = tokens.onAccent,
                    modifier = Modifier.size(36.dp)
                )
            }

            Text(
                text = when {
                    listening -> stringResource(R.string.voice_listening)
                    thinking -> stringResource(R.string.voice_thinking)
                    else -> stringResource(R.string.voice_tap_to_speak)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary
            )

            if (transcript.isNotBlank()) {
                Text(
                    text = "“$transcript”",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = tokens.textPrimary,
                    textAlign = TextAlign.Center
                )
            }

            if (replyText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                        .background(tokens.accentSoft)
                        .padding(12.dp)
                ) {
                    Text(replyText, style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
                }
            }

            // Text fallback input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = typedInput,
                    onValueChange = { typedInput = it },
                    placeholder = { Text(stringResource(R.string.voice_text_fallback_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(tokens.cornerRadius),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (typedInput.isNotBlank()) {
                            val t = typedInput
                            typedInput = ""
                            submitUtterance(t)
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(tokens.accentSoft)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, stringResource(R.string.action_send), tint = tokens.accent)
                }
            }
        }
    }
}

@Composable
fun VoiceSettingsPane(
    voice: VoiceConfig,
    longPressOpensVoice: Boolean,
    onToggleLongPressVoice: (Boolean) -> Unit,
    onUpdateVoice: ((VoiceConfig) -> VoiceConfig) -> Unit
) {
    val tokens = LocalSakinaTokens.current

    SettingsSwitchRow(
        label = stringResource(R.string.voice_show_mic),
        checked = voice.showFloatingMic,
        onCheckedChange = { onUpdateVoice { cur -> cur.copy(showFloatingMic = it) } }
    )

    SettingsSwitchRow(
        label = stringResource(R.string.voice_long_press_toggle),
        checked = longPressOpensVoice,
        onCheckedChange = onToggleLongPressVoice
    )

    Text(stringResource(R.string.voice_long_press_hint), style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)

    Text(stringResource(R.string.voice_language_label), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsChip(stringResource(R.string.voice_lang_ar_eg), voice.languageTag == "ar-EG") {
            onUpdateVoice { it.copy(languageTag = "ar-EG") }
        }
        SettingsChip(stringResource(R.string.voice_lang_ar_sa), voice.languageTag == "ar-SA") {
            onUpdateVoice { it.copy(languageTag = "ar-SA") }
        }
        SettingsChip(stringResource(R.string.voice_lang_en_us), voice.languageTag == "en-US") {
            onUpdateVoice { it.copy(languageTag = "en-US") }
        }
    }

    HorizontalDivider(color = tokens.border)

    Text(stringResource(R.string.voice_backend_label), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SettingsChip(stringResource(R.string.voice_backend_local), voice.backendType == VoiceBackendType.LOCAL_STUB) {
            onUpdateVoice { it.copy(backendType = VoiceBackendType.LOCAL_STUB) }
        }
        SettingsChip(stringResource(R.string.voice_backend_http), voice.backendType == VoiceBackendType.HTTP) {
            onUpdateVoice { it.copy(backendType = VoiceBackendType.HTTP) }
        }
    }

    if (voice.backendType == VoiceBackendType.HTTP) {
        OutlinedTextField(
            value = voice.httpEndpoint,
            onValueChange = { url -> onUpdateVoice { it.copy(httpEndpoint = url) } },
            label = { Text(stringResource(R.string.voice_http_url)) },
            placeholder = { Text("https://api.example.com/v1/assistant") },
            singleLine = true,
            shape = RoundedCornerShape(tokens.cornerRadius),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = voice.httpApiKey,
            onValueChange = { key -> onUpdateVoice { it.copy(httpApiKey = key) } },
            label = { Text(stringResource(R.string.voice_http_key)) },
            singleLine = true,
            shape = RoundedCornerShape(tokens.cornerRadius),
            modifier = Modifier.fillMaxWidth()
        )
    }

    HorizontalDivider(color = tokens.border)

    Text(
        text = stringResource(R.string.voice_wakeword_note),
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textMuted
    )
}
