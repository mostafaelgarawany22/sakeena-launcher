package com.sakeena.launcher.ui.drawer

import android.graphics.Bitmap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.AppFolder
import com.sakeena.launcher.data.LauncherConfig
import com.sakeena.launcher.system.InstalledAppInfo
import com.sakeena.launcher.ui.components.LauncherAppTile

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerScreen(
    config: LauncherConfig,
    installedApps: List<InstalledAppInfo>,
    badgeCounts: Map<String, Int>,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap?,
    onLaunchApp: (String) -> Unit,
    onAddToDesktop: (InstalledAppInfo) -> Unit,
    onToggleDockPin: (String) -> Unit,
    onToggleHideApp: (String) -> Unit,
    onCreateFolder: (String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onToggleAppInFolder: (folderId: String, packageName: String) -> Unit,
    onOpenIconOverride: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    var query by remember { mutableStateOf("") }
    var showHiddenOnly by remember { mutableStateOf(false) }
    var openedFolder by remember { mutableStateOf<AppFolder?>(null) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var folderDraftName by remember { mutableStateOf("") }
    var menuForApp by remember { mutableStateOf<InstalledAppInfo?>(null) }
    var folderPickerForPkg by remember { mutableStateOf<String?>(null) }

    val visibleApps = remember(installedApps, config.hiddenPackages, query, showHiddenOnly) {
        installedApps.filter { app ->
            val hidden = app.packageName in config.hiddenPackages
            val matchHidden = if (showHiddenOnly) hidden else !hidden
            val matchQuery = query.isBlank() ||
                app.label.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            matchHidden && matchQuery
        }.sortedBy { it.label.lowercase() }
    }

    val perPage = (config.grid.drawerCols * config.grid.drawerRows).coerceAtLeast(16)
    val pages = remember(visibleApps, perPage) {
        if (visibleApps.isEmpty()) listOf(emptyList()) else visibleApps.chunked(perPage)
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.drawerBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.drawer_title), style = MaterialTheme.typography.headlineMedium, color = tokens.textPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (showHiddenOnly) tokens.accentSoft else tokens.surfaceElevated)
                            .border(1.dp, tokens.border, RoundedCornerShape(999.dp))
                            .clickable { showHiddenOnly = !showHiddenOnly }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            if (showHiddenOnly) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            null,
                            tint = if (showHiddenOnly) tokens.accent else tokens.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.drawer_hidden_apps, config.hiddenPackages.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showHiddenOnly) tokens.accent else tokens.textSecondary
                        )
                    }
                    IconButton(
                        onClick = { showNewFolderDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(tokens.surfaceElevated)
                    ) {
                        Icon(Icons.Rounded.CreateNewFolder, stringResource(R.string.drawer_new_folder), tint = tokens.accent)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(tokens.surfaceElevated)
                    ) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.action_close), tint = tokens.textPrimary)
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.drawer_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = tokens.accent) },
                singleLine = true,
                shape = RoundedCornerShape(tokens.cornerRadius),
                modifier = Modifier.fillMaxWidth()
            )

            // Folders Strip
            if (config.folders.isNotEmpty() && !showHiddenOnly) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    config.folders.forEach { folder ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(tokens.cornerRadius))
                                .background(tokens.surfaceElevated)
                                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                                .clickable { openedFolder = folder }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Folder, null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                            Text(
                                text = "${folder.name} (${folder.packages.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Alphabetical Paged Grid
            if (visibleApps.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.drawer_no_results), color = tokens.textMuted)
                }
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIdx ->
                    val pageApps = pages[pageIdx]
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(config.grid.drawerCols),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(pageApps, key = { it.packageName }) { app ->
                            Box {
                                LauncherAppTile(
                                    packageName = app.packageName,
                                    label = app.label,
                                    iconSize = config.grid.iconSizeDp.dp,
                                    labelSizeSp = config.grid.labelSizeSp,
                                    showLabel = config.grid.showLabels,
                                    badgeCount = if (config.badgesEnabled) badgeCounts[app.packageName] ?: 0 else 0,
                                    iconCacheVersion = iconCacheVersion,
                                    iconLoader = iconLoader,
                                    onClick = {
                                        onLaunchApp(app.packageName)
                                        onDismiss()
                                    },
                                    onLongClick = { menuForApp = app },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                DropdownMenu(
                                    expanded = menuForApp?.packageName == app.packageName,
                                    onDismissRequest = { menuForApp = null }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.drawer_add_to_desktop)) },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.AddToHomeScreen, null) },
                                        onClick = {
                                            onAddToDesktop(app)
                                            menuForApp = null
                                            onDismiss()
                                        }
                                    )
                                    val pinned = config.dockPackages.contains(app.packageName)
                                    DropdownMenuItem(
                                        text = { Text(stringResource(if (pinned) R.string.home_menu_unpin_dock else R.string.home_menu_pin_dock)) },
                                        leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
                                        onClick = {
                                            onToggleDockPin(app.packageName)
                                            menuForApp = null
                                        }
                                    )
                                    if (config.folders.isNotEmpty()) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.drawer_add_to_folder)) },
                                            leadingIcon = { Icon(Icons.Rounded.Folder, null) },
                                            onClick = {
                                                folderPickerForPkg = app.packageName
                                                menuForApp = null
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_menu_icon_override)) },
                                        leadingIcon = { Icon(Icons.Rounded.Image, null) },
                                        onClick = {
                                            onOpenIconOverride(app.packageName)
                                            menuForApp = null
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(
                                                    if (app.packageName in config.hiddenPackages) R.string.drawer_unhide else R.string.home_menu_hide_app
                                                )
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Rounded.VisibilityOff, null) },
                                        onClick = {
                                            onToggleHideApp(app.packageName)
                                            menuForApp = null
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_menu_app_info)) },
                                        leadingIcon = { Icon(Icons.Rounded.Info, null) },
                                        onClick = {
                                            onOpenAppInfo(app.packageName)
                                            menuForApp = null
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Page Indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(7.dp)
                                .width(if (active) 22.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (active) tokens.accent else tokens.textMuted.copy(alpha = 0.4f))
                        )
                    }
                }
            }
        }

        // Create Folder Dialog
        if (showNewFolderDialog) {
            AlertDialog(
                onDismissRequest = { showNewFolderDialog = false },
                title = { Text(stringResource(R.string.drawer_new_folder)) },
                text = {
                    OutlinedTextField(
                        value = folderDraftName,
                        onValueChange = { folderDraftName = it },
                        placeholder = { Text(stringResource(R.string.drawer_folder_name_hint)) },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (folderDraftName.isNotBlank()) {
                            onCreateFolder(folderDraftName)
                            folderDraftName = ""
                            showNewFolderDialog = false
                        }
                    }) { Text(stringResource(R.string.action_save)) }
                },
                dismissButton = {
                    TextButton(onClick = { showNewFolderDialog = false }) { Text(stringResource(R.string.action_cancel)) }
                }
            )
        }

        // Assign App to Folder Dialog
        folderPickerForPkg?.let { pkg ->
            AlertDialog(
                onDismissRequest = { folderPickerForPkg = null },
                title = { Text(stringResource(R.string.drawer_add_to_folder)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        config.folders.forEach { f ->
                            val inside = f.packages.contains(pkg)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onToggleAppInFolder(f.id, pkg)
                                        folderPickerForPkg = null
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(f.name)
                                Text(if (inside) "✓" else "+", color = tokens.accent)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { folderPickerForPkg = null }) { Text(stringResource(R.string.action_close)) }
                }
            )
        }

        // Folder Contents Dialog
        openedFolder?.let { folder ->
            val liveFolder = config.folders.firstOrNull { it.id == folder.id } ?: folder
            val folderApps = liveFolder.packages.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
            AlertDialog(
                onDismissRequest = { openedFolder = null },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(liveFolder.name)
                        IconButton(onClick = {
                            onDeleteFolder(liveFolder.id)
                            openedFolder = null
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, stringResource(R.string.action_delete), tint = tokens.danger)
                        }
                    }
                },
                text = {
                    if (folderApps.isEmpty()) {
                        Text(stringResource(R.string.drawer_no_results))
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.height(260.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(folderApps, key = { it.packageName }) { app ->
                                LauncherAppTile(
                                    packageName = app.packageName,
                                    label = app.label,
                                    iconSize = 46.dp,
                                    labelSizeSp = 11,
                                    showLabel = true,
                                    badgeCount = if (config.badgesEnabled) badgeCounts[app.packageName] ?: 0 else 0,
                                    iconCacheVersion = iconCacheVersion,
                                    iconLoader = iconLoader,
                                    onClick = {
                                        onLaunchApp(app.packageName)
                                        openedFolder = null
                                        onDismiss()
                                    },
                                    onLongClick = { onToggleAppInFolder(liveFolder.id, app.packageName) }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { openedFolder = null }) { Text(stringResource(R.string.action_close)) }
                }
            )
        }
    }
}
