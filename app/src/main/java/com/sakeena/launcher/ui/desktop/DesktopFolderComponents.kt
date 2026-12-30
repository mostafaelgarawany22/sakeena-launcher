package com.sakeena.launcher.ui.desktop

import android.graphics.Bitmap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.AppFolder
import com.sakeena.launcher.system.InstalledAppInfo
import com.sakeena.launcher.ui.components.AppIconImage
import com.sakeena.launcher.ui.components.LauncherAppTile

/**
 * Windows 11-style frosted 2x2 Desktop Folder tile showing mini previews of up to 4 apps
 * inside the folder plus combined unread notification badge.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopFolderTile(
    folder: AppFolder?,
    fallbackLabel: String,
    installedApps: List<InstalledAppInfo>,
    badgeCounts: Map<String, Int>,
    badgesEnabled: Boolean,
    iconSize: Dp,
    labelSizeSp: Int,
    showLabel: Boolean,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    val appLookup = remember(installedApps) { installedApps.associateBy { it.packageName } }
    val previewApps = remember(folder?.packages, appLookup) {
        folder?.packages.orEmpty().mapNotNull { appLookup[it] }.take(4)
    }
    val totalBadges = remember(folder?.packages, badgeCounts, badgesEnabled) {
        if (!badgesEnabled) 0 else folder?.packages.orEmpty().sumOf { badgeCounts[it] ?: 0 }
    }
    val title = folder?.name?.ifBlank { fallbackLabel } ?: fallbackLabel

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape((iconSize.value * 0.28f).dp))
                    .background(tokens.surface.copy(alpha = 0.84f))
                    .border(1.dp, tokens.accent.copy(alpha = 0.50f), RoundedCornerShape((iconSize.value * 0.28f).dp))
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                if (previewApps.isEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = title,
                        tint = tokens.accent,
                        modifier = Modifier.size(iconSize * 0.54f)
                    )
                } else {
                    val miniSize = (iconSize - 14.dp) / 2f
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            previewApps.getOrNull(0)?.let { app ->
                                AppIconImage(app.packageName, app.label, miniSize, 0, iconCacheVersion, iconLoader)
                            } ?: Spacer(Modifier.size(miniSize))
                            previewApps.getOrNull(1)?.let { app ->
                                AppIconImage(app.packageName, app.label, miniSize, 0, iconCacheVersion, iconLoader)
                            } ?: Spacer(Modifier.size(miniSize))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            previewApps.getOrNull(2)?.let { app ->
                                AppIconImage(app.packageName, app.label, miniSize, 0, iconCacheVersion, iconLoader)
                            } ?: Spacer(Modifier.size(miniSize))
                            previewApps.getOrNull(3)?.let { app ->
                                AppIconImage(app.packageName, app.label, miniSize, 0, iconCacheVersion, iconLoader)
                            } ?: Spacer(Modifier.size(miniSize))
                        }
                    }
                }
            }

            if (totalBadges > 0) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(tokens.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (totalBadges > 99) "99" else totalBadges.toString(),
                        color = tokens.onAccent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = tokens.textPrimary,
                fontSize = labelSizeSp.sp,
                lineHeight = (labelSizeSp + 3).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Windows 11 Frosted Folder Popup Overlay with inline rename and 1-tap Add/Remove apps picker.
 */
@Composable
fun DesktopFolderPopupOverlay(
    folder: AppFolder,
    installedApps: List<InstalledAppInfo>,
    badgeCounts: Map<String, Int>,
    badgesEnabled: Boolean,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap?,
    onLaunchApp: (String) -> Unit,
    onRenameFolder: (folderId: String, newName: String) -> Unit,
    onToggleAppInFolder: (folderId: String, packageName: String) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    var editingName by remember(folder.id) { mutableStateOf(false) }
    var nameDraft by remember(folder.id, folder.name) { mutableStateOf(folder.name) }
    var editingApps by remember(folder.id) { mutableStateOf(false) }
    var searchQuery by remember(folder.id) { mutableStateOf("") }

    val folderApps = remember(folder.packages, installedApps) {
        val lookup = installedApps.associateBy { it.packageName }
        folder.packages.mapNotNull { lookup[it] }
    }
    val filteredAllApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) installedApps
        else installedApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.54f))
            .clickable { onDismiss() }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.cornerRadius))
                .background(tokens.drawerBackground)
                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                .clickable(enabled = false) {}
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (editingName) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(stringResource(R.string.folder_rename)) }
                    )
                    IconButton(onClick = {
                        onRenameFolder(folder.id, nameDraft)
                        editingName = false
                    }) {
                        Icon(Icons.Rounded.Check, stringResource(R.string.action_save), tint = tokens.accent)
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Folder, null, tint = tokens.accent, modifier = Modifier.size(24.dp))
                        Column {
                            Text(
                                text = folder.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = tokens.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.folder_apps_count, folderApps.size),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.textSecondary
                            )
                        }
                    }
                    IconButton(onClick = { editingName = true }) {
                        Icon(Icons.Rounded.Edit, stringResource(R.string.folder_rename), tint = tokens.textSecondary)
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(tokens.surfaceElevated)
                ) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.action_close), tint = tokens.textPrimary, modifier = Modifier.size(18.dp))
                }
            }

            if (editingApps) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = tokens.accent) },
                    placeholder = { Text(stringResource(R.string.drawer_search_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(tokens.cornerRadius),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 310.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filteredAllApps, key = { it.packageName }) { app ->
                        val included = app.packageName in folder.packages
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (included) tokens.accentSoft else tokens.surface)
                                .clickable { onToggleAppInFolder(folder.id, app.packageName) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppIconImage(app.packageName, app.label, 30.dp, 0, iconCacheVersion, iconLoader)
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.textPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = if (included) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (included) tokens.accent else tokens.textMuted
                            )
                        }
                    }
                }
                OutlinedButton(
                    onClick = { editingApps = false },
                    shape = RoundedCornerShape(tokens.cornerRadius),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.action_close))
                }
            } else {
                if (folderApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.folder_empty_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp, max = 320.dp)
                    ) {
                        items(folderApps, key = { it.packageName }) { app ->
                            LauncherAppTile(
                                packageName = app.packageName,
                                label = app.label,
                                iconSize = 48.dp,
                                labelSizeSp = 11,
                                showLabel = true,
                                badgeCount = if (badgesEnabled) badgeCounts[app.packageName] ?: 0 else 0,
                                iconCacheVersion = iconCacheVersion,
                                iconLoader = iconLoader,
                                onClick = {
                                    onDismiss()
                                    onLaunchApp(app.packageName)
                                },
                                onLongClick = { onToggleAppInFolder(folder.id, app.packageName) }
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { editingApps = true },
                    shape = RoundedCornerShape(tokens.cornerRadius),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(stringResource(R.string.folder_edit_apps))
                }
            }
        }
    }
}
