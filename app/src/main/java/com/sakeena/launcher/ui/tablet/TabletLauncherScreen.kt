package com.sakeena.launcher.ui.tablet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.launcher.data.AppLanguage
import com.sakeena.launcher.data.AppMode
import com.sakeena.launcher.i18n.LocalStrings
import com.sakeena.launcher.islamic.PrayerTimesCalculator
import com.sakeena.launcher.system.SystemIntegration
import com.sakeena.launcher.ui.SakeenaViewModel
import com.sakeena.launcher.ui.components.AppIconTile
import com.sakeena.launcher.ui.components.StatusDot
import com.sakeena.launcher.ui.island.IslandStatusModel
import com.sakeena.launcher.ui.island.LivingIslandBar
import com.sakeena.launcher.ui.theme.LocalSakeenaPalette
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class ActiveOverlay {
    NONE,
    PHONE_HUB,
    FILES_TABLET,
    FILES_PHONE,
    APP_DRAWER,
    SETTINGS
}

@Composable
fun TabletLauncherScreen(
    vm: SakeenaViewModel,
    activeOverlay: ActiveOverlay,
    islandExpanded: Boolean,
    onChangeOverlay: (ActiveOverlay) -> Unit,
    onToggleIsland: () -> Unit,
    onRequestCalendarPermission: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalSakeenaPalette.current
    val strings = LocalStrings.current

    val prefs by vm.preferences.collectAsState()
    val tasks by vm.tasks.collectAsState()
    val notes by vm.notes.collectAsState()
    val customSchedule by vm.customSchedule.collectAsState()
    val calendarEvents by vm.calendarEvents.collectAsState()
    val installedApps by vm.installedApps.collectAsState()
    val nowTime by vm.nowTime.collectAsState()
    val prayerSchedule by vm.prayerSchedule.collectAsState()
    val currentDhikr by vm.currentDhikr.collectAsState()
    val companionMood by vm.companionMood.collectAsState()
    val companionNote by vm.companionNote.collectAsState()
    val pomodoro by vm.pomodoro.collectAsState()
    val phoneState by vm.phoneState.collectAsState()
    val discovered by vm.discoveredBridges.collectAsState()
    val localPath by vm.localFilesPath.collectAsState()
    val localFiles by vm.localFiles.collectAsState()
    val hasFilesAccess by vm.hasFilesAccess.collectAsState()
    val bannerMessage by vm.bannerMessage.collectAsState()

    val isArabic = prefs.language == AppLanguage.AR
    val mergedSchedule = remember(customSchedule, calendarEvents) {
        (calendarEvents + customSchedule).sortedBy { it.startTime }
    }
    val pinnedApps = remember(installedApps, prefs.pinnedPackages) {
        prefs.pinnedPackages.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
    }
    val hijriDate = remember(isArabic) {
        PrayerTimesCalculator.formatHijriDate(LocalDate.now(), arabic = isArabic)
    }
    val clockFmt = remember { DateTimeFormatter.ofPattern("hh:mm") }
    val gregorianFmt = remember(isArabic) {
        DateTimeFormatter.ofPattern("EEE, d MMM", if (isArabic) Locale("ar") else Locale.ENGLISH)
    }

    val pomoLabel = remember(pomodoro, isArabic) {
        val m = pomodoro.remainingSeconds / 60
        val s = pomodoro.remainingSeconds % 60
        val prefix = if (isArabic) "جلسة تركيز" else "Focus"
        "$prefix • ${String.format("%02d:%02d", m, s)}"
    }

    val islandModel = IslandStatusModel(
        currentDhikr = currentDhikr,
        prayerSchedule = prayerSchedule,
        nowTime = nowTime,
        hijriDate = hijriDate,
        companionMood = companionMood,
        companionMessage = companionNote,
        pomodoroActive = pomodoro.isRunning,
        pomodoroLabel = pomoLabel,
        phoneConnected = phoneState.connected,
        phoneName = phoneState.deviceInfo?.model?.ifBlank { prefs.pairedPhone.deviceName } ?: prefs.pairedPhone.deviceName,
        phoneBattery = phoneState.deviceInfo?.batteryPercent ?: 0,
        phoneCharging = phoneState.deviceInfo?.isCharging ?: false,
        phoneNotificationCount = phoneState.notifications.size,
        mediaPlayingTitle = "",
        wellness = prefs.wellness
    )

    val rootBackgroundModifier = if (prefs.useSystemWallpaper) {
        Modifier
            .fillMaxSize()
            .background(palette.bgTop.copy(alpha = 0.58f))
    } else {
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom))
            )
    }

    Box(modifier = rootBackgroundModifier) {
        // Subtle ambient calm glow orb top-center
        if (!prefs.useSystemWallpaper) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(palette.bgGlow, Color.Transparent),
                            radius = 720f
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // === TOP BAR + LIVING ISLAND ===
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 760.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Clock & Hijri/Gregorian Date
                        Column(modifier = Modifier.padding(top = 4.dp)) {
                            Text(
                                text = nowTime.format(clockFmt),
                                style = MaterialTheme.typography.displaySmall,
                                color = palette.textPrimary,
                                fontSize = 30.sp
                            )
                            Text(
                                text = "${LocalDate.now().format(gregorianFmt)} • $hijriDate",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }

                        // Center Living Island (Nova-inspired)
                        LivingIslandBar(
                            status = islandModel,
                            language = prefs.language,
                            expanded = islandExpanded,
                            onToggleExpanded = onToggleIsland,
                            onNextDhikr = vm::nextDhikr,
                            onIncrementTasbih = vm::incrementTasbih,
                            onResetTasbih = vm::resetTasbih,
                            onDrinkWater = vm::drinkWater,
                            onToggleEyeRest = vm::toggleEyeRest,
                            onTabletMediaAction = { SystemIntegration.dispatchTabletMedia(context, it) },
                            onPhoneMediaAction = vm::sendPhoneMedia,
                            onOpenPhoneHub = { onChangeOverlay(ActiveOverlay.PHONE_HUB) }
                        )

                        // Quick Utility Icons (Search, Theme Cycle, Settings)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            TopCircleAction(Icons.Rounded.Search, strings.searchEverything) {
                                onChangeOverlay(ActiveOverlay.APP_DRAWER)
                            }
                            TopCircleAction(Icons.Rounded.Palette, strings.themeSection) {
                                vm.cycleTheme()
                            }
                            TopCircleAction(Icons.Rounded.Settings, strings.settingsTitle) {
                                onChangeOverlay(ActiveOverlay.SETTINGS)
                            }
                        }
                    }
                } else {
                    // Compact / Portrait top layout
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(nowTime.format(clockFmt), style = MaterialTheme.typography.headlineMedium, color = palette.textPrimary)
                                Text(hijriDate, style = MaterialTheme.typography.labelSmall, color = palette.gold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TopCircleAction(Icons.Rounded.Search, strings.searchEverything) { onChangeOverlay(ActiveOverlay.APP_DRAWER) }
                                TopCircleAction(Icons.Rounded.Palette, strings.themeSection) { vm.cycleTheme() }
                                TopCircleAction(Icons.Rounded.Settings, strings.settingsTitle) { onChangeOverlay(ActiveOverlay.SETTINGS) }
                            }
                        }
                        LivingIslandBar(
                            status = islandModel,
                            language = prefs.language,
                            expanded = islandExpanded,
                            onToggleExpanded = onToggleIsland,
                            onNextDhikr = vm::nextDhikr,
                            onIncrementTasbih = vm::incrementTasbih,
                            onResetTasbih = vm::resetTasbih,
                            onDrinkWater = vm::drinkWater,
                            onToggleEyeRest = vm::toggleEyeRest,
                            onTabletMediaAction = { SystemIntegration.dispatchTabletMedia(context, it) },
                            onPhoneMediaAction = vm::sendPhoneMedia,
                            onOpenPhoneHub = { onChangeOverlay(ActiveOverlay.PHONE_HUB) }
                        )
                    }
                }
            }

            // === MAIN PRODUCTIVITY BENTO WORKSPACE ===
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val twoColumns = maxWidth >= 780.dp
                if (twoColumns) {
                    // Ideal 2x2 Bento Grid for Honor Pad X9 11.5" 2K Landscape
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            QuickPhoneHubCard(
                                phoneState = phoneState,
                                phoneName = prefs.pairedPhone.deviceName,
                                onOpenFullHub = { onChangeOverlay(ActiveOverlay.PHONE_HUB) },
                                onPullClipboard = vm::pullClipboardFromPhone,
                                onPushClipboard = { vm.pushClipboardToPhone(null) },
                                onRingPhone = vm::ringPhone,
                                onOpenPhoneFiles = { onChangeOverlay(ActiveOverlay.FILES_PHONE) },
                                onOpenHonorConnect = { SystemIntegration.openHonorConnectShortcut(context) },
                                onCopyOtp = {
                                    vm.copyToTabletClipboard(it)
                                    vm.showBanner("${strings.copiedToast}: $it")
                                },
                                modifier = Modifier.weight(1f)
                            )

                            FocusAndTasksCard(
                                pomodoro = pomodoro,
                                tasks = tasks,
                                onSelectPhase = vm::selectPomodoroPhase,
                                onTogglePomodoro = vm::togglePomodoro,
                                onResetPomodoro = vm::resetPomodoro,
                                onAddTask = { vm.addTask(it) },
                                onToggleTask = vm::toggleTask,
                                onDeleteTask = vm::deleteTask,
                                onClearCompleted = vm::clearCompletedTasks,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            UnifiedFilesCard(
                                localFiles = localFiles,
                                phoneFiles = phoneState.remoteFiles,
                                phoneConnected = phoneState.connected,
                                hasLocalFilesAccess = hasFilesAccess,
                                onSelectLocalShortcut = vm::loadLocalFiles,
                                onSelectPhoneShortcut = vm::loadPhoneFiles,
                                onOpenLocalFile = { SystemIntegration.openLocalFile(context, File(it.path)) },
                                onSendLocalToPhone = vm::sendLocalFileToPhone,
                                onDownloadPhoneFile = { vm.downloadAndOpenPhoneFile(it, true) },
                                onGrantFilesAccess = { SystemIntegration.openAllFilesAccessSettings(context) },
                                onOpenFullExplorer = { openPhone ->
                                    onChangeOverlay(if (openPhone) ActiveOverlay.FILES_PHONE else ActiveOverlay.FILES_TABLET)
                                },
                                modifier = Modifier.weight(1f)
                            )

                            NotesAndScheduleCard(
                                notes = notes,
                                schedule = mergedSchedule,
                                phoneConnected = phoneState.connected,
                                onAddNote = vm::addNote,
                                onDeleteNote = vm::deleteNote,
                                onTogglePinNote = vm::togglePinNote,
                                onSendNoteToPhone = { text ->
                                    if (phoneState.connected) vm.pushClipboardToPhone(text)
                                    else {
                                        vm.copyToTabletClipboard(text)
                                        vm.showBanner(strings.copiedToast)
                                    }
                                },
                                onAddSchedule = vm::addScheduleBlock,
                                onDeleteSchedule = vm::deleteScheduleBlock,
                                onRequestCalendarPermission = onRequestCalendarPermission,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    // Clean vertical Bento stack for Portrait orientation
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuickPhoneHubCard(
                            phoneState = phoneState,
                            phoneName = prefs.pairedPhone.deviceName,
                            onOpenFullHub = { onChangeOverlay(ActiveOverlay.PHONE_HUB) },
                            onPullClipboard = vm::pullClipboardFromPhone,
                            onPushClipboard = { vm.pushClipboardToPhone(null) },
                            onRingPhone = vm::ringPhone,
                            onOpenPhoneFiles = { onChangeOverlay(ActiveOverlay.FILES_PHONE) },
                            onOpenHonorConnect = { SystemIntegration.openHonorConnectShortcut(context) },
                            onCopyOtp = {
                                vm.copyToTabletClipboard(it)
                                vm.showBanner("${strings.copiedToast}: $it")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        FocusAndTasksCard(
                            pomodoro = pomodoro,
                            tasks = tasks,
                            onSelectPhase = vm::selectPomodoroPhase,
                            onTogglePomodoro = vm::togglePomodoro,
                            onResetPomodoro = vm::resetPomodoro,
                            onAddTask = { vm.addTask(it) },
                            onToggleTask = vm::toggleTask,
                            onDeleteTask = vm::deleteTask,
                            onClearCompleted = vm::clearCompletedTasks,
                            modifier = Modifier.fillMaxWidth()
                        )
                        UnifiedFilesCard(
                            localFiles = localFiles,
                            phoneFiles = phoneState.remoteFiles,
                            phoneConnected = phoneState.connected,
                            hasLocalFilesAccess = hasFilesAccess,
                            onSelectLocalShortcut = vm::loadLocalFiles,
                            onSelectPhoneShortcut = vm::loadPhoneFiles,
                            onOpenLocalFile = { SystemIntegration.openLocalFile(context, File(it.path)) },
                            onSendLocalToPhone = vm::sendLocalFileToPhone,
                            onDownloadPhoneFile = { vm.downloadAndOpenPhoneFile(it, true) },
                            onGrantFilesAccess = { SystemIntegration.openAllFilesAccessSettings(context) },
                            onOpenFullExplorer = { openPhone ->
                                onChangeOverlay(if (openPhone) ActiveOverlay.FILES_PHONE else ActiveOverlay.FILES_TABLET)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        NotesAndScheduleCard(
                            notes = notes,
                            schedule = mergedSchedule,
                            phoneConnected = phoneState.connected,
                            onAddNote = vm::addNote,
                            onDeleteNote = vm::deleteNote,
                            onTogglePinNote = vm::togglePinNote,
                            onSendNoteToPhone = { text ->
                                if (phoneState.connected) vm.pushClipboardToPhone(text)
                                else {
                                    vm.copyToTabletClipboard(text)
                                    vm.showBanner(strings.copiedToast)
                                }
                            },
                            onAddSchedule = vm::addScheduleBlock,
                            onDeleteSchedule = vm::deleteScheduleBlock,
                            onRequestCalendarPermission = onRequestCalendarPermission,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // === FLOATING GLASS DOCK ===
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(palette.dockBg)
                        .border(1.dp, palette.cardBorder, RoundedCornerShape(24.dp))
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DockUtilityButton(
                        icon = Icons.Rounded.Apps,
                        label = strings.allApps,
                        tint = palette.accent,
                        onClick = { onChangeOverlay(ActiveOverlay.APP_DRAWER) }
                    )
                    DockUtilityButton(
                        icon = Icons.Rounded.Folder,
                        label = strings.unifiedFilesTitle.substringBefore(" "),
                        tint = palette.gold,
                        onClick = { onChangeOverlay(ActiveOverlay.FILES_TABLET) }
                    )

                    if (pinnedApps.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(34.dp)
                                .background(palette.cardBorder)
                        )
                        pinnedApps.forEach { app ->
                            AppIconTile(
                                label = app.label,
                                packageName = app.packageName,
                                iconSize = 44.dp,
                                showLabel = false,
                                onClick = { SystemIntegration.launchApp(context, app.packageName) },
                                onLongClick = { vm.togglePinApp(app.packageName) }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(34.dp)
                                .background(palette.cardBorder)
                        )
                    }

                    // Honor 60 Dock Shortcut with live dot
                    Box(contentAlignment = Alignment.TopEnd) {
                        DockUtilityButton(
                            icon = Icons.Rounded.Smartphone,
                            label = "Honor 60",
                            tint = if (phoneState.connected) palette.success else palette.textSecondary,
                            onClick = { onChangeOverlay(ActiveOverlay.PHONE_HUB) }
                        )
                        StatusDot(active = phoneState.connected, modifier = Modifier.padding(4.dp))
                    }
                }
            }
        }

        // === TOAST / BANNER ===
        AnimatedVisibility(
            visible = bannerMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 96.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.islandBg)
                    .border(1.dp, palette.accent.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = bannerMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // === MODAL OVERLAYS ===
        when (activeOverlay) {
            ActiveOverlay.PHONE_HUB -> PhoneHubOverlay(
                phoneState = phoneState,
                discovered = discovered,
                savedHost = prefs.pairedPhone.host,
                savedPort = prefs.pairedPhone.port,
                savedPin = prefs.pairedPhone.pin,
                onConnect = { h, p, pin -> vm.connectToPhone(h, p, pin) },
                onDisconnect = vm::disconnectPhone,
                onRefresh = vm::refreshPhoneDetails,
                onDismissNotification = vm::dismissPhoneNotification,
                onCopyText = {
                    vm.copyToTabletClipboard(it)
                    vm.showBanner("${strings.copiedToast}: $it")
                },
                onPullClipboard = vm::pullClipboardFromPhone,
                onPushClipboard = vm::pushClipboardToPhone,
                onLaunchPhoneApp = vm::launchPhoneApp,
                onOpenUrlOnPhone = vm::openUrlOnPhone,
                onRingPhone = vm::ringPhone,
                onOpenHonorConnect = { SystemIntegration.openHonorConnectShortcut(context) },
                onOpenPhoneFiles = { onChangeOverlay(ActiveOverlay.FILES_PHONE) },
                onDismiss = { onChangeOverlay(ActiveOverlay.NONE) }
            )

            ActiveOverlay.FILES_TABLET, ActiveOverlay.FILES_PHONE -> FullFileExplorerOverlay(
                initialPhoneTab = activeOverlay == ActiveOverlay.FILES_PHONE,
                localPath = localPath,
                localFiles = localFiles,
                phonePath = phoneState.remoteFilesPath,
                phoneParentPath = phoneState.remoteParentPath,
                phoneFiles = phoneState.remoteFiles,
                phoneConnected = phoneState.connected,
                hasLocalFilesAccess = hasFilesAccess,
                onNavigateLocal = vm::loadLocalFiles,
                onNavigatePhone = vm::loadPhoneFiles,
                onOpenLocalFile = { SystemIntegration.openLocalFile(context, File(it.path)) },
                onSendLocalToPhone = vm::sendLocalFileToPhone,
                onDownloadPhoneFile = vm::downloadAndOpenPhoneFile,
                onGrantFilesAccess = { SystemIntegration.openAllFilesAccessSettings(context) },
                onDismiss = { onChangeOverlay(ActiveOverlay.NONE) }
            )

            ActiveOverlay.APP_DRAWER -> AppDrawerOverlay(
                apps = installedApps,
                pinnedPackages = prefs.pinnedPackages,
                tasks = tasks,
                notes = notes,
                onLaunchApp = { SystemIntegration.launchApp(context, it) },
                onTogglePin = vm::togglePinApp,
                onOpenAppInfo = { SystemIntegration.openAppInfo(context, it) },
                onDismiss = { onChangeOverlay(ActiveOverlay.NONE) }
            )

            ActiveOverlay.SETTINGS -> SettingsOverlay(
                prefs = prefs,
                onSelectTheme = vm::setTheme,
                onSelectLanguage = vm::setLanguage,
                onSelectCity = vm::setCity,
                onToggleWallpaper = vm::setUseSystemWallpaper,
                onSelectDhikrInterval = vm::setDhikrIntervalMinutes,
                onOpenDefaultLauncher = { SystemIntegration.openDefaultLauncherSettings(context) },
                onSwitchToPhoneBridge = { vm.selectDeviceMode(AppMode.PHONE_BRIDGE) },
                onDismiss = { onChangeOverlay(ActiveOverlay.NONE) }
            )

            ActiveOverlay.NONE -> Unit
        }
    }
}

@Composable
private fun TopCircleAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(palette.cardBg)
            .border(1.dp, palette.cardBorder, CircleShape)
    ) {
        Icon(icon, description, tint = palette.textPrimary, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun DockUtilityButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    val palette = LocalSakeenaPalette.current
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(tint.copy(alpha = 0.16f))
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(15.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(23.dp))
    }
}
