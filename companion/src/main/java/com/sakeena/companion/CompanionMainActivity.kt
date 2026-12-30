package com.sakeena.companion

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.sakeena.companion.ws.CompanionWebSocketServer
import java.net.Inet4Address
import java.net.NetworkInterface

class CompanionMainActivity : ComponentActivity() {

    private var notifPermissionState by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        notifPermissionState = CompanionNotificationListener.isEnabled(this)

        setContent {
            val scheme = darkColorScheme(
                primary = Color(0xFF14B8A6),
                onPrimary = Color(0xFF042F2E),
                background = Color(0xFF0C141E),
                surface = Color(0xFF132030),
                onBackground = Color(0xFFF1F5F9),
                onSurface = Color(0xFFF1F5F9)
            )
            MaterialTheme(colorScheme = scheme) {
                CompanionHomeScreen(
                    notifGranted = notifPermissionState,
                    onOpenNotifSettings = {
                        runCatching {
                            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        }
                    },
                    onStartBridge = { token ->
                        val intent = Intent(this, CompanionBridgeService::class.java).apply {
                            action = CompanionBridgeService.ACTION_START
                            putExtra(CompanionBridgeService.EXTRA_TOKEN, token)
                            putExtra(CompanionBridgeService.EXTRA_PORT, CompanionWebSocketServer.DEFAULT_PORT)
                        }
                        ContextCompat.startForegroundService(this, intent)
                    },
                    onStopBridge = {
                        val intent = Intent(this, CompanionBridgeService::class.java).apply {
                            action = CompanionBridgeService.ACTION_STOP
                        }
                        startService(intent)
                    },
                    onCopyText = { value ->
                        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("Sakina", value))
                        Toast.makeText(this, getString(R.string.copied_toast), Toast.LENGTH_SHORT).show()
                    },
                    onPushClipboard = {
                        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty().trim()
                        if (clip.isBlank()) {
                            Toast.makeText(this, getString(R.string.clipboard_empty_toast), Toast.LENGTH_SHORT).show()
                        } else {
                            CompanionBridgeService.pushClipboard(clip)
                            Toast.makeText(this, getString(R.string.clipboard_pushed_toast), Toast.LENGTH_SHORT).show()
                        }
                    },
                    onOpenUrl = { url ->
                        runCatching {
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        notifPermissionState = CompanionNotificationListener.isEnabled(this)
    }
}

@Composable
private fun CompanionHomeScreen(
    notifGranted: Boolean,
    onOpenNotifSettings: () -> Unit,
    onStartBridge: (String) -> Unit,
    onStopBridge: () -> Unit,
    onCopyText: (String) -> Unit,
    onPushClipboard: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val running by CompanionBridgeService.running.collectAsState()
    val clientCount by CompanionBridgeService.connectedClients.collectAsState()
    val received by CompanionBridgeService.receivedItems.collectAsState()

    var token by remember { mutableStateOf("123456") }
    val localIp = remember(running) { detectLocalIpv4() }
    val wsUrl = "ws://$localIp:${CompanionWebSocketServer.DEFAULT_PORT}"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                )
                Text(
                    text = stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(if (notifGranted) R.string.perm_granted else R.string.perm_missing),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (notifGranted) MaterialTheme.colorScheme.primary else Color(0xFFF59E0B)
                    )
                    if (!notifGranted) {
                        OutlinedButton(onClick = onOpenNotifSettings) {
                            Text(stringResource(R.string.perm_open_settings))
                        }
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.ws_address_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = wsUrl,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        TextButton(onClick = { onCopyText(wsUrl) }) {
                            Text(stringResource(R.string.copy_url))
                        }
                    }

                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it },
                        label = { Text(stringResource(R.string.token_label)) },
                        singleLine = true,
                        enabled = !running,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(
                        text = if (running) {
                            stringResource(R.string.status_running, clientCount)
                        } else {
                            stringResource(R.string.status_stopped)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (running) {
                            OutlinedButton(onClick = onStopBridge) {
                                Text(stringResource(R.string.stop_bridge))
                            }
                            Button(onClick = onPushClipboard) {
                                Text(stringResource(R.string.send_clipboard_btn))
                            }
                        } else {
                            Button(onClick = { onStartBridge(token) }) {
                                Text(stringResource(R.string.start_bridge))
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = stringResource(R.string.received_shares_title, received.size),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (received.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.received_shares_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
        } else {
            items(received, key = { it.id }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.text, style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { onCopyText(item.text) }) {
                                Text(stringResource(R.string.action_copy))
                            }
                            if (item.text.startsWith("http://", ignoreCase = true) ||
                                item.text.startsWith("https://", ignoreCase = true)
                            ) {
                                TextButton(onClick = { onOpenUrl(item.text) }) {
                                    Text(stringResource(R.string.action_open))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun detectLocalIpv4(): String {
    return runCatching {
        NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { it is Inet4Address && !it.isLoopbackAddress }
            ?.hostAddress
    }.getOrNull() ?: "192.168.1.10"
}
