package com.sakeena.launcher.phonelink

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.PhoneLinkConfig
import com.sakeena.launcher.notifications.ActiveNotificationItem
import com.sakeena.launcher.ui.settings.SettingsSwitchRow

@Composable
fun PhoneLinkSettingsPane(
    phoneConfig: PhoneLinkConfig,
    connectionState: PhoneLinkState,
    lastError: String?,
    mirroredNotifications: List<ActiveNotificationItem>,
    lastReceivedClipboard: String?,
    onUpdatePhoneConfig: ((PhoneLinkConfig) -> PhoneLinkConfig) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onSendToPhone: (String) -> Unit,
    onSyncClipboardStub: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var shareDraft by remember { mutableStateOf("") }

    // Primary Honor Smart Control / HONOR Connect / MagicRing Card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.accentSoft.copy(alpha = 0.55f))
            .border(1.dp, tokens.accent.copy(alpha = 0.45f), RoundedCornerShape(tokens.cornerRadius))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.honor_tab_native),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = tokens.textPrimary
        )
        Text(
            text = stringResource(R.string.honor_native_desc),
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { HonorSmartControlHelper.launchHonorSmartControl(context) },
                shape = RoundedCornerShape(tokens.cornerRadius),
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.honor_launch_smart_control), maxLines = 1)
            }
            OutlinedButton(
                onClick = { HonorSmartControlHelper.openWirelessProjection(context) },
                shape = RoundedCornerShape(tokens.cornerRadius)
            ) {
                Text(stringResource(R.string.honor_wireless_projection))
            }
        }
    }

    HorizontalDivider(color = tokens.border)

    SettingsSwitchRow(
        label = stringResource(R.string.phone_enable_toggle),
        checked = phoneConfig.enabled,
        onCheckedChange = { enabled ->
            onUpdatePhoneConfig { cur -> cur.copy(enabled = enabled) }
            if (!enabled) onDisconnect()
        }
    )

    if (!phoneConfig.enabled) {
        Text(
            text = stringResource(R.string.phone_disabled_note),
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textSecondary
        )
        return
    }

    Text(
        text = stringResource(R.string.phone_companion_hint),
        style = MaterialTheme.typography.bodySmall,
        color = tokens.textSecondary
    )

    val statusText = when (connectionState) {
        PhoneLinkState.DISCONNECTED -> stringResource(R.string.phone_status_disconnected)
        PhoneLinkState.CONNECTING -> stringResource(R.string.phone_status_connecting)
        PhoneLinkState.CONNECTED -> stringResource(R.string.phone_status_connected)
        PhoneLinkState.ERROR -> stringResource(R.string.phone_status_error, lastError.orEmpty())
    }
    val statusColor = when (connectionState) {
        PhoneLinkState.CONNECTED -> tokens.accent
        PhoneLinkState.ERROR -> tokens.danger
        else -> tokens.textSecondary
    }

    Text(
        text = statusText,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = statusColor
    )

    OutlinedTextField(
        value = phoneConfig.wsUrl,
        onValueChange = { url -> onUpdatePhoneConfig { it.copy(wsUrl = url) } },
        label = { Text(stringResource(R.string.phone_ws_url)) },
        placeholder = { Text(stringResource(R.string.phone_ws_hint)) },
        singleLine = true,
        shape = RoundedCornerShape(tokens.cornerRadius),
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = phoneConfig.pairingToken,
        onValueChange = { tok -> onUpdatePhoneConfig { it.copy(pairingToken = tok) } },
        label = { Text(stringResource(R.string.phone_ws_token)) },
        singleLine = true,
        shape = RoundedCornerShape(tokens.cornerRadius),
        modifier = Modifier.fillMaxWidth()
    )

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (connectionState == PhoneLinkState.CONNECTED || connectionState == PhoneLinkState.CONNECTING) {
            OutlinedButton(onClick = onDisconnect, shape = RoundedCornerShape(tokens.cornerRadius)) {
                Text(stringResource(R.string.phone_disconnect_btn))
            }
        } else {
            Button(onClick = onConnect, shape = RoundedCornerShape(tokens.cornerRadius)) {
                Text(stringResource(R.string.phone_connect_btn))
            }
        }
        OutlinedButton(onClick = onSyncClipboardStub, shape = RoundedCornerShape(tokens.cornerRadius)) {
            Text(stringResource(R.string.phone_clipboard_stub))
        }
    }

    if (!lastReceivedClipboard.isNullOrBlank()) {
        Text(
            text = stringResource(R.string.phone_last_clipboard, lastReceivedClipboard),
            style = MaterialTheme.typography.bodySmall,
            color = tokens.accent
        )
    }

    HorizontalDivider(color = tokens.border)

    // Send-to-Phone share box
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = shareDraft,
            onValueChange = { shareDraft = it },
            placeholder = { Text(stringResource(R.string.phone_send_text_hint)) },
            singleLine = true,
            shape = RoundedCornerShape(tokens.cornerRadius),
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = {
                if (shareDraft.isNotBlank()) {
                    onSendToPhone(shareDraft)
                    shareDraft = ""
                }
            },
            shape = RoundedCornerShape(tokens.cornerRadius)
        ) {
            Text(stringResource(R.string.phone_send_action))
        }
    }

    HorizontalDivider(color = tokens.border)

    Text(
        text = stringResource(R.string.phone_mirrored_title, mirroredNotifications.size),
        style = MaterialTheme.typography.titleSmall,
        color = tokens.textPrimary
    )

    if (mirroredNotifications.isEmpty()) {
        Text(
            text = stringResource(R.string.phone_empty_mirrored),
            style = MaterialTheme.typography.bodySmall,
            color = tokens.textMuted
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            mirroredNotifications.take(15).forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                        .background(tokens.surfaceElevated)
                        .border(1.dp, tokens.border, RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${item.appName} • ${item.title}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.text.isNotBlank()) {
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
