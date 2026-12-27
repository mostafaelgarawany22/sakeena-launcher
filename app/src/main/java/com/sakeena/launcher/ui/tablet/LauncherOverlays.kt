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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sakeena.launcher.data.AccentOverride
import com.sakeena.launcher.data.AppLanguage
import com.sakeena.launcher.data.LauncherPreferences
import com.sakeena.launcher.data.LocalFileItem
import com.sakeena.launcher.data.QuickNote
import com.sakeena.launcher.data.TaskItem
import com.sakeena.launcher.data.ThemePreset
import com.sakeena.launcher.data.WallpaperPreset
import com.sakeena.launcher.i18n.LocalStrings
import com.sakeena.launcher.islamic.PrayerTimesCalculator
import com.sakeena.launcher.system.InstalledApp
import com.sakeena.launcher.system.SystemIntegration
import com.sakeena.launcher.ui.components.AppIconTile
import com.sakeena.launcher.ui.components.PillChip
import com.sakeena.launcher.ui.components.SectionHeader
import com.sakeena.launcher.ui.theme.LocalSakeenaPalette
import com.sakeena.launcher.ui.theme.accentColorFor
import com.sakeena.launcher.ui.theme.paletteFor
import com.sakeena.launcher.ui.wallpaper.ProceduralWallpaperCanvas
import java.io.File

