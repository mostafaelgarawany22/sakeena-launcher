package com.sakeena.launcher.ui.desktop

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.graphics.Bitmap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.automirrored.rounded.SendToMobile
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.R
import com.sakeena.launcher.data.AppFolder
import com.sakeena.launcher.data.DesktopItem
import com.sakeena.launcher.data.DesktopItemType
import com.sakeena.launcher.data.LauncherConfig
import com.sakeena.launcher.islamic.DhikrItem
import com.sakeena.launcher.islamic.PrayerTimesCalculator
import com.sakeena.launcher.system.InstalledAppInfo
import com.sakeena.launcher.system.LiveWeatherState
import com.sakeena.launcher.system.NowPlayingState
import com.sakeena.launcher.system.SystemTelemetry
import com.sakeena.launcher.ui.components.LauncherAppTile
import com.sakeena.launcher.ui.miniapps.MiniCalculatorWidget
import com.sakeena.launcher.ui.miniapps.MusicControllerWidget
import com.sakeena.launcher.ui.miniapps.PomodoroWidget
import com.sakeena.launcher.ui.miniapps.QuickTasksWidget
import com.sakeena.launcher.ui.miniapps.StickyNoteWidget
import com.sakeena.launcher.ui.miniapps.SystemMonitorWidget
import com.sakeena.launcher.ui.spiritual.BuiltInAdhkarWidget
import com.sakeena.launcher.ui.spiritual.BuiltInPrayerWidget
import java.time.LocalTime
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DesktopWorkspace(
    config: LauncherConfig,
    pagerState: PagerState,
    installedApps: List<InstalledAppInfo>,
    badgeCounts: Map<String, Int>,
    nowTime: LocalTime,
    nowPlaying: NowPlayingState,
    telemetry: SystemTelemetry,
    weather: LiveWeatherState,
    currentDhikr: DhikrItem,
    iconCacheVersion: Int,
    appWidgetHost: AppWidgetHost?,
    iconLoader: (String) -> Bitmap?,
    onLaunchApp: (String) -> Unit,
    onOpenDesktopFolder: (String) -> Unit,
    onCreateDesktopFolder: (page: Int, name: String) -> Unit,
    onAddExistingFolderToDesktop: (page: Int, folder: AppFolder) -> Unit,
    onToggleLockDesktop: () -> Unit,
    onRefreshWeather: () -> Unit,
    onMoveItem: (itemId: String, page: Int, col: Int, row: Int) -> Unit,
    onResizeItem: (itemId: String, spanX: Int, spanY: Int) -> Unit,
    onRemoveItem: (itemId: String) -> Unit,
    onAddAppShortcut: (page: Int, app: InstalledAppInfo) -> Unit,
    onAddBuiltinWidget: (page: Int, type: DesktopItemType) -> Unit,
    onPickSystemWidget: (page: Int) -> Unit,
    onAddDesktopPage: () -> Unit,
    onToggleDockPin: (String) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    onOpenIconOverride: (String) -> Unit,
    onSendToPhone: (String) -> Unit,
    onMusicPrev: () -> Unit,
    onMusicPlayPause: () -> Unit,
    onMusicNext: () -> Unit,
    onSaveStickyNote: (String) -> Unit,
    onAddQuickTask: (String) -> Unit,
    onToggleQuickTask: (String) -> Unit,
    onDeleteQuickTask: (String) -> Unit,
    onCycleDhikr: () -> Unit,
    onOpenSpiritualSheet: () -> Unit,
    onOpenClockStudio: () -> Unit,
    onOpenWallpaperSettings: () -> Unit,
    onOpenWidgetsBoard: () -> Unit,
    onOpenFocusScreen: () -> Unit,
    onOpenSettings: () -> Unit,
    onGestureSwipeUp: () -> Unit,
    onGestureSwipeDown: () -> Unit,
    onGestureTwoFinger: () -> Unit,
    onGestureDoubleTap: () -> Unit,
    onGestureLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalSakinaTokens.current
    val context = LocalContext.current
    val density = LocalDensity.current

    var menuItemId by remember { mutableStateOf<String?>(null) }
    var movingItem by remember { mutableStateOf<DesktopItem?>(null) }
    var resizingItem by remember { mutableStateOf<DesktopItem?>(null) }
    var showDesktopMenu by remember { mutableStateOf(false) }
    var showAddAppDialog by remember { mutableStateOf(false) }
    var showAddFolderDialog by remember { mutableStateOf(false) }
    var showAddWidgetDialog by remember { mutableStateOf(false) }

    val cols = config.grid.desktopCols
    val rows = config.grid.desktopRows
    val locked = config.grid.lockDesktop

    Box(
        modifier = modifier
            .fillMaxSize()
            // Multi-touch & vertical swipe gestures on desktop background
            .pointerInput(config.gestures) {
                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                    var startY = firstDown.position.y
                    var startX = firstDown.position.x
                    var maxPointers = 1
                    var lastY = startY
                    var lastX = startX
                    var handled = false
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.changes.any { it.isConsumed }) handled = true
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.size > maxPointers) maxPointers = pressed.size
                        if (pressed.isNotEmpty()) {
                            lastY = pressed.first().position.y
                            lastX = pressed.first().position.x
                        } else {
                            break
                        }
                    }
                    val dy = lastY - startY
                    val dx = lastX - startX
                    if (!handled && abs(dy) > 110f && abs(dy) > abs(dx) * 1.3f) {
                        if (maxPointers >= 2) {
                            onGestureTwoFinger()
                        } else if (dy < 0) {
                            onGestureSwipeUp()
                        } else {
                            onGestureSwipeDown()
                        }
                    }
                }
            }
            .pointerInput(config.gestures) {
                detectTapGestures(
                    onDoubleTap = { onGestureDoubleTap() },
                    onLongPress = {
                        if (config.gestures.longPress.action == com.sakeena.launcher.data.GestureActionType.NONE) {
                            showDesktopMenu = true
                        } else {
                            onGestureLongPress()
                        }
                    }
                )
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Move-mode banner
            movingItem?.let { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(tokens.cornerRadius))
                        .background(tokens.accent)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.home_drag_hint, item.label.ifBlank { item.type.name }),
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.onAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = { movingItem = null }) {
                        Text(stringResource(R.string.action_cancel), color = tokens.onAccent)
                    }
                }
            }

            // Multi-page desktop HorizontalPager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val pageItems = remember(config.desktopItems, pageIndex) {
                    config.desktopItems.filter { it.page == pageIndex }
                }

                // Physical left-to-right canvas coordinates so dragging right ALWAYS moves physically
                // right and dragging left ALWAYS moves physically left even in Arabic RTL locales.
                BoxWithConstraints(
                    contentAlignment = AbsoluteAlignment.TopLeft,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    val cellW = maxWidth / cols
                    val cellH = maxHeight / rows
                    val cellWPx = with(density) { cellW.toPx() }
                    val cellHPx = with(density) { cellH.toPx() }

                    // Interactive drop cells visible while moving an item
                    if (movingItem != null) {
                        for (r in 0 until rows) {
                            for (c in 0 until cols) {
                                Box(
                                    modifier = Modifier
                                        .absoluteOffset(x = cellW * c, y = cellH * r)
                                        .size(width = cellW, height = cellH)
                                        .padding(4.dp)
                                        .clip(RoundedCornerShape(tokens.cornerRadius))
                                        .background(tokens.accentSoft)
                                        .border(1.dp, tokens.accent.copy(alpha = 0.5f), RoundedCornerShape(tokens.cornerRadius))
                                        .clickable {
                                            movingItem?.let { target ->
                                                onMoveItem(target.id, pageIndex, c, r)
                                            }
                                            movingItem = null
                                        }
                                )
                            }
                        }
                    }

                    // Render each freely placed desktop item
                    pageItems.forEach { item ->
                        val clampedCol = item.col.coerceIn(0, cols - 1)
                        val clampedRow = item.row.coerceIn(0, rows - 1)
                        val clampedSpanX = item.spanX.coerceIn(1, cols - clampedCol)
                        val clampedSpanY = item.spanY.coerceIn(1, rows - clampedRow)

                        var dragOffsetX by remember(item.id) { mutableFloatStateOf(0f) }
                        var dragOffsetY by remember(item.id) { mutableFloatStateOf(0f) }
                        var isDragging by remember(item.id) { mutableStateOf(false) }

                        Box(
                            modifier = Modifier
                                .zIndex(if (isDragging) 10f else 0f)
                                .absoluteOffset(x = cellW * clampedCol, y = cellH * clampedRow)
                                .absoluteOffset { IntOffset(dragOffsetX.roundToInt(), dragOffsetY.roundToInt()) }
                                .size(width = cellW * clampedSpanX, height = cellH * clampedSpanY)
                                .padding(4.dp)
                                .then(
                                    if (!locked) {
                                        Modifier.pointerInput(
                                            item.id,
                                            pageIndex,
                                            clampedCol,
                                            clampedRow,
                                            clampedSpanX,
                                            clampedSpanY,
                                            cols,
                                            rows,
                                            cellWPx,
                                            cellHPx,
                                            locked
                                        ) {
                                            detectDragGestures(
                                                onDragStart = { isDragging = true },
                                                onDragCancel = {
                                                    isDragging = false
                                                    dragOffsetX = 0f
                                                    dragOffsetY = 0f
                                                },
                                                onDragEnd = {
                                                    if (isDragging && (abs(dragOffsetX) > cellWPx * 0.35f || abs(dragOffsetY) > cellHPx * 0.35f)) {
                                                        val targetCol = (clampedCol + (dragOffsetX / cellWPx).roundToInt()).coerceIn(0, cols - clampedSpanX)
                                                        val targetRow = (clampedRow + (dragOffsetY / cellHPx).roundToInt()).coerceIn(0, rows - clampedSpanY)
                                                        onMoveItem(item.id, pageIndex, targetCol, targetRow)
                                                    }
                                                    isDragging = false
                                                    dragOffsetX = 0f
                                                    dragOffsetY = 0f
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragOffsetX += dragAmount.x
                                                    dragOffsetY += dragAmount.y
                                                }
                                            )
                                        }
                                    } else Modifier
                                )
                                .then(
                                    if (isDragging) {
                                        Modifier.border(2.dp, tokens.accent, RoundedCornerShape(tokens.cornerRadius))
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            when (item.type) {
                                DesktopItemType.APP_SHORTCUT -> {
                                    val liveApp = installedApps.firstOrNull { it.packageName == item.packageName }
                                    val displayLabel = liveApp?.label ?: item.label.ifBlank { item.packageName }
                                    val badge = if (config.badgesEnabled) badgeCounts[item.packageName] ?: 0 else 0
                                    LauncherAppTile(
                                        packageName = item.packageName,
                                        label = displayLabel,
                                        iconSize = config.grid.iconSizeDp.dp,
                                        labelSizeSp = config.grid.labelSizeSp,
                                        showLabel = config.grid.showLabels,
                                        badgeCount = badge,
                                        iconCacheVersion = iconCacheVersion,
                                        iconLoader = iconLoader,
                                        onClick = { onLaunchApp(item.packageName) },
                                        onLongClick = { menuItemId = item.id },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                DesktopItemType.FOLDER -> {
                                    val folderObj = config.folders.firstOrNull { it.id == item.folderId }
                                    DesktopFolderTile(
                                        folder = folderObj,
                                        fallbackLabel = item.label.ifBlank { stringResource(R.string.drawer_folders) },
                                        installedApps = installedApps,
                                        badgeCounts = badgeCounts,
                                        badgesEnabled = config.badgesEnabled,
                                        iconSize = config.grid.iconSizeDp.dp,
                                        labelSizeSp = config.grid.labelSizeSp,
                                        showLabel = config.grid.showLabels,
                                        iconCacheVersion = iconCacheVersion,
                                        iconLoader = iconLoader,
                                        onClick = {
                                            if (item.folderId.isNotBlank()) onOpenDesktopFolder(item.folderId)
                                        },
                                        onLongClick = { menuItemId = item.id },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                DesktopItemType.BUILTIN_CLOCK -> {
                                    CustomizableDesktopClock(
                                        clock = config.clock,
                                        nowTime = nowTime,
                                        onClick = onOpenClockStudio,
                                        onLongClick = { menuItemId = item.id }
                                    )
                                }

                                DesktopItemType.BUILTIN_MUSIC -> {
                                    MusicControllerWidget(
                                        nowPlaying = nowPlaying,
                                        onPrev = onMusicPrev,
                                        onPlayPause = onMusicPlayPause,
                                        onNext = onMusicNext,
                                        onOpenPlayerOrSettings = {
                                            if (nowPlaying.packageName.isNotBlank()) onLaunchApp(nowPlaying.packageName)
                                            else onMusicPlayPause()
                                        },
                                        onLongClick = { menuItemId = item.id }
                                    )
                                }

                                DesktopItemType.BUILTIN_NOTES -> {
                                    StickyNoteWidget(
                                        noteText = config.miniApps.stickyNoteText,
                                        onSaveNote = onSaveStickyNote,
                                        onLongClick = { menuItemId = item.id }
                                    )
                                }

                                DesktopItemType.BUILTIN_POMODORO -> {
                                    PomodoroWidget(onLongClick = { menuItemId = item.id })
                                }

                                DesktopItemType.BUILTIN_CALCULATOR -> {
                                    MiniCalculatorWidget(onLongClick = { menuItemId = item.id })
                                }

                                DesktopItemType.BUILTIN_TASKS -> {
                                    QuickTasksWidget(
                                        tasks = config.miniApps.tasks,
                                        onAddTask = onAddQuickTask,
                                        onToggleTask = onToggleQuickTask,
                                        onDeleteTask = onDeleteQuickTask,
                                        onLongClick = { menuItemId = item.id }
                                    )
                                }

                                DesktopItemType.BUILTIN_SYSTEM -> {
                                    SystemMonitorWidget(
                                        telemetry = telemetry,
                                        onLongClick = { menuItemId = item.id }
                                    )
                                }

                                DesktopItemType.BUILTIN_FOCUS -> {
                                    BuiltInFocusWidget(
                                        onClick = onOpenFocusScreen,
                                        onLongClick = { menuItemId = item.id }
                                    )
                                }

                                DesktopItemType.BUILTIN_WEATHER -> {
                                    BuiltInWeatherWidget(
                                        cityId = config.spiritual.cityId,
                                        weather = weather,
                                        onClick = onRefreshWeather,
                                        onLongClick = { menuItemId = item.id }
                                    )
                                }

                                DesktopItemType.BUILTIN_ADHKAR -> {
                                    BuiltInAdhkarWidget(
                                        currentDhikr = currentDhikr,
                                        onCycleDhikr = onCycleDhikr,
                                        onOpenSheet = onOpenSpiritualSheet,
                                        onLongClick = { menuItemId = item.id }
                                    )
                                }

                                DesktopItemType.BUILTIN_PRAYER -> {
                                    BuiltInPrayerWidget(
                                        cityId = config.spiritual.cityId,
                                        nowTime = nowTime,
                                        onOpenSheet = onOpenSpiritualSheet,
                                        onLongClick = { menuItemId = item.id }
                                    )
                                }

                                DesktopItemType.ANDROID_WIDGET -> {
                                    AndroidSystemWidgetCard(
                                        appWidgetId = item.appWidgetId,
                                        appWidgetHost = appWidgetHost,
                                        onLongClick = { menuItemId = item.id }
                                    )
                                }
                            }

                            // Per-item Long-Press Context Menu
                            DropdownMenu(
                                expanded = menuItemId == item.id,
                                onDismissRequest = { menuItemId = null }
                            ) {
                                if (!locked) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_menu_move)) },
                                        leadingIcon = { Icon(Icons.Rounded.OpenWith, null) },
                                        onClick = {
                                            movingItem = item
                                            menuItemId = null
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_menu_resize)) },
                                        leadingIcon = { Icon(Icons.Rounded.Widgets, null) },
                                        onClick = {
                                            resizingItem = item
                                            menuItemId = null
                                        }
                                    )
                                } else {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_unlock_desktop)) },
                                        leadingIcon = { Icon(Icons.Rounded.LockOpen, null) },
                                        onClick = {
                                            onToggleLockDesktop()
                                            menuItemId = null
                                        }
                                    )
                                }
                                if (item.type == DesktopItemType.APP_SHORTCUT && item.packageName.isNotBlank()) {
                                    val pinned = config.dockPackages.contains(item.packageName)
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                stringResource(
                                                    if (pinned) R.string.home_menu_unpin_dock else R.string.home_menu_pin_dock
                                                )
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
                                        onClick = {
                                            onToggleDockPin(item.packageName)
                                            menuItemId = null
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_menu_icon_override)) },
                                        leadingIcon = { Icon(Icons.Rounded.Image, null) },
                                        onClick = {
                                            onOpenIconOverride(item.packageName)
                                            menuItemId = null
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_menu_app_info)) },
                                        leadingIcon = { Icon(Icons.Rounded.Info, null) },
                                        onClick = {
                                            onOpenAppInfo(item.packageName)
                                            menuItemId = null
                                        }
                                    )
                                    if (config.phoneLink.enabled) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.home_menu_send_phone)) },
                                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.SendToMobile, null) },
                                            onClick = {
                                                onSendToPhone("https://play.google.com/store/apps/details?id=${item.packageName}")
                                                menuItemId = null
                                            }
                                        )
                                    }
                                }
                                if (!locked) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.home_menu_remove)) },
                                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null) },
                                        onClick = {
                                            onRemoveItem(item.id)
                                            menuItemId = null
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (pageItems.isEmpty()) {
                        Text(
                            text = stringResource(R.string.home_empty_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }

            // Desktop Page Indicator Dots (only shown when user adds extra pages)
            if (config.desktopPages > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(config.desktopPages) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(7.dp)
                                .width(if (active) 22.dp else 7.dp)
                                .clip(CircleShape)
                                .background(if (active) tokens.accent else tokens.textMuted.copy(alpha = 0.45f))
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.home_page_indicator, pagerState.currentPage + 1, config.desktopPages),
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.textMuted
                    )
                }
            }
        }

        // Empty-Desktop Context Menu Dialog
        if (showDesktopMenu) {
            AlertDialog(
                onDismissRequest = { showDesktopMenu = false },
                title = { Text(stringResource(R.string.app_display_name)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        DesktopMenuRow(Icons.Rounded.Apps, stringResource(R.string.home_add_app_shortcut)) {
                            showDesktopMenu = false
                            showAddAppDialog = true
                        }
                        DesktopMenuRow(Icons.Rounded.CreateNewFolder, stringResource(R.string.home_add_folder)) {
                            showDesktopMenu = false
                            showAddFolderDialog = true
                        }
                        DesktopMenuRow(Icons.Rounded.Widgets, stringResource(R.string.widgets_board_title)) {
                            showDesktopMenu = false
                            onOpenWidgetsBoard()
                        }
                        DesktopMenuRow(Icons.Rounded.Schedule, stringResource(R.string.settings_cat_clocks)) {
                            showDesktopMenu = false
                            onOpenClockStudio()
                        }
                        DesktopMenuRow(Icons.Rounded.Image, stringResource(R.string.home_change_wallpaper)) {
                            showDesktopMenu = false
                            onOpenWallpaperSettings()
                        }
                        DesktopMenuRow(Icons.Rounded.Settings, stringResource(R.string.home_customize_colors)) {
                            showDesktopMenu = false
                            onOpenSettings()
                        }
                        DesktopMenuRow(
                            if (locked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            stringResource(if (locked) R.string.home_unlock_desktop else R.string.home_lock_desktop)
                        ) {
                            showDesktopMenu = false
                            onToggleLockDesktop()
                        }
                        DesktopMenuRow(Icons.Rounded.Add, stringResource(R.string.home_add_page)) {
                            showDesktopMenu = false
                            onAddDesktopPage()
                        }
                        DesktopMenuRow(Icons.Rounded.CenterFocusStrong, stringResource(R.string.home_open_focus)) {
                            showDesktopMenu = false
                            onOpenFocusScreen()
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showDesktopMenu = false }) {
                        Text(stringResource(R.string.action_close))
                    }
                }
            )
        }

        // Add Desktop Folder Dialog (create new or place existing folder)
        if (showAddFolderDialog) {
            var newFolderName by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showAddFolderDialog = false },
                title = { Text(stringResource(R.string.folder_new_desktop_title)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = stringResource(R.string.folder_pick_or_create),
                            style = MaterialTheme.typography.bodySmall,
                            color = tokens.textSecondary
                        )
                        OutlinedTextField(
                            value = newFolderName,
                            onValueChange = { newFolderName = it },
                            placeholder = { Text(stringResource(R.string.drawer_folder_name_hint)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (config.folders.isNotEmpty()) {
                            LazyColumn(
                                modifier = Modifier.height(140.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(config.folders, key = { it.id }) { folder ->
                                    DesktopMenuRow(Icons.Rounded.Folder, "${folder.name} (${folder.packages.size})") {
                                        onAddExistingFolderToDesktop(pagerState.currentPage, folder)
                                        showAddFolderDialog = false
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = newFolderName.isNotBlank(),
                        onClick = {
                            onCreateDesktopFolder(pagerState.currentPage, newFolderName)
                            showAddFolderDialog = false
                        }
                    ) {
                        Text(stringResource(R.string.action_add))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddFolderDialog = false }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }

        // Resize Item Dialog
        resizingItem?.let { target ->
            var spanX by remember(target.id) { mutableIntStateOf(target.spanX) }
            var spanY by remember(target.id) { mutableIntStateOf(target.spanY) }
            AlertDialog(
                onDismissRequest = { resizingItem = null },
                title = { Text(stringResource(R.string.home_resize_title)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.grid_desktop_cols, spanX))
                        Slider(
                            value = spanX.toFloat(),
                            onValueChange = { spanX = it.roundToInt().coerceIn(1, cols) },
                            valueRange = 1f..cols.toFloat(),
                            steps = (cols - 2).coerceAtLeast(0)
                        )
                        Text(stringResource(R.string.grid_desktop_rows, spanY))
                        Slider(
                            value = spanY.toFloat(),
                            onValueChange = { spanY = it.roundToInt().coerceIn(1, rows) },
                            valueRange = 1f..rows.toFloat(),
                            steps = (rows - 2).coerceAtLeast(0)
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        onResizeItem(target.id, spanX, spanY)
                        resizingItem = null
                    }) {
                        Text(stringResource(R.string.action_apply))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { resizingItem = null }) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }

        // Add App Shortcut Picker Dialog
        if (showAddAppDialog) {
            AlertDialog(
                onDismissRequest = { showAddAppDialog = false },
                title = { Text(stringResource(R.string.home_add_app_shortcut)) },
                text = {
                    LazyColumn(
                        modifier = Modifier.height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(installedApps, key = { it.packageName }) { app ->
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onAddAppShortcut(pagerState.currentPage, app)
                                        showAddAppDialog = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAddAppDialog = false }) {
                        Text(stringResource(R.string.action_close))
                    }
                }
            )
        }

        // Add Widget Picker Dialog (Built-in + Real Android AppWidgets)
        if (showAddWidgetDialog) {
            AlertDialog(
                onDismissRequest = { showAddWidgetDialog = false },
                title = { Text(stringResource(R.string.widget_picker_title)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DesktopMenuRow(Icons.Rounded.Widgets, stringResource(R.string.widget_clock_title)) {
                            onAddBuiltinWidget(pagerState.currentPage, DesktopItemType.BUILTIN_CLOCK)
                            showAddWidgetDialog = false
                        }
                        DesktopMenuRow(Icons.Rounded.AutoAwesome, stringResource(R.string.widget_adhkar_title)) {
                            onAddBuiltinWidget(pagerState.currentPage, DesktopItemType.BUILTIN_ADHKAR)
                            showAddWidgetDialog = false
                        }
                        DesktopMenuRow(Icons.Rounded.Schedule, stringResource(R.string.widget_prayer_title)) {
                            onAddBuiltinWidget(pagerState.currentPage, DesktopItemType.BUILTIN_PRAYER)
                            showAddWidgetDialog = false
                        }
                        DesktopMenuRow(Icons.Rounded.CenterFocusStrong, stringResource(R.string.widget_focus_title)) {
                            onAddBuiltinWidget(pagerState.currentPage, DesktopItemType.BUILTIN_FOCUS)
                            showAddWidgetDialog = false
                        }
                        DesktopMenuRow(Icons.Rounded.WbSunny, stringResource(R.string.widget_weather_title)) {
                            onAddBuiltinWidget(pagerState.currentPage, DesktopItemType.BUILTIN_WEATHER)
                            showAddWidgetDialog = false
                        }
                        DesktopMenuRow(Icons.Rounded.Add, stringResource(R.string.widget_system_pick)) {
                            showAddWidgetDialog = false
                            onPickSystemWidget(pagerState.currentPage)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAddWidgetDialog = false }) {
                        Text(stringResource(R.string.action_close))
                    }
                }
            )
        }
    }
}

@Composable
private fun DesktopMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, null, tint = LocalSakinaTokens.current.accent, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BuiltInFocusWidget(
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Rounded.CenterFocusStrong, null, tint = tokens.accent, modifier = Modifier.size(26.dp))
        Column {
            Text(
                stringResource(R.string.focus_screen_title),
                style = MaterialTheme.typography.titleSmall,
                color = tokens.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                stringResource(R.string.home_open_focus),
                style = MaterialTheme.typography.labelSmall,
                color = tokens.textSecondary,
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BuiltInWeatherWidget(
    cityId: String,
    weather: LiveWeatherState,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val tokens = LocalSakinaTokens.current
    val arabic = Locale.getDefault().language.startsWith("ar", ignoreCase = true)
    val city = remember(cityId) { PrayerTimesCalculator.cityById(cityId) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(weather.icon(), null, tint = tokens.accent, modifier = Modifier.size(28.dp))
            Column {
                Text(
                    text = "${if (arabic) city.nameAr else city.nameEn} • ${weather.conditionLabel(arabic)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (weather.feelsLikeC != null && weather.windKmh != null) {
                        stringResource(R.string.weather_feels_like, weather.feelsLikeC, weather.windKmh)
                    } else {
                        stringResource(R.string.weather_tap_refresh)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Text(
            text = weather.tempLabel(),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = tokens.accent
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AndroidSystemWidgetCard(
    appWidgetId: Int,
    appWidgetHost: AppWidgetHost?,
    onLongClick: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalSakinaTokens.current
    val manager = remember(context) { AppWidgetManager.getInstance(context) }
    val providerInfo = remember(appWidgetId) {
        if (appWidgetId >= 0) runCatching { manager.getAppWidgetInfo(appWidgetId) }.getOrNull() else null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .background(tokens.surface)
            .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(onClick = {}, onLongClick = onLongClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (appWidgetHost != null && providerInfo != null && appWidgetId >= 0) {
            AndroidView(
                factory = { ctx ->
                    appWidgetHost.createView(ctx, appWidgetId, providerInfo).apply {
                        setAppWidget(appWidgetId, providerInfo)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = stringResource(R.string.home_target_missing),
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textMuted
            )
        }
    }
}
