package com.sakeena.launcher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Phonelink
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.AccentPresets
import com.sakeena.core.ui.FontChoice
import com.sakeena.core.ui.HexColorPickerRow
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.core.ui.StatusBarContrast
import com.sakeena.core.ui.ThemeConfig
import com.sakeena.core.ui.ThemeLivePreviewCard
import com.sakeena.core.ui.ThemeMode
import com.sakeena.launcher.BuildConfig
import com.sakeena.launcher.R
import com.sakeena.launcher.data.GridConfig
import com.sakeena.launcher.data.LauncherConfig
import com.sakeena.launcher.data.WallpaperConfig
import com.sakeena.launcher.data.WallpaperCropMode
import com.sakeena.launcher.data.WallpaperPreset
import com.sakeena.launcher.system.InstalledAppInfo
import kotlin.math.roundToInt

enum class SettingsSection(val titleRes: Int, val icon: ImageVector) {
    THEME(R.string.settings_cat_theme, Icons.Rounded.Palette),
    CLOCKS(R.string.settings_cat_clocks, Icons.Rounded.Schedule),
    SPIRITUAL(R.string.settings_cat_spiritual, Icons.Rounded.AutoAwesome),
    GRID(R.string.settings_cat_grid, Icons.Rounded.GridView),
    WALLPAPER(R.string.settings_cat_wallpaper, Icons.Rounded.Wallpaper),
    STATUSBAR(R.string.settings_cat_statusbar, Icons.Rounded.Smartphone),
    ICON_PACKS(R.string.settings_cat_iconpacks, Icons.Rounded.Apps),
    GESTURES(R.string.settings_cat_gestures, Icons.Rounded.Gesture),
    HIDDEN_BADGES(R.string.settings_cat_hidden, Icons.Rounded.Notifications),
    VOICE(R.string.settings_cat_voice, Icons.Rounded.Mic),
    PHONE_LINK(R.string.settings_cat_phone, Icons.Rounded.Phonelink),
    BACKUP(R.string.settings_cat_backup, Icons.Rounded.Backup),
    ABOUT(R.string.settings_cat_about, Icons.Rounded.Info)
}

