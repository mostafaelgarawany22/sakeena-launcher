package com.sakeena.launcher.ui.tablet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sakeena.launcher.bridge.BridgeConstants
import com.sakeena.launcher.bridge.DiscoveredBridge
import com.sakeena.launcher.bridge.RemoteFileItem
import com.sakeena.launcher.data.AppLanguage
import com.sakeena.launcher.data.LauncherPreferences
import com.sakeena.launcher.data.QuickNote
import com.sakeena.launcher.data.TaskItem
import com.sakeena.launcher.data.ThemePreset
import com.sakeena.launcher.i18n.LocalStrings
import com.sakeena.launcher.islamic.PrayerTimesCalculator
import com.sakeena.launcher.system.InstalledApp
import com.sakeena.launcher.system.SystemIntegration
import com.sakeena.launcher.ui.PhoneBridgeClientState
import com.sakeena.launcher.ui.components.AppIconTile
import com.sakeena.launcher.ui.components.PillChip
import com.sakeena.launcher.ui.components.SectionHeader
import com.sakeena.launcher.ui.components.StatusDot
import com.sakeena.launcher.ui.theme.LocalSakeenaPalette
import com.sakeena.launcher.ui.theme.paletteFor
import java.io.File

@Composable
private fun OverlayShell(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onDismiss: () -> Unit,
    headerExtra: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable { onDismiss() }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 880.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(28.dp))
                .background(palette.islandBg)
                .border(1.dp, palette.cardBorder, RoundedCornerShape(28.dp))
                .clickable(enabled = false) {}
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                    }
                    Text(title, style = MaterialTheme.typography.headlineSmall, color = palette.textPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (headerExtra != null) headerExtra()
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(palette.cardBgElevated)
                    ) {
                        Icon(Icons.Rounded.Close, strings.close, tint = palette.textSecondary)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Box(modifier = Modifier.weight(1f)) {
                content()
            }
        }
    }
}