@Composable
private fun OverlayShell(
    title: String,
    icon: ImageVector,
    onDismiss: () -> Unit,
    headerExtra: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.48f))
            .clickable { onDismiss() }
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.89f)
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
fun FullFileExplorerOverlay(
    localPath: String,
    localFiles: List<LocalFileItem>,
    hasLocalFilesAccess: Boolean,
    onNavigateLocal: (String) -> Unit,
    onOpenLocalFile: (LocalFileItem) -> Unit,
    onGrantFilesAccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    var filterQuery by remember { mutableStateOf("") }

    val filtered = remember(localFiles, filterQuery) {
        if (filterQuery.isBlank()) localFiles
        else localFiles.filter { it.name.contains(filterQuery, ignoreCase = true) }
    }

    OverlayShell(
        title = strings.tabletFilesTitle,
        icon = Icons.Rounded.Folder,
        onDismiss = onDismiss
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val parent = File(localPath).parentFile?.absolutePath
                if (parent != null) {
                    PillChip(label = strings.backFolder, icon = Icons.AutoMirrored.Rounded.ArrowBack, onClick = { onNavigateLocal(parent) })
                }
                listOf(
                    "@downloads" to strings.downloads,
                    "@documents" to strings.documents,
                    "@pictures" to strings.pictures,
                    "@movies" to strings.movies,
                    "@root" to strings.allFiles
                ).forEach { (shortcut, label) ->
                    PillChip(label = label, onClick = { onNavigateLocal(shortcut) })
                }
            }

            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                placeholder = { Text(strings.searchEverything, style = MaterialTheme.typography.bodySmall) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = palette.accent) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = localPath,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (!hasLocalFilesAccess) {
                Button(onClick = onGrantFilesAccess) { Text(strings.grantFilesAccess) }
            } else if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(strings.folderEmpty, color = palette.textMuted)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filtered, key = { it.path }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.cardBgElevated)
                                .clickable {
                                    if (item.isDirectory) onNavigateLocal(item.path) else onOpenLocalFile(item)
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
    onSelectAccent: (AccentOverride) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onPickGalleryWallpaper: () -> Unit,
    onChangeWallpaperDim: (Float) -> Unit,
    onChangeCardOpacity: (Float) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectCity: (String) -> Unit,
    onSelectDhikrInterval: (Int) -> Unit,
    onOpenDefaultLauncher: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current
    val isArabic = prefs.language == AppLanguage.AR

    OverlayShell(
        title = strings.settingsTitle,
        icon = Icons.Rounded.Settings,
        onDismiss = onDismiss,
        headerExtra = {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.accentSoft)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(strings.versionTag, style = MaterialTheme.typography.labelSmall, color = palette.accent, fontWeight = FontWeight.SemiBold)
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // === 1. 10 CALM COLOR THEMES ===
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = strings.themeSection, icon = Icons.Rounded.Palette)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemePreset.entries.forEach { preset ->
                        val p = paletteFor(preset)
                        val selected = prefs.theme == preset
                        Column(
                            modifier = Modifier
                                .width(134.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(p.bgBottom)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) palette.accent else p.cardBorder,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { onSelectTheme(preset) }
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(p.accent))
                                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(p.gold))
                                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(p.cardBgElevated))
                                }
                                if (selected) {
                                    Icon(Icons.Rounded.Check, null, tint = p.accent, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                text = strings.themeName(preset),
                                style = MaterialTheme.typography.labelMedium,
                                color = p.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // === 2. CUSTOM ACCENT COLOR SWATCHES ===
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = strings.accentSection, icon = Icons.Rounded.ColorLens, iconTint = palette.accent)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AccentOverride.entries.forEach { acc ->
                        val selected = prefs.accentOverride == acc
                        val swatchColor = accentColorFor(acc, palette.isDark) ?: paletteFor(prefs.theme).accent
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(if (selected) swatchColor.copy(alpha = 0.22f) else palette.cardBgElevated)
                                .border(
                                    width = if (selected) 1.8.dp else 1.dp,
                                    color = if (selected) swatchColor else palette.cardBorder,
                                    shape = RoundedCornerShape(999.dp)
                                )
                                .clickable { onSelectAccent(acc) }
                                .padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                            )
                            Text(
                                text = strings.accentName(acc),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) palette.textPrimary else palette.textSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // === 3. WALLPAPER GALLERY + CUSTOM PHOTO + GLASS SLIDERS ===
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = strings.wallpaperSection,
                    icon = Icons.Rounded.Wallpaper,
                    iconTint = palette.gold,
                    trailing = {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillChip(
                                label = strings.pickFromGallery,
                                icon = Icons.Rounded.AddPhotoAlternate,
                                selected = prefs.wallpaperPreset == WallpaperPreset.CUSTOM_PHOTO,
                                tint = palette.gold,
                                onClick = onPickGalleryWallpaper
                            )
                            PillChip(
                                label = strings.wallpaperName(WallpaperPreset.SYSTEM_WALLPAPER),
                                icon = Icons.Rounded.Image,
                                selected = prefs.wallpaperPreset == WallpaperPreset.SYSTEM_WALLPAPER,
                                onClick = { onSelectWallpaper(WallpaperPreset.SYSTEM_WALLPAPER) }
                            )
                        }
                    }
                )

                val builtInWallpapers = listOf(
                    WallpaperPreset.AURORA_DAWN,
                    WallpaperPreset.CALM_DUNES,
                    WallpaperPreset.MISTY_PEAKS,
                    WallpaperPreset.ISLAMIC_GEOMETRIC,
                    WallpaperPreset.STARRY_NIGHT,
                    WallpaperPreset.OCEAN_SILK,
                    WallpaperPreset.BOTANICAL_LIGHT,
                    WallpaperPreset.THEME_GRADIENT
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    builtInWallpapers.forEach { wp ->
                        val selected = prefs.wallpaperPreset == wp
                        Column(
                            modifier = Modifier
                                .width(142.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) palette.accent else palette.cardBorder,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable { onSelectWallpaper(wp) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(78.dp)
                            ) {
                                ProceduralWallpaperCanvas(wp, palette, Modifier.fillMaxSize())
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(palette.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Check, null, tint = Color(0xFF04201C), modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(palette.cardBgElevated)
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = strings.wallpaperName(wp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textPrimary,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Dimming & Card Opacity Sliders
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.cardBgElevated)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.wallpaperDimLabel, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                            Text("${(prefs.wallpaperDim * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = palette.accent)
                        }
                        Slider(
                            value = prefs.wallpaperDim,
                            onValueChange = onChangeWallpaperDim,
                            valueRange = 0f..0.75f,
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.cardBgElevated)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(strings.cardOpacityLabel, style = MaterialTheme.typography.labelMedium, color = palette.textPrimary)
                            Text("${(prefs.cardOpacity * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = palette.gold)
                        }
                        Slider(
                            value = prefs.cardOpacity,
                            onValueChange = onChangeCardOpacity,
                            valueRange = 0.42f..0.96f,
                            colors = SliderDefaults.colors(thumbColor = palette.gold, activeTrackColor = palette.gold)
                        )
                    }
                }
            }

            // === 4. LANGUAGE & PRAYER CITY ===
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = strings.languageSection, icon = Icons.Rounded.Language)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillChip(label = "العربية (RTL)", selected = prefs.language == AppLanguage.AR, onClick = { onSelectLanguage(AppLanguage.AR) })
                        PillChip(label = "English (LTR)", selected = prefs.language == AppLanguage.EN, onClick = { onSelectLanguage(AppLanguage.EN) })
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.dhikrInterval, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(1, 2, 5, 10, 15).forEach { mins ->
                            PillChip(
                                label = "$mins ${strings.everyMinutes}",
                                selected = prefs.wellness.dhikrIntervalMinutes == mins,
                                onClick = { onSelectDhikrInterval(mins) }
                            )
                        }
                    }
                }
            }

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

            // === 5. SET DEFAULT LAUNCHER ===
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = strings.launcherSetupSection, icon = Icons.Rounded.Home)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = onOpenDefaultLauncher,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = if (palette.isDark) Color(0xFF04201C) else Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(strings.setAsDefaultLauncher, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onPickGalleryWallpaper,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.pickFromGallery)
                    }
                }
            }
        }
    }
}
