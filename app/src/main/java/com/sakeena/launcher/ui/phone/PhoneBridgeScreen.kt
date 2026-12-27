package com.sakeena.launcher.ui.phone

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.launcher.bridge.PhoneBridgeService
import com.sakeena.launcher.bridge.PhoneNotificationListener
import com.sakeena.launcher.data.AppLanguage
import com.sakeena.launcher.data.AppMode
import com.sakeena.launcher.i18n.LocalStrings
import com.sakeena.launcher.system.SystemIntegration
import com.sakeena.launcher.ui.SakeenaViewModel
import com.sakeena.launcher.ui.components.GlassCard
import com.sakeena.launcher.ui.components.SectionHeader
import com.sakeena.launcher.ui.components.StatusDot
import com.sakeena.launcher.ui.theme.LocalSakeenaPalette

@Composable
fun PhoneBridgeScreen(vm: SakeenaViewModel) {
    val context = LocalContext.current
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current

    val prefs by vm.preferences.collectAsState()
    val serviceState by PhoneBridgeService.state.collectAsState()
    val hasFiles by vm.hasFilesAccess.collectAsState()
    val notifEnabled = PhoneNotificationListener.isEnabled(context)

    val ip = serviceState.ipAddress.ifBlank { PhoneBridgeService.detectLocalIpv4() }
    val pin = serviceState.pin.ifBlank { prefs.bridgePin }
    val port = serviceState.port

    val qrBitmap = remember(ip, port, pin) {
        SystemIntegration.generateQrBitmap("sakeena://$ip:$port?pin=$pin", 360)
    }

    var clipboardText by remember { mutableStateOf(serviceState.sharedClipboard) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(palette.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Smartphone, null, tint = palette.accent)
                    }
                    Column {
                        Text("${strings.appTitle} • ${Build.MODEL}", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                        Text(strings.phoneModeTitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = {
                        vm.setLanguage(if (prefs.language == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR)
                    }) {
                        Icon(Icons.Rounded.Language, null, tint = palette.textSecondary)
                    }
                    IconButton(onClick = vm::cycleTheme) {
                        Icon(Icons.Rounded.Palette, null, tint = palette.textSecondary)
                    }
                }
            }

            // Main Bridge Power & Pairing Info Card
            GlassCard(
                borderColor = if (serviceState.isRunning) palette.success.copy(alpha = 0.5f) else palette.cardBorder
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusDot(active = serviceState.isRunning)
                        Text(
                            text = if (serviceState.isRunning) strings.bridgeActive else strings.bridgeStopped,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (serviceState.isRunning) palette.success else palette.textPrimary
                        )
                    }
                    Button(
                        onClick = {
                            if (serviceState.isRunning) {
                                PhoneBridgeService.stop(context)
                            } else {
                                PhoneBridgeService.start(context, pin)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (serviceState.isRunning) palette.danger else palette.accent,
                            contentColor = Color(0xFF04201C)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.PowerSettingsNew, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (serviceState.isRunning) strings.stopBridge else strings.startBridge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(126.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(8.dp)
                        ) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = "Pairing QR",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.cardBgElevated)
                                .padding(10.dp)
                        ) {
                            Text(strings.phoneIp, style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                            Text("$ip:$port", style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.goldSoft)
                                .padding(10.dp)
                        ) {
                            Text(strings.pairingPin, style = MaterialTheme.typography.labelSmall, color = palette.gold)
                            Text(pin, style = MaterialTheme.typography.headlineSmall, color = palette.gold, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(strings.bridgeInstructions, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                if (serviceState.lastEvent.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• ${serviceState.lastEvent}", style = MaterialTheme.typography.labelSmall, color = palette.accent)
                }
            }

            // Permissions Checklist for Honor 60
            GlassCard {
                SectionHeader(title = strings.launcherSetupSection, icon = Icons.Rounded.NotificationsActive)
                Spacer(modifier = Modifier.height(10.dp))

                PermissionRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = if (notifEnabled) strings.notifAccessGranted else strings.grantNotifAccess,
                    granted = notifEnabled,
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                PermissionRow(
                    icon = Icons.Rounded.Folder,
                    title = if (hasFiles) strings.storageAccessGranted else strings.grantFilesAccess,
                    granted = hasFiles,
                    onClick = { SystemIntegration.openAllFilesAccessSettings(context) }
                )
            }

            // Quick Clipboard Box to Share with Honor Pad X9
            GlassCard {
                SectionHeader(title = strings.quickSendClipboard, icon = Icons.Rounded.ContentPaste, iconTint = palette.gold)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = clipboardText,
                    onValueChange = { clipboardText = it },
                    placeholder = { Text(strings.clipboardHint) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        val content = clipboardText.ifBlank { vm.readTabletClipboard() }
                        if (content.isNotBlank()) {
                            PhoneBridgeService.updateSharedClipboard(content)
                            clipboardText = content
                            vm.showBanner(strings.copiedToast)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.gold, contentColor = Color(0xFF1A1405)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.quickSendClipboard, fontWeight = FontWeight.Bold)
                }
            }

            // Switch to Tablet Launcher Mode
            OutlinedButton(
                onClick = { vm.selectDeviceMode(AppMode.TABLET_LAUNCHER) },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.TabletMac, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.tabletModeTitle)
            }
        }
    }
}

@Composable
private fun PermissionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    granted: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(palette.cardBgElevated)
            .border(1.dp, if (granted) palette.success.copy(alpha = 0.4f) else palette.cardBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, null, tint = if (granted) palette.success else palette.gold, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
        }
        if (granted) {
            Icon(Icons.Rounded.CheckCircle, null, tint = palette.success, modifier = Modifier.size(20.dp))
        } else {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(palette.gold)
            )
        }
    }
}
