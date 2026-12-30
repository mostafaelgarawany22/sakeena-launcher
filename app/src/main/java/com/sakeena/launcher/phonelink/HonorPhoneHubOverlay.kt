package com.sakeena.launcher.phonelink

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Phonelink
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.PhoneLinkConfig
import com.sakeena.launcher.notifications.ActiveNotificationItem
import com.sakeena.launcher.ui.settings.SettingsChip

/**
 * Unified Phone Hub prioritizing HONOR Smart Control / HONOR Connect / MagicRing
 * with an optional Wi-Fi Companion Bridge tab for mirrored notifications inside Sakina.
 */
@Composable
fun HonorPhoneHubOverlay(
    phoneConfig: PhoneLinkConfig,
    connectionState: PhoneLinkState,
    lastError: String?,
    mirroredNotifications: List<ActiveNotificationItem>,
    lastReceivedClipboard: String?,
    onUpdatePhoneConfig: ((PhoneLinkConfig) -> PhoneLinkConfig) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onSendToPhone: (String) -> Unit,
    onSyncClipboardStub: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    val discovered = remember { HonorSmartControlHelper.discoverHonorServices(context) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable { onDismiss() }
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.cornerRadius))
                .background(tokens.drawerBackground)
                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(tokens.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Phonelink, null, tint = tokens.accent, modifier = Modifier.size(22.dp))
                    }
                    Column {
                        Text(stringResource(R.string.honor_hub_title), style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                        Text(stringResource(R.string.honor_hub_subtitle), style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.clip(CircleShape).background(tokens.surfaceElevated)) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.action_close), tint = tokens.textPrimary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsChip(stringResource(R.string.honor_tab_native), tab == 0) { tab = 0 }
                SettingsChip(stringResource(R.string.honor_tab_wifi_bridge), tab == 1) { tab = 1 }
            }

            if (tab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(tokens.cornerRadius))
                        .background(tokens.surface)
                        .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.honor_native_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textPrimary
                    )

                    Button(
                        onClick = { HonorSmartControlHelper.launchHonorSmartControl(context) },
                        shape = RoundedCornerShape(tokens.cornerRadius),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Phonelink, null, modifier = Modifier.size(18.dp))
                        Text(
                            text = "  ${stringResource(R.string.honor_launch_smart_control)}",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { HonorSmartControlHelper.openWirelessProjection(context) },
                            shape = RoundedCornerShape(tokens.cornerRadius),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Cast, null, modifier = Modifier.size(16.dp))
                            Text("  ${stringResource(R.string.honor_wireless_projection)}")
                        }
                        OutlinedButton(
                            onClick = { HonorSmartControlHelper.openBluetoothSettings(context) },
                            shape = RoundedCornerShape(tokens.cornerRadius),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Bluetooth, null, modifier = Modifier.size(16.dp))
                            Text("  ${stringResource(R.string.qs_bluetooth)}")
                        }
                    }

                    if (discovered.isNotEmpty()) {
                        HorizontalDivider(color = tokens.border)
                        Text(
                            text = stringResource(R.string.honor_detected_services),
                            style = MaterialTheme.typography.labelLarge,
                            color = tokens.accent
                        )
                        discovered.forEach { svc ->
                            OutlinedButton(
                                onClick = { runCatching { context.startActivity(svc.launchIntent) } },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("${svc.label} (${svc.packageName})")
                            }
                        }
                    }

                    HorizontalDivider(color = tokens.border)
                    Text(
                        text = stringResource(R.string.honor_steps_guide),
                        style = MaterialTheme.typography.bodySmall,
                        color = tokens.textSecondary
                    )
                }
            } else {
                PhoneLinkSettingsPane(
                    phoneConfig = phoneConfig,
                    connectionState = connectionState,
                    lastError = lastError,
                    mirroredNotifications = mirroredNotifications,
                    lastReceivedClipboard = lastReceivedClipboard,
                    onUpdatePhoneConfig = onUpdatePhoneConfig,
                    onConnect = onConnect,
                    onDisconnect = onDisconnect,
                    onSendToPhone = onSendToPhone,
                    onSyncClipboardStub = onSyncClipboardStub
                )
            }
        }
    }
}
