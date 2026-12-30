package com.sakeena.launcher.ui.win11

import android.content.Intent
import android.graphics.Bitmap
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Phonelink
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.core.ui.AmiriQuranFamily
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.LauncherConfig
import com.sakeena.launcher.data.SpiritualConfig
import com.sakeena.launcher.islamic.DhikrItem
import com.sakeena.launcher.islamic.PrayerTimesCalculator
import com.sakeena.launcher.system.InstalledAppInfo
import com.sakeena.launcher.system.LiveWeatherState
import com.sakeena.launcher.system.NowPlayingState
import com.sakeena.launcher.system.RecentTaskEntry
import com.sakeena.launcher.system.SystemTelemetry
import com.sakeena.launcher.ui.components.AppIconImage
import com.sakeena.launcher.ui.components.LauncherAppTile
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

/**
 * Floating top-center Nova Island pill combining a serene distant Sakina touch
 * (Quran verse / Dhikr + Next Prayer) with live Now-Playing Music controls.
 */
@Composable
fun NovaFloatingTopBar(
    currentDhikr: DhikrItem,
    spiritual: SpiritualConfig,
    nowTime: LocalTime,
    nowPlaying: NowPlayingState,
    onCycleDhikr: () -> Unit,
    onMusicPrev: () -> Unit,
    onMusicPlayPause: () -> Unit,
    onMusicNext: () -> Unit,
    onOpenNovaHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    val arabic = Locale.getDefault().language.startsWith("ar", ignoreCase = true)
    val today = LocalDate.now()
    val city = remember(spiritual.cityId) { PrayerTimesCalculator.cityById(spiritual.cityId) }
    val schedule = remember(city.id, today) { PrayerTimesCalculator.calculate(city, today) }
    val (nextPrayer, remaining) = remember(schedule, nowTime.minute, nowTime.hour) { schedule.nextPrayer(nowTime) }
    val nextName = if (arabic) nextPrayer.nameAr else nextPrayer.nameEn
    val remainingText = PrayerTimesCalculator.formatDuration(remaining, arabic)

    // Prefer showing live music bar if audio is actively playing, or let user tap toggle
    var preferMusicMode by remember { mutableStateOf(false) }
    val showMusic = preferMusicMode || (nowPlaying.isPlaying && nowPlaying.title.isNotBlank())

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp, start = 16.dp, end = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(tokens.dockBackground.copy(alpha = 0.86f))
                .border(1.dp, tokens.border, RoundedCornerShape(999.dp))
                .clickable { onOpenNovaHub() }
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showMusic) {
                Icon(Icons.Rounded.MusicNote, null, tint = tokens.accent, modifier = Modifier.size(17.dp))
                Text(
                    text = nowPlaying.title.ifBlank { stringResource(R.string.mini_music_ready) },
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onMusicPrev, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Rounded.SkipPrevious, null, tint = tokens.textSecondary, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = onMusicPlayPause,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(tokens.accent)
                    ) {
                        Icon(
                            if (nowPlaying.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            null,
                            tint = tokens.onAccent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    IconButton(onClick = onMusicNext, modifier = Modifier.size(26.dp)) {
                        Icon(Icons.Rounded.SkipNext, null, tint = tokens.textSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            } else {
                Icon(Icons.Rounded.AutoAwesome, null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                Text(
                    text = currentDhikr.arabicText,
                    fontFamily = if (currentDhikr.isQuran) AmiriQuranFamily else MaterialTheme.typography.labelMedium.fontFamily,
                    fontSize = if (currentDhikr.isQuran) 15.sp else 12.5.sp,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(tokens.accentSoft)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.Schedule, null, tint = tokens.accent, modifier = Modifier.size(12.dp))
                    Text(
                        text = "$nextName • $remainingText",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textPrimary,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onCycleDhikr, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Rounded.Refresh, stringResource(R.string.spiritual_next_dhikr), tint = tokens.textSecondary, modifier = Modifier.size(14.dp))
                }
            }

            // Tiny pill switch between Music & Sakina Adhkar inside Nova Bar
            IconButton(
                onClick = { preferMusicMode = !preferMusicMode },
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(tokens.surfaceElevated)
            ) {
                Icon(
                    imageVector = if (showMusic) Icons.Rounded.AutoAwesome else Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = tokens.accent,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Authentic Windows 11 Floating Start Menu hovering above the taskbar.
 */
@Composable
fun Windows11StartMenuOverlay(
    config: LauncherConfig,
    installedApps: List<InstalledAppInfo>,
    recentApps: List<RecentTaskEntry>,
    badgeCounts: Map<String, Int>,
    nowTime: LocalTime,
    weather: LiveWeatherState,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap?,
    onLaunchApp: (String) -> Unit,
    onOpenAllAppsDrawer: () -> Unit,
    onOpenClockStudio: () -> Unit,
    onOpenNovaHub: () -> Unit,
    onOpenPhoneHub: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFocusScreen: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    var query by remember { mutableStateOf("") }
    val arabic = Locale.getDefault().language.startsWith("ar", ignoreCase = true)
    val city = remember(config.spiritual.cityId) { PrayerTimesCalculator.cityById(config.spiritual.cityId) }
    val greetingRes = when (nowTime.hour) {
        in 5..11 -> R.string.start_greeting_morning
        in 12..17 -> R.string.start_greeting_afternoon
        else -> R.string.start_greeting_evening
    }

    val visibleApps = remember(installedApps, config.hiddenPackages, query) {
        installedApps.filter { app ->
            app.packageName !in config.hiddenPackages &&
                (query.isBlank() || app.label.contains(query.trim(), ignoreCase = true))
        }
    }

    val pinned = remember(visibleApps, config.dockPackages, query) {
        if (query.isNotBlank()) visibleApps.take(18)
        else {
            val dockFirst = config.dockPackages.mapNotNull { pkg -> visibleApps.firstOrNull { it.packageName == pkg } }
            (dockFirst + visibleApps).distinctBy { it.packageName }.take(18)
        }
    }

    val recommended = remember(recentApps, visibleApps) {
        if (recentApps.isNotEmpty()) {
            recentApps.take(4).map { it.packageName to it.label }
        } else {
            visibleApps.take(4).map { it.packageName to it.label }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.34f))
            .clickable { onDismiss() }
            .navigationBarsPadding()
            .padding(bottom = 68.dp, start = 16.dp, end = 16.dp, top = 24.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.cornerRadius))
                .background(tokens.drawerBackground)
                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                .clickable(enabled = false) {}
                .padding(top = 16.dp, start = 20.dp, end = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Ambient Greeting + Live Weather Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(greetingRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary
                )
                if (weather.tempC != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(tokens.accentSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(weather.icon(), null, tint = tokens.accent, modifier = Modifier.size(15.dp))
                        Text(
                            text = "${if (arabic) city.nameAr else city.nameEn} • ${weather.tempLabel()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.textPrimary
                        )
                    }
                }
            }

            // Search Bar inside Windows 11 Start Menu
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.start_search_placeholder)) },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = tokens.accent) },
                singleLine = true,
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Pinned Header + All Apps button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.start_pinned_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.textPrimary
                )
                TextButton(onClick = {
                    onDismiss()
                    onOpenAllAppsDrawer()
                }) {
                    Text(stringResource(R.string.start_all_apps), color = tokens.accent)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                }
            }

            // 6-column Windows 11 Pinned Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(6),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                items(pinned, key = { it.packageName }) { app ->
                    LauncherAppTile(
                        packageName = app.packageName,
                        label = app.label,
                        iconSize = 42.dp,
                        labelSizeSp = 11,
                        showLabel = true,
                        badgeCount = if (config.badgesEnabled) badgeCounts[app.packageName] ?: 0 else 0,
                        iconCacheVersion = iconCacheVersion,
                        iconLoader = iconLoader,
                        onClick = {
                            onDismiss()
                            onLaunchApp(app.packageName)
                        },
                        onLongClick = {}
                    )
                }
            }

            // Recommended / Recent strip
            if (recommended.isNotEmpty() && query.isBlank()) {
                Text(
                    text = stringResource(R.string.start_recommended_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    recommended.take(4).forEach { (pkg, label) ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tokens.surface)
                                .clickable {
                                    onDismiss()
                                    onLaunchApp(pkg)
                                }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppIconImage(
                                packageName = pkg,
                                label = label,
                                iconSize = 28.dp,
                                badgeCount = 0,
                                iconCacheVersion = iconCacheVersion,
                                iconLoader = iconLoader
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = tokens.border)

            // Windows 11 Start Footer Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            onDismiss()
                            onOpenNovaHub()
                        }
                        .padding(horizontal = 8.dp, vertical = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(tokens.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = tokens.accent, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = stringResource(R.string.app_display_name),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.textPrimary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = { onDismiss(); onOpenClockStudio() }) {
                        Icon(Icons.Rounded.Schedule, stringResource(R.string.settings_cat_clocks), tint = tokens.textPrimary)
                    }
                    IconButton(onClick = { onDismiss(); onOpenPhoneHub() }) {
                        Icon(Icons.Rounded.Phonelink, stringResource(R.string.honor_hub_title), tint = tokens.accent)
                    }
                    IconButton(onClick = { onDismiss(); onOpenSettings() }) {
                        Icon(Icons.Rounded.Settings, stringResource(R.string.settings_title), tint = tokens.textPrimary)
                    }
                    IconButton(onClick = { onDismiss(); onOpenFocusScreen() }) {
                        Icon(Icons.Rounded.CenterFocusStrong, stringResource(R.string.focus_screen_title), tint = tokens.textPrimary)
                    }
                }
            }
        }
    }
}

