package com.sakeena.launcher.ui.dock

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Phonelink
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.LauncherConfig
import com.sakeena.launcher.system.InstalledAppInfo
import com.sakeena.launcher.system.LiveWeatherState
import com.sakeena.launcher.system.RecentTaskEntry
import com.sakeena.launcher.system.SystemTelemetry
import com.sakeena.launcher.ui.components.AppIconImage
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Authentic Windows 11 Fluent Taskbar (supports Full-Width & Floating Rounded modes):
 * - Left: Windows 11 Widgets & Live Weather pill
 * - Center (or Start-aligned): 4-pane Windows Start Button, Dedicated App Drawer Icon,
 *   Search Pill, Task View, Pinned + Running apps (with Windows 11 glowing underline indicators), Voice Mic
 * - Right (System Tray): Honor Phone Link button, Quick Settings cluster (Wi-Fi/Volume/Battery),
 *   and stacked Windows 11 Clock + Date in English digits.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopTaskbar(
    config: LauncherConfig,
    installedApps: List<InstalledAppInfo>,
    runningApps: List<RecentTaskEntry>,
    badgeCounts: Map<String, Int>,
    nowTime: LocalTime,
    telemetry: SystemTelemetry,
    weather: LiveWeatherState,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap?,
    onOpenStartMenu: () -> Unit,
    onOpenWidgetsBoard: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenRecents: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenPhoneHub: () -> Unit,
    onOpenQuickSettings: () -> Unit,
    onOpenFocusScreen: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onToggleDockPin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    var revealedWhenAutoHide by remember { mutableStateOf(false) }
    val showBar = !config.grid.dockAutoHide || revealedWhenAutoHide
    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm", Locale.US) }
    val dateFmt = remember { DateTimeFormatter.ofPattern("d/M/yyyy", Locale.US) }
    val isFloating = config.grid.floatingTaskbar

    val pinnedApps = remember(config.dockPackages, installedApps, config.grid.dockMaxIcons) {
        config.dockPackages
            .take(config.grid.dockMaxIcons)
            .mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
    }
    val pinnedSet = remember(pinnedApps) { pinnedApps.map { it.packageName }.toSet() }
    val extraRunning = remember(runningApps, pinnedSet) {
        runningApps.filter { it.packageName !in pinnedSet }.take(3)
    }
    val runningSet = remember(runningApps) { runningApps.map { it.packageName }.toSet() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (config.grid.dockAutoHide) {
                    Modifier.pointerInput(config.grid.dockAutoHide) {
                        var accum = 0f
                        detectVerticalDragGestures(
                            onDragStart = { accum = 0f },
                            onVerticalDrag = { _, dragAmount -> accum += dragAmount },
                            onDragEnd = {
                                if (accum < -55f) {
                                    revealedWhenAutoHide = true
                                } else if (accum > 55f) {
                                    revealedWhenAutoHide = false
                                }
                            }
                        )
                    }
                } else Modifier
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (config.grid.dockAutoHide && !revealedWhenAutoHide) {
            Box(
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .width(96.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(tokens.accent.copy(alpha = 0.72f))
                    .clickable { revealedWhenAutoHide = true }
            )
        }

        AnimatedVisibility(
            visible = showBar,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            val barShape = RoundedCornerShape(tokens.cornerRadius)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isFloating) {
                            Modifier
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .clip(barShape)
                                .background(tokens.dockBackground)
                                .border(1.dp, tokens.border, barShape)
                        } else {
                            Modifier.background(tokens.dockBackground)
                        }
                    )
            ) {
                // Luminous Windows 11 top hairline divider (full-width mode)
                if (!isFloating) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(tokens.border)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // LEFT: Windows 11 Widgets & Live Weather Pill
                    TaskbarTileButton(onClick = onOpenWidgetsBoard) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            if (weather.tempC != null) {
                                Icon(
                                    imageVector = weather.icon(),
                                    contentDescription = stringResource(R.string.widgets_board_title),
                                    tint = tokens.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = weather.tempLabel(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tokens.textPrimary,
                                    maxLines = 1
                                )
                            } else {
                                Icon(Icons.Rounded.Widgets, stringResource(R.string.widgets_board_title), tint = tokens.accent, modifier = Modifier.size(20.dp))
                                Text(
                                    text = stringResource(R.string.taskbar_widgets_short),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // CENTER: Windows 11 Start + App Drawer Icon + Search + Task View + Pinned/Running Apps + Voice
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (config.grid.centerTaskbarIcons) {
                            Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally)
                        } else {
                            Arrangement.spacedBy(5.dp, Alignment.Start)
                        }
                    ) {
                        // Windows 11 Fluent 4-pane Start button
                        TaskbarTileButton(onClick = onOpenStartMenu) {
                            Windows11StartLogo(accent = tokens.accent, modifier = Modifier.size(24.dp))
                        }

                        // Dedicated App Drawer Icon (replaces swipe-up gesture)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tokens.accentSoft)
                                .border(1.dp, tokens.accent.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
                                .clickable { onOpenDrawer() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = stringResource(R.string.drawer_title),
                                tint = tokens.accent,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        // Compact Search Pill
                        Row(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(tokens.surfaceElevated.copy(alpha = 0.85f))
                                .border(1.dp, tokens.border, RoundedCornerShape(999.dp))
                                .clickable { onOpenSearch() }
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Search, stringResource(R.string.taskbar_search_short), tint = tokens.accent, modifier = Modifier.size(16.dp))
                            Text(
                                text = stringResource(R.string.taskbar_search_short),
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.textSecondary,
                                maxLines = 1
                            )
                        }

                        // Task View (Recents Windows)
                        TaskbarTileButton(onClick = onOpenRecents) {
                            Icon(Icons.Rounded.ViewCarousel, stringResource(R.string.recents_title), tint = tokens.textPrimary, modifier = Modifier.size(21.dp))
                        }

                        // Pinned Apps
                        pinnedApps.forEach { app ->
                            var showMenu by remember { mutableStateOf(false) }
                            val isActive = app.packageName in runningSet
                            Box {
                                Column(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isActive) tokens.surfaceElevated.copy(alpha = 0.6f) else Color.Transparent)
                                        .combinedClickable(
                                            onClick = { onLaunchApp(app.packageName) },
                                            onLongClick = { showMenu = true }
                                        )
                                        .padding(top = 4.dp, bottom = 3.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    AppIconImage(
                                        packageName = app.packageName,
                                        label = app.label,
                                        iconSize = 31.dp,
                                        badgeCount = if (config.badgesEnabled) badgeCounts[app.packageName] ?: 0 else 0,
                                        iconCacheVersion = iconCacheVersion,
                                        iconLoader = iconLoader
                                    )
                                    // Iconic Windows 11 active-app underline indicator
                                    Box(
                                        modifier = Modifier
                                            .width(if (isActive) 14.dp else 5.dp)
                                            .height(3.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isActive) tokens.accent
                                                else tokens.textMuted.copy(alpha = 0.35f)
                                            )
                                    )
                                }
                                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_menu_unpin_dock)) },
                                        onClick = {
                                            onToggleDockPin(app.packageName)
                                            showMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        if (extraRunning.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .width(1.dp)
                                    .height(24.dp)
                                    .background(tokens.border)
                            )
                            extraRunning.forEach { task ->
                                Column(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(tokens.surfaceElevated.copy(alpha = 0.55f))
                                        .clickable { onLaunchApp(task.packageName) }
                                        .padding(top = 4.dp, bottom = 3.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    AppIconImage(
                                        packageName = task.packageName,
                                        label = task.label,
                                        iconSize = 30.dp,
                                        badgeCount = if (config.badgesEnabled) badgeCounts[task.packageName] ?: 0 else 0,
                                        iconCacheVersion = iconCacheVersion,
                                        iconLoader = iconLoader
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(14.dp)
                                            .height(3.dp)
                                            .clip(CircleShape)
                                            .background(tokens.accent)
                                    )
                                }
                            }
                        }

                        if (config.voice.showFloatingMic) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(tokens.accentSoft)
                                    .border(1.dp, tokens.accent.copy(alpha = 0.4f), CircleShape)
                                    .clickable { onOpenVoice() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Mic, stringResource(R.string.voice_title), tint = tokens.accent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // RIGHT: Windows 11 System Tray (Honor Phone Link + Quick Settings + Stacked Clock/Date)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Honor Smart Control / Phone Link quick icon
                        TaskbarTileButton(onClick = onOpenPhoneHub) {
                            Icon(Icons.Rounded.Phonelink, stringResource(R.string.honor_hub_title), tint = tokens.accent, modifier = Modifier.size(19.dp))
                        }

                        // Quick Settings Cluster (Wi-Fi + Volume + Battery)
                        Row(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenQuickSettings() }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (telemetry.wifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                                contentDescription = null,
                                tint = tokens.textPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = tokens.textPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                Icon(
                                    imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                    contentDescription = null,
                                    tint = if (telemetry.batteryPercent <= 15) tokens.danger else tokens.textPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${telemetry.batteryPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.textPrimary
                                )
                            }
                        }

                        // Windows 11 Stacked Time & Date (opens Focus Screen)
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onOpenFocusScreen() }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = nowTime.format(timeFmt),
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.textPrimary
                            )
                            Text(
                                text = LocalDate.now().format(dateFmt),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.5.sp,
                                color = tokens.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskbarTileButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Crisp Windows 11 Fluent 4-pane luminous Start button logo.
 */
@Composable
private fun Windows11StartLogo(
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val gap = 2.dp.toPx()
        val cell = (size.minDimension - gap) / 2f
        val r = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        val brush = Brush.linearGradient(
            colors = listOf(accent, Color(0xFF0078D4)),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
        drawRoundRect(brush = brush, topLeft = Offset(0f, 0f), size = Size(cell, cell), cornerRadius = r)
        drawRoundRect(brush = brush, topLeft = Offset(cell + gap, 0f), size = Size(cell, cell), cornerRadius = r)
        drawRoundRect(brush = brush, topLeft = Offset(0f, cell + gap), size = Size(cell, cell), cornerRadius = r)
        drawRoundRect(brush = brush, topLeft = Offset(cell + gap, cell + gap), size = Size(cell, cell), cornerRadius = r)
    }
}
