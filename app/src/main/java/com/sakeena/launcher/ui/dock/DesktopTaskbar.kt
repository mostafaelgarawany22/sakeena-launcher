package com.sakeena.launcher.ui.dock

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.LauncherConfig
import com.sakeena.launcher.system.InstalledAppInfo
import com.sakeena.launcher.system.RecentTaskEntry
import com.sakeena.launcher.ui.components.LauncherAppTile
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DesktopTaskbar(
    config: LauncherConfig,
    installedApps: List<InstalledAppInfo>,
    runningApps: List<RecentTaskEntry>,
    badgeCounts: Map<String, Int>,
    nowTime: LocalTime,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap?,
    onOpenSearch: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenRecents: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFocusScreen: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onToggleDockPin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    var temporarilyShown by remember(config.grid.dockAutoHide) { mutableStateOf(!config.grid.dockAutoHide) }
    val showFull = !config.grid.dockAutoHide || temporarilyShown

    val pinnedApps = remember(installedApps, config.dockPackages, config.grid.dockMaxIcons) {
        config.dockPackages
            .take(config.grid.dockMaxIcons)
            .mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
    }
    val pinnedSet = remember(pinnedApps) { pinnedApps.map { it.packageName }.toSet() }
    val runningExtra = remember(runningApps, pinnedSet) {
        runningApps.filterNot { it.packageName in pinnedSet }.take(4)
    }

    val timeFmt = remember { DateTimeFormatter.ofPattern("HH:mm") }
    val dateFmt = remember { DateTimeFormatter.ofPattern("d MMM", Locale.getDefault()) }

    AnimatedContent(
        targetState = showFull,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .pointerInput(Unit) {
                var accumY = 0f
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (accumY < -50f) {
                            if (!showFull) temporarilyShown = true else onOpenDrawer()
                        } else if (accumY > 50f && config.grid.dockAutoHide) {
                            temporarilyShown = false
                        }
                        accumY = 0f
                    },
                    onVerticalDrag = { _, dy -> accumY += dy }
                )
            },
        label = "taskbar_autohide"
    ) { expanded ->
        if (!expanded) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(tokens.dockBackground)
                        .border(1.dp, tokens.border, RoundedCornerShape(999.dp))
                        .clickable { temporarilyShown = true }
                        .padding(horizontal = 18.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowUp, null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = stringResource(R.string.taskbar_show_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textSecondary
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(tokens.cornerRadius))
                    .background(tokens.dockBackground)
                    .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // LEFT: App Drawer + Search Pill + Recents
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.7f).dp))
                        .background(tokens.accentSoft)
                ) {
                    Icon(Icons.Rounded.Apps, stringResource(R.string.taskbar_all_apps), tint = tokens.accent)
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(tokens.surfaceElevated)
                        .border(1.dp, tokens.border, RoundedCornerShape(999.dp))
                        .clickable { onOpenSearch() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Search, null, tint = tokens.accent, modifier = Modifier.size(17.dp))
                    Text(
                        text = stringResource(R.string.taskbar_search_hint),
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(128.dp)
                    )
                }

                IconButton(
                    onClick = onOpenRecents,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.65f).dp))
                        .background(tokens.surfaceElevated)
                ) {
                    Icon(Icons.Rounded.ViewCarousel, stringResource(R.string.taskbar_recents), tint = tokens.textPrimary, modifier = Modifier.size(20.dp))
                }

                // CENTER: Pinned Apps + Running Apps Section
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
                ) {
                    pinnedApps.forEach { app ->
                        val isRunning = runningApps.any { it.packageName == app.packageName }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            LauncherAppTile(
                                packageName = app.packageName,
                                label = app.label,
                                iconSize = 40.dp,
                                labelSizeSp = 10,
                                showLabel = false,
                                badgeCount = if (config.badgesEnabled) badgeCounts[app.packageName] ?: 0 else 0,
                                iconCacheVersion = iconCacheVersion,
                                iconLoader = iconLoader,
                                onClick = { onLaunchApp(app.packageName) },
                                onLongClick = { onToggleDockPin(app.packageName) }
                            )
                            Box(
                                modifier = Modifier
                                    .width(if (isRunning) 14.dp else 4.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(if (isRunning) tokens.accent else tokens.textMuted.copy(alpha = 0.25f))
                            )
                        }
                    }

                    if (runningExtra.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .width(1.dp)
                                .height(30.dp)
                                .background(tokens.border)
                        )
                        runningExtra.forEach { task ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                LauncherAppTile(
                                    packageName = task.packageName,
                                    label = task.label,
                                    iconSize = 38.dp,
                                    labelSizeSp = 10,
                                    showLabel = false,
                                    badgeCount = if (config.badgesEnabled) badgeCounts[task.packageName] ?: 0 else 0,
                                    iconCacheVersion = iconCacheVersion,
                                    iconLoader = iconLoader,
                                    onClick = { onLaunchApp(task.packageName) }
                                )
                                Box(
                                    modifier = Modifier
                                        .width(12.dp)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(tokens.success)
                                )
                            }
                        }
                    }
                }

                // RIGHT: Floating Mic Button + Settings + Clock (opens Focus Screen)
                if (config.voice.showFloatingMic) {
                    IconButton(
                        onClick = onOpenVoice,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(tokens.accent)
                    ) {
                        Icon(Icons.Rounded.Mic, stringResource(R.string.taskbar_voice), tint = tokens.onAccent, modifier = Modifier.size(20.dp))
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.65f).dp))
                        .background(tokens.surfaceElevated)
                ) {
                    Icon(Icons.Rounded.Settings, stringResource(R.string.taskbar_settings), tint = tokens.textPrimary, modifier = Modifier.size(20.dp))
                }

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape((tokens.cornerRadius.value * 0.65f).dp))
                        .clickable { onOpenFocusScreen() }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = nowTime.format(timeFmt),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = tokens.textPrimary
                    )
                    Text(
                        text = LocalDate.now().format(dateFmt),
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textSecondary
                    )
                }
            }
        }
    }
}