/**
 * Windows 11 Quick Settings Flyout anchored above the System Tray:
 * Live Music Player + 8 Fluent Action Tiles (including Side Board & Lock Desktop) + Volume + Telemetry.
 */
@Composable
fun Windows11QuickSettingsFlyout(
    nowPlaying: NowPlayingState,
    telemetry: SystemTelemetry,
    desktopLocked: Boolean,
    onMusicPrev: () -> Unit,
    onMusicPlayPause: () -> Unit,
    onMusicNext: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onToggleLockDesktop: () -> Unit,
    onOpenSideBoard: () -> Unit,
    onOpenPhoneHub: () -> Unit,
    onOpenNovaHub: () -> Unit,
    onOpenFocusScreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val context = LocalContext.current
    var volumeSlider by remember(telemetry.volumePercent) { mutableIntStateOf(telemetry.volumePercent) }
    val art = remember(nowPlaying.albumArt) { nowPlaying.albumArt?.asImageBitmap() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.25f))
            .clickable { onDismiss() }
            .navigationBarsPadding()
            .padding(bottom = 68.dp, end = 16.dp, start = 16.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 396.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(tokens.cornerRadius))
                .background(tokens.drawerBackground)
                .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Music Media Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(tokens.surface)
                    .border(1.dp, tokens.border, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(tokens.accentSoft),
                    contentAlignment = Alignment.Center
                ) {
                    if (art != null) {
                        Image(art, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(Icons.Rounded.MusicNote, null, tint = tokens.accent, modifier = Modifier.size(22.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = nowPlaying.title.ifBlank { stringResource(R.string.mini_music_ready) },
                        style = MaterialTheme.typography.titleSmall,
                        color = tokens.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = nowPlaying.artist.ifBlank { stringResource(R.string.mini_music_subtitle) },
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onMusicPrev, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = tokens.textPrimary, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onMusicPlayPause,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(tokens.accent)
                ) {
                    Icon(
                        if (nowPlaying.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        null,
                        tint = tokens.onAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onMusicNext, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Rounded.SkipNext, null, tint = tokens.textPrimary, modifier = Modifier.size(18.dp))
                }
            }

            // 2x4 Windows 11 Quick Action Tiles
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickTile(
                    icon = Icons.Rounded.Wifi,
                    label = stringResource(R.string.qs_wifi),
                    active = telemetry.wifiConnected,
                    onClick = { runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) } },
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.Rounded.Bluetooth,
                    label = stringResource(R.string.qs_bluetooth),
                    active = false,
                    onClick = { runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) } },
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.Rounded.Phonelink,
                    label = stringResource(R.string.qs_honor_connect),
                    active = true,
                    onClick = { onDismiss(); onOpenPhoneHub() },
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.AutoMirrored.Rounded.ViewSidebar,
                    label = stringResource(R.string.qs_side_board),
                    active = false,
                    onClick = { onDismiss(); onOpenSideBoard() },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickTile(
                    icon = Icons.Rounded.AutoAwesome,
                    label = stringResource(R.string.qs_adhkar),
                    active = false,
                    onClick = { onDismiss(); onOpenNovaHub() },
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.Rounded.CenterFocusStrong,
                    label = stringResource(R.string.focus_screen_title),
                    active = false,
                    onClick = { onDismiss(); onOpenFocusScreen() },
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = if (desktopLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                    label = stringResource(R.string.qs_lock_desktop),
                    active = desktopLocked,
                    onClick = { onToggleLockDesktop() },
                    modifier = Modifier.weight(1f)
                )
                QuickTile(
                    icon = Icons.Rounded.Settings,
                    label = stringResource(R.string.settings_title),
                    active = false,
                    onClick = { onDismiss(); onOpenSettings() },
                    modifier = Modifier.weight(1f)
                )
            }

            // Real Volume Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                Slider(
                    value = volumeSlider.toFloat(),
                    onValueChange = {
                        volumeSlider = it.toInt()
                        onVolumeChange(volumeSlider)
                    },
                    valueRange = 0f..100f,
                    modifier = Modifier.weight(1f)
                )
                Text("$volumeSlider%", style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
            }

            HorizontalDivider(color = tokens.border)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${telemetry.batteryPercent}%  •  ${stringResource(R.string.mini_system_ram, telemetry.ramUsedPercent)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textSecondary
                )
                Text(
                    text = stringResource(R.string.mini_system_storage, String.format(Locale.US, "%.1f", telemetry.storageFreeGb)),
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textMuted
                )
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) tokens.accentSoft else tokens.surface)
            .border(1.dp, if (active) tokens.accent.copy(alpha = 0.55f) else tokens.border, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(icon, null, tint = if (active) tokens.accent else tokens.textPrimary, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = tokens.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