@Composable
fun SettingsScreen(
    config: LauncherConfig,
    installedApps: List<InstalledAppInfo>,
    notificationAccessGranted: Boolean,
    initialSection: SettingsSection = SettingsSection.THEME,
    onApplyTheme: (ThemeConfig) -> Unit,
    onExportThemeJson: () -> Unit,
    onImportThemeJson: () -> Unit,
    onUpdateGrid: ((GridConfig) -> GridConfig) -> Unit,
    onResetWin11Layout: () -> Unit,
    onUpdateWallpaper: ((WallpaperConfig) -> WallpaperConfig) -> Unit,
    onPickWallpaperImage: () -> Unit,
    onSetBadgesEnabled: (Boolean) -> Unit,
    onToggleHiddenApp: (String) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenDefaultLauncherSettings: () -> Unit,
    onSaveLocalBackup: () -> Unit,
    onRestoreLocalBackup: () -> Unit,
    onExportSafBackup: () -> Unit,
    onImportSafBackup: () -> Unit,
    clockSettingsContent: @Composable () -> Unit = {},
    spiritualSettingsContent: @Composable () -> Unit = {},
    iconPacksContent: @Composable () -> Unit = {},
    gesturesContent: @Composable () -> Unit = {},
    voiceSettingsContent: @Composable () -> Unit = {},
    phoneLinkSettingsContent: @Composable () -> Unit = {},
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.drawerBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium, color = tokens.textPrimary)
                IconButton(onClick = onDismiss, modifier = Modifier.clip(CircleShape).background(tokens.surfaceElevated)) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.action_close), tint = tokens.textPrimary)
                }
            }

            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val wide = maxWidth >= 740.dp
                if (wide) {
                    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Left Navigation Rail
                        Column(
                            modifier = Modifier
                                .width(240.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(tokens.cornerRadius))
                                .background(tokens.surface)
                                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                                .verticalScroll(rememberScrollState())
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SettingsSection.entries.forEach { sec ->
                                val selected = sec == activeSection
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                                        .background(if (selected) tokens.accentSoft else androidx.compose.ui.graphics.Color.Transparent)
                                        .clickable { activeSection = sec }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(sec.icon, null, tint = if (selected) tokens.accent else tokens.textSecondary, modifier = Modifier.size(19.dp))
                                    Text(
                                        text = stringResource(sec.titleRes),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (selected) tokens.accent else tokens.textPrimary
                                    )
                                }
                            }
                        }

                        // Right Detail Content Pane
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(tokens.cornerRadius))
                                .background(tokens.surface)
                                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SettingsDetailBody(
                                section = activeSection,
                                config = config,
                                installedApps = installedApps,
                                notificationAccessGranted = notificationAccessGranted,
                                onApplyTheme = onApplyTheme,
                                onExportThemeJson = onExportThemeJson,
                                onImportThemeJson = onImportThemeJson,
                                onUpdateGrid = onUpdateGrid,
                                onResetWin11Layout = onResetWin11Layout,
                                onUpdateWallpaper = onUpdateWallpaper,
                                onPickWallpaperImage = onPickWallpaperImage,
                                onSetBadgesEnabled = onSetBadgesEnabled,
                                onToggleHiddenApp = onToggleHiddenApp,
                                onOpenNotificationSettings = onOpenNotificationSettings,
                                onOpenDefaultLauncherSettings = onOpenDefaultLauncherSettings,
                                onSaveLocalBackup = onSaveLocalBackup,
                                onRestoreLocalBackup = onRestoreLocalBackup,
                                onExportSafBackup = onExportSafBackup,
                                onImportSafBackup = onImportSafBackup,
                                clockSettingsContent = clockSettingsContent,
                                spiritualSettingsContent = spiritualSettingsContent,
                                iconPacksContent = iconPacksContent,
                                gesturesContent = gesturesContent,
                                voiceSettingsContent = voiceSettingsContent,
                                phoneLinkSettingsContent = phoneLinkSettingsContent
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SettingsSection.entries.forEach { sec ->
                                val selected = sec == activeSection
                                SettingsChip(
                                    label = stringResource(sec.titleRes),
                                    selected = selected,
                                    onClick = { activeSection = sec }
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(tokens.cornerRadius))
                                .background(tokens.surface)
                                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                                .verticalScroll(rememberScrollState())
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            SettingsDetailBody(
                                section = activeSection,
                                config = config,
                                installedApps = installedApps,
                                notificationAccessGranted = notificationAccessGranted,
                                onApplyTheme = onApplyTheme,
                                onExportThemeJson = onExportThemeJson,
                                onImportThemeJson = onImportThemeJson,
                                onUpdateGrid = onUpdateGrid,
                                onResetWin11Layout = onResetWin11Layout,
                                onUpdateWallpaper = onUpdateWallpaper,
                                onPickWallpaperImage = onPickWallpaperImage,
                                onSetBadgesEnabled = onSetBadgesEnabled,
                                onToggleHiddenApp = onToggleHiddenApp,
                                onOpenNotificationSettings = onOpenNotificationSettings,
                                onOpenDefaultLauncherSettings = onOpenDefaultLauncherSettings,
                                onSaveLocalBackup = onSaveLocalBackup,
                                onRestoreLocalBackup = onRestoreLocalBackup,
                                onExportSafBackup = onExportSafBackup,
                                onImportSafBackup = onImportSafBackup,
                                clockSettingsContent = clockSettingsContent,
                                spiritualSettingsContent = spiritualSettingsContent,
                                iconPacksContent = iconPacksContent,
                                gesturesContent = gesturesContent,
                                voiceSettingsContent = voiceSettingsContent,
                                phoneLinkSettingsContent = phoneLinkSettingsContent
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsDetailBody(
    section: SettingsSection,
    config: LauncherConfig,
    installedApps: List<InstalledAppInfo>,
    notificationAccessGranted: Boolean,
    onApplyTheme: (ThemeConfig) -> Unit,
    onExportThemeJson: () -> Unit,
    onImportThemeJson: () -> Unit,
    onUpdateGrid: ((GridConfig) -> GridConfig) -> Unit,
    onResetWin11Layout: () -> Unit,
    onUpdateWallpaper: ((WallpaperConfig) -> WallpaperConfig) -> Unit,
    onPickWallpaperImage: () -> Unit,
    onSetBadgesEnabled: (Boolean) -> Unit,
    onToggleHiddenApp: (String) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenDefaultLauncherSettings: () -> Unit,
    onSaveLocalBackup: () -> Unit,
    onRestoreLocalBackup: () -> Unit,
    onExportSafBackup: () -> Unit,
    onImportSafBackup: () -> Unit,
    clockSettingsContent: @Composable () -> Unit,
    spiritualSettingsContent: @Composable () -> Unit,
    iconPacksContent: @Composable () -> Unit,
    gesturesContent: @Composable () -> Unit,
    voiceSettingsContent: @Composable () -> Unit,
    phoneLinkSettingsContent: @Composable () -> Unit
) {
    val tokens = LocalSakinaTokens.current

    when (section) {
        SettingsSection.CLOCKS -> clockSettingsContent()
        SettingsSection.SPIRITUAL -> spiritualSettingsContent()

        SettingsSection.THEME -> {
            // Draft state allows LIVE previewing every theme setting before applying!
            var draft by remember(config.theme) { mutableStateOf(config.theme) }
            val hasChanges = draft != config.theme

            Text(stringResource(R.string.theme_live_preview), style = MaterialTheme.typography.titleMedium, color = tokens.textPrimary)
            ThemeLivePreviewCard(
                draft = draft,
                title = stringResource(R.string.app_display_name),
                subtitle = if (hasChanges) stringResource(R.string.theme_preview_unsaved) else stringResource(R.string.theme_live_preview)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onApplyTheme(draft) },
                    enabled = hasChanges,
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.action_apply)) }
                OutlinedButton(
                    onClick = { draft = ThemeConfig() },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.action_reset)) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onExportThemeJson, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.theme_export_json))
                }
                OutlinedButton(onClick = onImportThemeJson, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.theme_import_json))
                }
            }

            HorizontalDivider(color = tokens.border)

            // 1-Tap Full Color Theme Mood Presets
            Text(stringResource(R.string.theme_quick_moods), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsChip(stringResource(R.string.theme_mood_win11), draft.mode == ThemeMode.DARK && draft.accentHex == "#60CDFF") {
                    draft = draft.copy(mode = ThemeMode.DARK, accentHex = "#60CDFF", dockBgHex = "#141A26", drawerBgHex = "#111722")
                }
                SettingsChip(stringResource(R.string.theme_mood_sakina), draft.accentHex == "#5EEAD4") {
                    draft = draft.copy(mode = ThemeMode.DARK, accentHex = "#5EEAD4", dockBgHex = "#081B18", drawerBgHex = "#071715")
                }
                SettingsChip(stringResource(R.string.theme_mood_light), draft.mode == ThemeMode.LIGHT) {
                    draft = draft.copy(mode = ThemeMode.LIGHT, accentHex = "#0078D4", dockBgHex = "#F3F6FA", drawerBgHex = "#FFFFFF")
                }
                SettingsChip(stringResource(R.string.theme_mood_gold), draft.accentHex == "#E7C27D") {
                    draft = draft.copy(mode = ThemeMode.DARK, accentHex = "#E7C27D", dockBgHex = "#171410", drawerBgHex = "#12100C")
                }
                SettingsChip(stringResource(R.string.theme_mood_rose), draft.accentHex == "#F472B6") {
                    draft = draft.copy(mode = ThemeMode.DARK, accentHex = "#F472B6", dockBgHex = "#1E111B", drawerBgHex = "#160D14")
                }
                SettingsChip(stringResource(R.string.theme_mood_violet), draft.accentHex == "#C4B5FD") {
                    draft = draft.copy(mode = ThemeMode.DARK, accentHex = "#C4B5FD", dockBgHex = "#141126", drawerBgHex = "#0E0B1D")
                }
            }

            // Theme Mode
            Text(stringResource(R.string.theme_mode_label), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsChip(stringResource(R.string.theme_mode_system), draft.mode == ThemeMode.SYSTEM) { draft = draft.copy(mode = ThemeMode.SYSTEM) }
                SettingsChip(stringResource(R.string.theme_mode_dark), draft.mode == ThemeMode.DARK) { draft = draft.copy(mode = ThemeMode.DARK) }
                SettingsChip(stringResource(R.string.theme_mode_light), draft.mode == ThemeMode.LIGHT) { draft = draft.copy(mode = ThemeMode.LIGHT) }
            }

            // Full Accent Color Picker (presets + hex)
            HexColorPickerRow(
                label = stringResource(R.string.theme_accent_label),
                currentHex = draft.accentHex,
                presets = AccentPresets.swatches,
                hexHint = stringResource(R.string.theme_hex_hint),
                invalidMessage = stringResource(R.string.theme_hex_invalid),
                onHexSelected = { draft = draft.copy(accentHex = it) }
            )

            // Dock Background + Alpha
            HexColorPickerRow(
                label = stringResource(R.string.theme_dock_bg_label, (draft.dockAlpha * 100).roundToInt()),
                currentHex = draft.dockBgHex,
                presets = AccentPresets.panelBgSwatches,
                hexHint = "#141A26",
                invalidMessage = stringResource(R.string.theme_hex_invalid),
                onHexSelected = { draft = draft.copy(dockBgHex = it) }
            )
            Slider(value = draft.dockAlpha, onValueChange = { draft = draft.copy(dockAlpha = it) }, valueRange = 0.20f..1.0f)

            // Drawer Background + Alpha
            HexColorPickerRow(
                label = stringResource(R.string.theme_drawer_bg_label, (draft.drawerAlpha * 100).roundToInt()),
                currentHex = draft.drawerBgHex,
                presets = AccentPresets.panelBgSwatches,
                hexHint = "#111722",
                invalidMessage = stringResource(R.string.theme_hex_invalid),
                onHexSelected = { draft = draft.copy(drawerBgHex = it) }
            )
            Slider(value = draft.drawerAlpha, onValueChange = { draft = draft.copy(drawerAlpha = it) }, valueRange = 0.25f..1.0f)

            // Unified Corner Radius Slider
            Text(stringResource(R.string.theme_corner_radius, draft.cornerRadiusDp.roundToInt()), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Slider(value = draft.cornerRadiusDp, onValueChange = { draft = draft.copy(cornerRadiusDp = it) }, valueRange = 0f..32f)

            // All 11 Bundled Font Families
            Text(stringResource(R.string.theme_font_label), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FontChoice.entries.forEach { font ->
                    SettingsChip(
                        label = stringResource(fontChoiceTitleRes(font)),
                        selected = draft.fontChoice == font,
                        onClick = { draft = draft.copy(fontChoice = font) }
                    )
                }
            }

            // Glass / Blur Panels Toggle
            SettingsSwitchRow(
                label = stringResource(R.string.theme_glass_blur),
                checked = draft.glassBlurEnabled,
                onCheckedChange = { draft = draft.copy(glassBlurEnabled = it) }
            )
        }

        SettingsSection.GRID -> {
            val g = config.grid
            SettingsSlider(stringResource(R.string.grid_desktop_cols, g.desktopCols), g.desktopCols.toFloat(), 4f..8f, 3) {
                onUpdateGrid { cur -> cur.copy(desktopCols = it.roundToInt()) }
            }
            SettingsSlider(stringResource(R.string.grid_desktop_rows, g.desktopRows), g.desktopRows.toFloat(), 4f..8f, 3) {
                onUpdateGrid { cur -> cur.copy(desktopRows = it.roundToInt()) }
            }
            SettingsSlider(stringResource(R.string.grid_drawer_cols, g.drawerCols), g.drawerCols.toFloat(), 4f..8f, 3) {
                onUpdateGrid { cur -> cur.copy(drawerCols = it.roundToInt()) }
            }
            SettingsSlider(stringResource(R.string.grid_drawer_rows, g.drawerRows), g.drawerRows.toFloat(), 4f..8f, 3) {
                onUpdateGrid { cur -> cur.copy(drawerRows = it.roundToInt()) }
            }
            SettingsSlider(stringResource(R.string.grid_icon_size, g.iconSizeDp), g.iconSizeDp.toFloat(), 36f..72f, 0) {
                onUpdateGrid { cur -> cur.copy(iconSizeDp = it.roundToInt()) }
            }
            SettingsSlider(stringResource(R.string.grid_label_size, g.labelSizeSp), g.labelSizeSp.toFloat(), 9f..18f, 0) {
                onUpdateGrid { cur -> cur.copy(labelSizeSp = it.roundToInt()) }
            }
            SettingsSwitchRow(stringResource(R.string.grid_show_labels), g.showLabels) {
                onUpdateGrid { cur -> cur.copy(showLabels = it) }
            }
            SettingsSlider(stringResource(R.string.grid_dock_count, g.dockMaxIcons), g.dockMaxIcons.toFloat(), 4f..10f, 5) {
                onUpdateGrid { cur -> cur.copy(dockMaxIcons = it.roundToInt()) }
            }
            SettingsSwitchRow(stringResource(R.string.grid_center_taskbar), g.centerTaskbarIcons) {
                onUpdateGrid { cur -> cur.copy(centerTaskbarIcons = it) }
            }
            SettingsSwitchRow(stringResource(R.string.grid_floating_taskbar), g.floatingTaskbar) {
                onUpdateGrid { cur -> cur.copy(floatingTaskbar = it) }
            }
            SettingsSwitchRow(stringResource(R.string.grid_dock_autohide), g.dockAutoHide) {
                onUpdateGrid { cur -> cur.copy(dockAutoHide = it) }
            }
            SettingsSwitchRow(stringResource(R.string.grid_lock_desktop), g.lockDesktop) {
                onUpdateGrid { cur -> cur.copy(lockDesktop = it) }
            }
            HorizontalDivider(color = tokens.border)
            Text(stringResource(R.string.side_board_edge_label), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsChip(stringResource(R.string.side_board_edge_right), g.sideBoardEdge == com.sakeena.launcher.data.SideBoardEdge.RIGHT) {
                    onUpdateGrid { cur -> cur.copy(sideBoardEdge = com.sakeena.launcher.data.SideBoardEdge.RIGHT) }
                }
                SettingsChip(stringResource(R.string.side_board_edge_left), g.sideBoardEdge == com.sakeena.launcher.data.SideBoardEdge.LEFT) {
                    onUpdateGrid { cur -> cur.copy(sideBoardEdge = com.sakeena.launcher.data.SideBoardEdge.LEFT) }
                }
                SettingsChip(stringResource(R.string.side_board_edge_hidden), g.sideBoardEdge == com.sakeena.launcher.data.SideBoardEdge.HIDDEN) {
                    onUpdateGrid { cur -> cur.copy(sideBoardEdge = com.sakeena.launcher.data.SideBoardEdge.HIDDEN) }
                }
            }
            if (g.sideBoardEdge != com.sakeena.launcher.data.SideBoardEdge.HIDDEN) {
                SettingsSlider(
                    label = stringResource(R.string.side_board_alpha_label, (g.sideBoardHandleAlpha * 100).roundToInt()),
                    value = g.sideBoardHandleAlpha,
                    range = 0.25f..1.0f,
                    steps = 0
                ) {
                    onUpdateGrid { cur -> cur.copy(sideBoardHandleAlpha = it) }
                }
            }
            HorizontalDivider(color = tokens.border)
            OutlinedButton(onClick = onResetWin11Layout, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.grid_reset_win11_layout))
            }
        }

        SettingsSection.WALLPAPER -> {
            val wp = config.wallpaper
            Text(stringResource(R.string.wallpaper_presets_label), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val presetNames = listOf(
                    WallpaperPreset.WIN11_BLOOM_DARK to R.string.wallpaper_preset_win11_dark,
                    WallpaperPreset.SAKINA_EMERALD_BLOOM to R.string.wallpaper_preset_sakina_emerald,
                    WallpaperPreset.WIN11_BLOOM_LIGHT to R.string.wallpaper_preset_win11_light,
                    WallpaperPreset.MIDNIGHT_AURORA to R.string.wallpaper_preset_midnight,
                    WallpaperPreset.WARM_SAND_HORIZON to R.string.wallpaper_preset_warm_sand,
                    WallpaperPreset.OCEAN_DEEP_GLASS to R.string.wallpaper_preset_ocean,
                    WallpaperPreset.ROSE_QUARTZ_BLOOM to R.string.wallpaper_preset_rose,
                    WallpaperPreset.ROYAL_GOLD_NOIR to R.string.wallpaper_preset_gold_noir,
                    WallpaperPreset.FOREST_MIST_CALM to R.string.wallpaper_preset_forest,
                    WallpaperPreset.CUSTOM_GRADIENT to R.string.wallpaper_preset_custom
                )
                presetNames.forEach { (preset, labelRes) ->
                    val pal = com.sakeena.launcher.ui.desktop.paletteForPreset(preset, wp.customStartHex, wp.customEndHex)
                    val selected = !wp.useSystemWallpaper && wp.customImagePath.isBlank() && wp.preset == preset
                    Column(
                        modifier = Modifier
                            .width(122.dp)
                            .clip(RoundedCornerShape(tokens.cornerRadius))
                            .background(tokens.surfaceElevated)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) tokens.accent else tokens.border,
                                shape = RoundedCornerShape(tokens.cornerRadius)
                            )
                            .clickable {
                                onUpdateWallpaper { cur ->
                                    cur.copy(preset = preset, customImagePath = "", useSystemWallpaper = false)
                                }
                            }
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(62.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    androidx.compose.ui.graphics.Brush.linearGradient(
                                        listOf(pal.bgStart, pal.petalA, pal.petalB)
                                    )
                                )
                        )
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) tokens.accent else tokens.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            if (wp.preset == WallpaperPreset.CUSTOM_GRADIENT && wp.customImagePath.isBlank() && !wp.useSystemWallpaper) {
                HexColorPickerRow(
                    label = stringResource(R.string.wallpaper_custom_color1),
                    currentHex = wp.customStartHex,
                    presets = AccentPresets.panelBgSwatches + AccentPresets.swatches,
                    hexHint = "#061634",
                    invalidMessage = stringResource(R.string.theme_hex_invalid),
                    onHexSelected = { hex -> onUpdateWallpaper { cur -> cur.copy(customStartHex = hex) } }
                )
                HexColorPickerRow(
                    label = stringResource(R.string.wallpaper_custom_color2),
                    currentHex = wp.customEndHex,
                    presets = AccentPresets.swatches + AccentPresets.panelBgSwatches,
                    hexHint = "#0F766E",
                    invalidMessage = stringResource(R.string.theme_hex_invalid),
                    onHexSelected = { hex -> onUpdateWallpaper { cur -> cur.copy(customEndHex = hex) } }
                )
            }

            Button(onClick = onPickWallpaperImage, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.wallpaper_pick_image))
            }
            SettingsSwitchRow(stringResource(R.string.wallpaper_use_system), wp.useSystemWallpaper) {
                onUpdateWallpaper { cur -> cur.copy(useSystemWallpaper = it) }
            }
            SettingsSwitchRow(stringResource(R.string.wallpaper_ambient_motion), wp.ambientMotion) {
                onUpdateWallpaper { cur -> cur.copy(ambientMotion = it) }
            }
            Text(stringResource(R.string.wallpaper_crop_mode), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsChip(stringResource(R.string.wallpaper_crop_fill), wp.cropMode == WallpaperCropMode.FILL) {
                    onUpdateWallpaper { cur -> cur.copy(cropMode = WallpaperCropMode.FILL) }
                }
                SettingsChip(stringResource(R.string.wallpaper_crop_fit), wp.cropMode == WallpaperCropMode.FIT) {
                    onUpdateWallpaper { cur -> cur.copy(cropMode = WallpaperCropMode.FIT) }
                }
            }
            SettingsSwitchRow(stringResource(R.string.wallpaper_scroll_mode), wp.scrollWithPages) {
                onUpdateWallpaper { cur -> cur.copy(scrollWithPages = it) }
            }
            SettingsSlider(stringResource(R.string.wallpaper_blur_slider, wp.blurDp.roundToInt()), wp.blurDp, 0f..25f, 0) {
                onUpdateWallpaper { cur -> cur.copy(blurDp = it) }
            }
            SettingsSlider(stringResource(R.string.wallpaper_dim_slider, (wp.dimAlpha * 100).roundToInt()), wp.dimAlpha, 0f..0.75f, 0) {
                onUpdateWallpaper { cur -> cur.copy(dimAlpha = it) }
            }
        }

        SettingsSection.STATUSBAR -> {
            val t = config.theme
            Text(stringResource(R.string.statusbar_limit_note), style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
            Text(stringResource(R.string.statusbar_contrast_label), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsChip(stringResource(R.string.statusbar_contrast_auto), t.statusBarContrast == StatusBarContrast.AUTO) {
                    onApplyTheme(t.copy(statusBarContrast = StatusBarContrast.AUTO))
                }
                SettingsChip(stringResource(R.string.statusbar_contrast_light), t.statusBarContrast == StatusBarContrast.LIGHT_ICONS) {
                    onApplyTheme(t.copy(statusBarContrast = StatusBarContrast.LIGHT_ICONS))
                }
                SettingsChip(stringResource(R.string.statusbar_contrast_dark), t.statusBarContrast == StatusBarContrast.DARK_ICONS) {
                    onApplyTheme(t.copy(statusBarContrast = StatusBarContrast.DARK_ICONS))
                }
            }
            HexColorPickerRow(
                label = stringResource(R.string.statusbar_tint_label),
                currentHex = t.statusBarTintHex,
                presets = listOf("#00000000", "#44000000", "#880B111E", "#44FFFFFF", "#660F766E"),
                hexHint = "#44000000",
                invalidMessage = stringResource(R.string.theme_hex_invalid),
                onHexSelected = { onApplyTheme(t.copy(statusBarTintHex = it)) }
            )
            SettingsSwitchRow(stringResource(R.string.statusbar_hide_desktop), t.hideStatusBarOnDesktop) {
                onApplyTheme(t.copy(hideStatusBarOnDesktop = it))
            }
        }

        SettingsSection.ICON_PACKS -> iconPacksContent()
        SettingsSection.GESTURES -> gesturesContent()

        SettingsSection.HIDDEN_BADGES -> {
            SettingsSwitchRow(stringResource(R.string.badges_enable), config.badgesEnabled, onSetBadgesEnabled)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(tokens.cornerRadius))
                    .background(tokens.surfaceElevated)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.badges_permission_title), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
                    Text(
                        text = stringResource(if (notificationAccessGranted) R.string.status_enabled else R.string.status_disabled),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (notificationAccessGranted) tokens.success else tokens.warning
                    )
                }
                OutlinedButton(onClick = onOpenNotificationSettings) {
                    Text(stringResource(R.string.badges_open_settings))
                }
            }

            HorizontalDivider(color = tokens.border)

            Text(stringResource(R.string.drawer_hidden_apps, config.hiddenPackages.size), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            if (config.hiddenPackages.isEmpty()) {
                Text(stringResource(R.string.drawer_no_results), style = MaterialTheme.typography.bodySmall, color = tokens.textMuted)
            } else {
                config.hiddenPackages.forEach { pkg ->
                    val label = installedApps.firstOrNull { it.packageName == pkg }?.label ?: pkg
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                            .background(tokens.surfaceElevated)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
                        OutlinedButton(onClick = { onToggleHiddenApp(pkg) }) {
                            Text(stringResource(R.string.drawer_unhide))
                        }
                    }
                }
            }
        }

        SettingsSection.VOICE -> voiceSettingsContent()
        SettingsSection.PHONE_LINK -> phoneLinkSettingsContent()

        SettingsSection.BACKUP -> {
            Button(onClick = onSaveLocalBackup, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.backup_local_save))
            }
            OutlinedButton(onClick = onRestoreLocalBackup, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.backup_local_restore))
            }
            HorizontalDivider(color = tokens.border)
            Button(onClick = onExportSafBackup, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.backup_saf_export))
            }
            OutlinedButton(onClick = onImportSafBackup, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.backup_saf_import))
            }
        }

        SettingsSection.ABOUT -> {
            Text(stringResource(R.string.app_display_name), style = MaterialTheme.typography.headlineMedium, color = tokens.textPrimary)
            Text(
                text = stringResource(R.string.about_version_line, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                style = MaterialTheme.typography.titleMedium,
                color = tokens.accent
            )
            Text(
                text = stringResource(R.string.about_package_line, BuildConfig.APPLICATION_ID),
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textMuted
            )
            Text(stringResource(R.string.about_desc), style = MaterialTheme.typography.bodyMedium, color = tokens.textSecondary)

            Button(onClick = onOpenDefaultLauncherSettings) {
                Text(stringResource(R.string.home_set_default_cta))
            }

            HorizontalDivider(color = tokens.border)

            Text(stringResource(R.string.about_limits_title), style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
            Text(stringResource(R.string.about_limits_body), style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
        }
    }
}

@Composable
fun SettingsChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) tokens.accentSoft else tokens.surfaceElevated)
            .border(1.dp, if (selected) tokens.accent else tokens.border, RoundedCornerShape(999.dp))
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) tokens.accent else tokens.textSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = LocalSakinaTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
            .background(tokens.surfaceElevated)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun SettingsSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    val tokens = LocalSakinaTokens.current
    Column {
        Text(label, style = MaterialTheme.typography.titleSmall, color = tokens.textPrimary)
        Slider(value = value, onValueChange = onValueChange, valueRange = range, steps = steps)
    }
}