@Composable
fun PhoneHubOverlay(
    phoneState: PhoneBridgeClientState,
    discovered: List<DiscoveredBridge>,
    savedHost: String,
    savedPort: Int,
    savedPin: String,
    onConnect: (String, Int, String) -> Unit,
    onDisconnect: () -> Unit,
    onRefresh: () -> Unit,
    onDismissNotification: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onPullClipboard: () -> Unit,
    onPushClipboard: (String?) -> Unit,
    onLaunchPhoneApp: (String) -> Unit,
    onOpenUrlOnPhone: (String) -> Unit,
    onRingPhone: () -> Unit,
    onOpenHonorConnect: () -> Unit,
    onOpenPhoneFiles: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    var hostInput by remember(savedHost) { mutableStateOf(savedHost) }
    var portInput by remember(savedPort) { mutableStateOf(savedPort.toString()) }
    var pinInput by remember(savedPin) { mutableStateOf(savedPin) }
    var activeTab by remember { mutableIntStateOf(0) }
    var urlDraft by remember { mutableStateOf("") }
    var clipDraft by remember { mutableStateOf("") }
    var appQuery by remember { mutableStateOf("") }

    OverlayShell(
        title = strings.phoneHubTitle,
        icon = Icons.Rounded.Smartphone,
        onDismiss = onDismiss,
        headerExtra = {
            if (phoneState.connected) {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, strings.refresh, tint = palette.accent)
                }
            }
        }
    ) {
        if (!phoneState.connected) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(strings.bridgeInstructions, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)

                if (discovered.isNotEmpty()) {
                    Text(strings.discoveredDevices, style = MaterialTheme.typography.titleSmall, color = palette.accent)
                    discovered.forEach { d ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.cardBgElevated)
                                .border(1.dp, palette.accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                .clickable {
                                    hostInput = d.host
                                    portInput = d.port.toString()
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(d.serviceName, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                Text("${d.host}:${d.port}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                            StatusDot(active = true)
                        }
                    }
                }

                Text(strings.manualConnect, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = hostInput,
                        onValueChange = { hostInput = it },
                        label = { Text(strings.phoneIp) },
                        placeholder = { Text("192.168.1.5") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(2f)
                    )
                    OutlinedTextField(
                        value = portInput,
                        onValueChange = { portInput = it.filter { c -> c.isDigit() }.take(5) },
                        label = { Text("Port") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it.filter { c -> c.isDigit() }.take(6) },
                    label = { Text(strings.pairingPin) },
                    placeholder = { Text("123456") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!phoneState.error.isNullOrBlank()) {
                    Text(phoneState.error, style = MaterialTheme.typography.bodySmall, color = palette.danger)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            onConnect(
                                hostInput,
                                portInput.toIntOrNull() ?: BridgeConstants.DEFAULT_PORT,
                                pinInput
                            )
                        },
                        enabled = !phoneState.connecting && hostInput.isNotBlank() && pinInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04201C)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(if (phoneState.connecting) strings.connecting else strings.connectBtn, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onOpenHonorConnect, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.CastConnected, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.honorConnectShortcut)
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Status & Disconnect Strip
                val info = phoneState.deviceInfo
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardBgElevated)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusDot(active = true)
                        Column {
                            Text(
                                text = "${info?.manufacturer.orEmpty()} ${info?.model ?: "Honor 60"}",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Android ${info?.androidVersion.orEmpty()} • ${info?.batteryPercent ?: 0}% • ${info?.freeStorageMb?.div(1024) ?: 0} GB free",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PillChip(label = strings.phoneFiles, icon = Icons.Rounded.Folder, selected = true, onClick = onOpenPhoneFiles)
                        PillChip(label = strings.disconnectBtn, tint = palette.danger, onClick = onDisconnect)
                    }
                }

                // Subtabs
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillChip(
                        label = "${strings.phoneNotifications} (${phoneState.notifications.size})",
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 }
                    )
                    PillChip(
                        label = "${strings.phoneApps} (${phoneState.phoneApps.size})",
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 }
                    )
                    PillChip(
                        label = strings.openLinkOnPhone,
                        selected = activeTab == 2,
                        tint = palette.gold,
                        onClick = { activeTab = 2 }
                    )
                }

                when (activeTab) {
                    0 -> {
                        if (phoneState.notifications.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(strings.noNotifications, color = palette.textMuted)
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(phoneState.notifications, key = { it.key }) { n ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(palette.cardBgElevated)
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "${n.appName} — ${n.title}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                n.text,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                        if (!n.otpCode.isNullOrBlank()) {
                                            PillChip(
                                                label = "${strings.copyCode} ${n.otpCode}",
                                                selected = true,
                                                tint = palette.gold,
                                                onClick = { onCopyText(n.otpCode) }
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        IconButton(onClick = { onDismissNotification(n.key) }) {
                                            Icon(Icons.Rounded.NotificationsOff, strings.dismiss, tint = palette.textMuted)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        OutlinedTextField(
                            value = appQuery,
                            onValueChange = { appQuery = it },
                            placeholder = { Text(strings.searchEverything) },
                            leadingIcon = { Icon(Icons.Rounded.Search, null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        val filtered = phoneState.phoneApps.filter {
                            appQuery.isBlank() || it.label.contains(appQuery, ignoreCase = true)
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 140.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filtered, key = { it.packageName }) { app ->
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.cardBgElevated)
                                        .clickable { onLaunchPhoneApp(app.packageName) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(palette.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(app.label.take(1).uppercase(), color = palette.accent, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        app.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Open URL on Honor 60
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = urlDraft,
                                    onValueChange = { urlDraft = it },
                                    placeholder = { Text(strings.enterUrlHint) },
                                    leadingIcon = { Icon(Icons.Rounded.Link, null) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        if (urlDraft.isNotBlank()) {
                                            onOpenUrlOnPhone(urlDraft)
                                            urlDraft = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(strings.sendBtn)
                                }
                            }

                            // Custom Clipboard Push/Pull
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = clipDraft,
                                    onValueChange = { clipDraft = it },
                                    placeholder = { Text(strings.clipboardHint) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        onPushClipboard(clipDraft.ifBlank { null })
                                        clipDraft = ""
                                    },
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, null, modifier = Modifier.size(16.dp))
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PillChip(label = strings.pasteFromPhone, icon = Icons.Rounded.ContentPaste, selected = true, onClick = onPullClipboard)
                                PillChip(label = strings.ringPhone, icon = Icons.Rounded.RingVolume, tint = palette.gold, onClick = onRingPhone)
                                PillChip(label = strings.honorConnectShortcut, icon = Icons.Rounded.CastConnected, onClick = onOpenHonorConnect)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FullFileExplorerOverlay(
    initialPhoneTab: Boolean,
    localPath: String,
    localFiles: List<RemoteFileItem>,
    phonePath: String,
    phoneParentPath: String?,
    phoneFiles: List<RemoteFileItem>,
    phoneConnected: Boolean,
    hasLocalFilesAccess: Boolean,
    onNavigateLocal: (String) -> Unit,
    onNavigatePhone: (String) -> Unit,
    onOpenLocalFile: (RemoteFileItem) -> Unit,
    onSendLocalToPhone: (RemoteFileItem) -> Unit,
    onDownloadPhoneFile: (RemoteFileItem, Boolean) -> Unit,
    onGrantFilesAccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    var showPhone by remember(initialPhoneTab) { mutableStateOf(initialPhoneTab) }

    OverlayShell(
        title = strings.unifiedFilesTitle,
        icon = Icons.Rounded.Folder,
        onDismiss = onDismiss,
        headerExtra = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PillChip(label = strings.tabletStorage, selected = !showPhone, onClick = { showPhone = false })
                PillChip(
                    label = strings.phoneStorage,
                    selected = showPhone,
                    tint = palette.gold,
                    onClick = {
                        showPhone = true
                        if (phoneConnected) onNavigatePhone(phonePath.ifBlank { "@downloads" })
                    }
                )
            }
        }
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!showPhone) {
                    val parent = File(localPath).parentFile?.absolutePath
                    if (parent != null) {
                        PillChip(label = strings.backFolder, icon = Icons.AutoMirrored.Rounded.ArrowBack, onClick = { onNavigateLocal(parent) })
                    }
                } else if (phoneParentPath != null) {
                    PillChip(label = strings.backFolder, icon = Icons.AutoMirrored.Rounded.ArrowBack, onClick = { onNavigatePhone(phoneParentPath) })
                }

                listOf(
                    "@downloads" to strings.downloads,
                    "@documents" to strings.documents,
                    "@pictures" to strings.pictures,
                    "@root" to strings.allFiles
                ).forEach { (shortcut, label) ->
                    PillChip(
                        label = label,
                        onClick = {
                            if (!showPhone) onNavigateLocal(shortcut) else onNavigatePhone(shortcut)
                        }
                    )
                }
            }

            Text(
                text = if (!showPhone) localPath else "/$phonePath",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!showPhone && !hasLocalFilesAccess) {
                Button(onClick = onGrantFilesAccess) {
                    Text(strings.grantFilesAccess)
                }
            } else if (showPhone && !phoneConnected) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(strings.pairPhone, color = palette.gold)
                }
            } else {
                val list = if (!showPhone) localFiles else phoneFiles
                if (list.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(strings.folderEmpty, color = palette.textMuted)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(list, key = { it.path }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.cardBgElevated)
                                    .clickable {
                                        if (item.isDirectory) {
                                            if (!showPhone) onNavigateLocal(item.path) else onNavigatePhone(item.path)
                                        } else {
                                            if (!showPhone) onOpenLocalFile(item) else onDownloadPhoneFile(item, true)
                                        }
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = fileIconFor(item),
                                    contentDescription = null,
                                    tint = if (item.isDirectory) palette.gold else palette.accent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    if (!item.isDirectory) {
                                        Text(SystemIntegration.formatFileSize(item.sizeBytes), style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
                                    }
                                }
                                if (!item.isDirectory) {
                                    if (!showPhone && phoneConnected) {
                                        PillChip(label = strings.sendToPhone, icon = Icons.Rounded.Upload, tint = palette.gold, onClick = { onSendLocalToPhone(item) })
                                    } else if (showPhone) {
                                        PillChip(label = strings.downloadToTablet, icon = Icons.Rounded.Download, selected = true, onClick = { onDownloadPhoneFile(item, true) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppDrawerOverlay(
    apps: List<InstalledApp>,
    pinnedPackages: List<String>,
    tasks: List<TaskItem>,
    notes: List<QuickNote>,
    onLaunchApp: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("all") }
    var menuForPkg by remember { mutableStateOf<String?>(null) }

    val filteredApps = remember(apps, query, category) {
        apps.filter { app ->
            val matchCat = category == "all" || app.categoryHint == category
            val matchQ = query.isBlank() ||
                app.label.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            matchCat && matchQ
        }
    }

    val matchingTasks = remember(tasks, query) {
        if (query.isBlank()) emptyList() else tasks.filter { it.title.contains(query, ignoreCase = true) }
    }
    val matchingNotes = remember(notes, query) {
        if (query.isBlank()) emptyList() else notes.filter {
            it.title.contains(query, ignoreCase = true) || it.body.contains(query, ignoreCase = true)
        }
    }

    OverlayShell(
        title = strings.allApps,
        icon = Icons.Rounded.Apps,
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchEverything) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = palette.accent) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.cardBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillChip(label = strings.allApps, selected = category == "all", onClick = { category = "all" })
                PillChip(label = strings.focusAndTasksTitle.substringBefore(" "), selected = category == "productivity", onClick = { category = "productivity" })
                PillChip(label = strings.settingsTitle.substringBefore(" "), selected = category == "tools", onClick = { category = "tools" })
            }

            if (matchingTasks.isNotEmpty() || matchingNotes.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.cardBgElevated)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    matchingTasks.take(2).forEach {
                        Text("✓ ${it.title}", style = MaterialTheme.typography.bodySmall, color = palette.accent)
                    }
                    matchingNotes.take(2).forEach {
                        Text("✎ ${it.title}", style = MaterialTheme.typography.bodySmall, color = palette.gold)
                    }
                }
            }

            if (filteredApps.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(strings.noAppsFound, color = palette.textMuted)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val isPinned = pinnedPackages.contains(app.packageName)
                        Box {
                            AppIconTile(
                                label = app.label,
                                packageName = app.packageName,
                                iconSize = 54.dp,
                                onClick = {
                                    onLaunchApp(app.packageName)
                                    onDismiss()
                                },
                                onLongClick = { menuForPkg = app.packageName },
                                modifier = Modifier.fillMaxWidth()
                            )
                            DropdownMenu(
                                expanded = menuForPkg == app.packageName,
                                onDismissRequest = { menuForPkg = null }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(if (isPinned) strings.unpinFromDock else strings.pinToDock) },
                                    leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
                                    onClick = {
                                        onTogglePin(app.packageName)
                                        menuForPkg = null
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(strings.appInfo) },
                                    leadingIcon = { Icon(Icons.Rounded.Info, null) },
                                    onClick = {
                                        onOpenAppInfo(app.packageName)
                                        menuForPkg = null
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsOverlay(
    prefs: LauncherPreferences,
    onSelectTheme: (ThemePreset) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectCity: (String) -> Unit,
    onToggleWallpaper: (Boolean) -> Unit,
    onSelectDhikrInterval: (Int) -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    onSwitchToPhoneBridge: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    val isArabic = prefs.language == AppLanguage.AR

    OverlayShell(
        title = strings.settingsTitle,
        icon = Icons.Rounded.Settings,
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Theme presets
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = strings.themeSection, icon = Icons.Rounded.Palette)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        ThemePreset.DARK_GLASS to strings.themeDarkGlass,
                        ThemePreset.CALM_LIGHT to strings.themeCalmLight,
                        ThemePreset.PURE_BLACK to strings.themePureBlack,
                        ThemePreset.EMERALD_MIST to strings.themeEmeraldMist
                    ).forEach { (preset, name) ->
                        val p = paletteFor(preset)
                        val selected = prefs.theme == preset
                        Column(
                            modifier = Modifier
                                .width(136.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(p.bgBottom)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) palette.accent else p.cardBorder,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { onSelectTheme(preset) }
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(p.accent))
                                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(p.gold))
                                Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(p.cardBgElevated))
                            }
                            Text(name, style = MaterialTheme.typography.labelMedium, color = p.textPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Language
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = strings.languageSection, icon = Icons.Rounded.Language)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillChip(label = "العربية (RTL)", selected = prefs.language == AppLanguage.AR, onClick = { onSelectLanguage(AppLanguage.AR) })
                    PillChip(label = "English (LTR)", selected = prefs.language == AppLanguage.EN, onClick = { onSelectLanguage(AppLanguage.EN) })
                }
            }

            // Prayer City
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = strings.citySection, icon = Icons.Rounded.LocationCity, iconTint = palette.gold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrayerTimesCalculator.cities.forEach { city ->
                        PillChip(
                            label = if (isArabic) city.nameAr else city.nameEn,
                            selected = prefs.cityId == city.id,
                            tint = palette.gold,
                            onClick = { onSelectCity(city.id) }
                        )
                    }
                }
            }

            // Dhikr refresh interval
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.dhikrInterval, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(1, 2, 5, 10, 15).forEach { mins ->
                        PillChip(
                            label = "$mins ${strings.everyMinutes}",
                            selected = prefs.wellness.dhikrIntervalMinutes == mins,
                            onClick = { onSelectDhikrInterval(mins) }
                        )
                    }
                }
            }

            // Wallpaper & Launcher System actions
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = strings.launcherSetupSection, icon = Icons.Rounded.Home)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.cardBgElevated)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(strings.useSystemWallpaper, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, modifier = Modifier.weight(1f))
                    Switch(checked = prefs.useSystemWallpaper, onCheckedChange = onToggleWallpaper)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onOpenDefaultLauncher,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color(0xFF04201C)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.setAsDefaultLauncher, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            onSwitchToPhoneBridge()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.switchDeviceMode)
                    }
                }
            }
        }
    }
}
