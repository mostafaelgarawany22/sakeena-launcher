package com.sakeena.launcher

import android.Manifest
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.core.ui.SakinaTheme
import com.sakeena.core.ui.StatusBarContrast
import com.sakeena.launcher.data.GestureActionType
import com.sakeena.launcher.data.GestureBinding
import com.sakeena.launcher.data.SideBoardEdge
import com.sakeena.launcher.iconpacks.IconPackManager
import com.sakeena.launcher.islamic.AdhkarCatalog
import com.sakeena.launcher.notifications.SakinaNotificationListener
import com.sakeena.launcher.phonelink.HonorPhoneHubOverlay
import com.sakeena.launcher.phonelink.PhoneLinkSettingsPane
import com.sakeena.launcher.system.AppCatalog
import com.sakeena.launcher.system.ContactsSearchHelper
import com.sakeena.launcher.ui.LauncherViewModel
import com.sakeena.launcher.ui.desktop.DesktopFolderPopupOverlay
import com.sakeena.launcher.ui.desktop.DesktopWallpaperLayer
import com.sakeena.launcher.ui.desktop.DesktopWorkspace
import com.sakeena.launcher.ui.desktop.FocusScreenOverlay
import com.sakeena.launcher.ui.dock.DesktopTaskbar
import com.sakeena.launcher.ui.drawer.AppDrawerScreen
import com.sakeena.launcher.ui.miniapps.WidgetsBoardOverlay
import com.sakeena.launcher.ui.recents.RecentsCarouselOverlay
import com.sakeena.launcher.ui.search.GlobalSearchOverlay
import com.sakeena.launcher.ui.search.SpotlightAction
import com.sakeena.launcher.ui.settings.ClockStudioSettingsPane
import com.sakeena.launcher.ui.settings.GesturesSettingsPane
import com.sakeena.launcher.ui.settings.IconPacksSettingsPane
import com.sakeena.launcher.ui.settings.SettingsScreen
import com.sakeena.launcher.ui.settings.SettingsSection
import com.sakeena.launcher.ui.spiritual.AdhkarAndPrayerOverlay
import com.sakeena.launcher.ui.spiritual.SpiritualSettingsPane
import com.sakeena.launcher.ui.win11.NovaFloatingTopBar
import com.sakeena.launcher.ui.win11.SideBoardEdgeHandle
import com.sakeena.launcher.ui.win11.SideNovaBoardOverlay
import com.sakeena.launcher.ui.win11.Windows11QuickSettingsFlyout
import com.sakeena.launcher.ui.win11.Windows11StartMenuOverlay
import com.sakeena.launcher.voice.AssistantAction
import com.sakeena.launcher.voice.VoiceAssistantOverlay
import com.sakeena.launcher.voice.VoiceSettingsPane

enum class ActivePanel {
    NONE,
    START_MENU,
    QUICK_SETTINGS,
    WIDGETS_BOARD,
    SIDE_BOARD,
    HONOR_PHONE,
    DRAWER,
    RECENTS,
    SEARCH,
    FOCUS,
    SETTINGS,
    VOICE,
    SPIRITUAL
}

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()
    private lateinit var appWidgetHost: AppWidgetHost
    private var pendingWidgetPage: Int = 0
    private var pendingWidgetId: Int = -1
    private var hardwareKeyHandler: ((KeyEvent) -> Boolean)? = null

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
            if (hardwareKeyHandler?.invoke(event) == true) return true
        }
        return super.dispatchKeyEvent(event)
    }

    @OptIn(ExperimentalFoundationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        appWidgetHost = AppWidgetHost(this, APPWIDGET_HOST_ID)

        setContent {
            val config by viewModel.config.collectAsState()
            val installedApps by viewModel.installedApps.collectAsState()
            val recents by viewModel.recents.collectAsState()
            val isDefaultHome by viewModel.isDefaultHome.collectAsState()
            val badgeCounts by viewModel.badgeCounts.collectAsState()
            val notifications by viewModel.combinedNotifications.collectAsState()
            val phoneLinkState by viewModel.phoneLinkState.collectAsState()
            val phoneLinkError by viewModel.phoneLinkError.collectAsState()
            val mirroredPhoneNotifications by viewModel.mirroredPhoneNotifications.collectAsState()
            val lastPhoneClipboard by viewModel.lastPhoneClipboard.collectAsState()
            val nowTime by viewModel.nowTime.collectAsState()
            val nowPlaying by viewModel.nowPlaying.collectAsState()
            val telemetry by viewModel.telemetry.collectAsState()
            val weather by viewModel.weather.collectAsState()
            val dhikrIndex by viewModel.dhikrIndex.collectAsState()
            val currentDhikr = remember(dhikrIndex) {
                AdhkarCatalog.items[dhikrIndex.coerceIn(0, AdhkarCatalog.items.lastIndex)]
            }
            val iconCacheVersion by viewModel.iconCacheVersion.collectAsState()
            val toastMessage by viewModel.toastMessage.collectAsState()

            var activePanel by remember { mutableStateOf(ActivePanel.NONE) }
            var openFolderId by remember { mutableStateOf<String?>(null) }
            var settingsSection by remember { mutableStateOf(SettingsSection.THEME) }
            var contactsGranted by remember { mutableStateOf(ContactsSearchHelper.hasContactsPermission(this)) }

            // Hardware Bluetooth / Keyboard Cover Shortcuts (Windows 11 tablet mode)
            LaunchedEffect(Unit) {
                hardwareKeyHandler = { event ->
                    when {
                        event.keyCode == KeyEvent.KEYCODE_ESCAPE -> {
                            when {
                                openFolderId != null -> { openFolderId = null; true }
                                activePanel != ActivePanel.NONE -> { activePanel = ActivePanel.NONE; true }
                                else -> false
                            }
                        }
                        event.keyCode == KeyEvent.KEYCODE_META_LEFT || event.keyCode == KeyEvent.KEYCODE_META_RIGHT -> {
                            openFolderId = null
                            activePanel = if (activePanel == ActivePanel.START_MENU) ActivePanel.NONE else ActivePanel.START_MENU
                            true
                        }
                        event.keyCode == KeyEvent.KEYCODE_SEARCH ||
                            (event.keyCode == KeyEvent.KEYCODE_SPACE && (event.isCtrlPressed || event.isAltPressed)) -> {
                            openFolderId = null
                            activePanel = ActivePanel.SEARCH
                            true
                        }
                        event.keyCode == KeyEvent.KEYCODE_TAB && event.isAltPressed -> {
                            openFolderId = null
                            viewModel.refreshAppsAndStatus()
                            activePanel = ActivePanel.RECENTS
                            true
                        }
                        event.keyCode == KeyEvent.KEYCODE_B && event.isCtrlPressed -> {
                            openFolderId = null
                            activePanel = if (activePanel == ActivePanel.SIDE_BOARD) ActivePanel.NONE else ActivePanel.SIDE_BOARD
                            true
                        }
                        event.keyCode == KeyEvent.KEYCODE_F && event.isCtrlPressed -> {
                            openFolderId = null
                            activePanel = ActivePanel.FOCUS
                            true
                        }
                        else -> false
                    }
                }
            }

            val contactsPermLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted -> contactsGranted = granted }

            val micPermLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (!granted) viewModel.showToast(getString(R.string.voice_mic_permission))
            }

            val wallpaperPickerLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.GetContent()
            ) { uri -> uri?.let { viewModel.importWallpaperFromGallery(it) } }

            val exportThemeLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("application/json")
            ) { uri -> uri?.let { viewModel.exportThemeToUri(it) } }

            val importThemeLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri -> uri?.let { viewModel.importThemeFromUri(it) } }

            val exportBackupLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("application/json")
            ) { uri -> uri?.let { viewModel.exportFullBackupToUri(it) } }

            val importBackupLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri -> uri?.let { viewModel.importFullBackupFromUri(it) } }

            val widgetConfigureLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                val id = pendingWidgetId
                if (result.resultCode == RESULT_OK && id >= 0) {
                    val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(id)
                    viewModel.addAndroidWidget(pendingWidgetPage, id, info?.loadLabel(packageManager).orEmpty())
                } else if (id >= 0) {
                    appWidgetHost.deleteAppWidgetId(id)
                }
                pendingWidgetId = -1
            }

            val widgetPickLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                val id = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId) ?: pendingWidgetId
                if (result.resultCode == RESULT_OK && id >= 0) {
                    val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(id)
                    if (info?.configure != null) {
                        pendingWidgetId = id
                        widgetConfigureLauncher.launch(
                            Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
                                component = info.configure
                                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                            }
                        )
                    } else {
                        viewModel.addAndroidWidget(pendingWidgetPage, id, info?.loadLabel(packageManager).orEmpty())
                    }
                } else if (id >= 0) {
                    appWidgetHost.deleteAppWidgetId(id)
                }
            }

            BackHandler(enabled = true) {
                when {
                    openFolderId != null -> openFolderId = null
                    activePanel != ActivePanel.NONE -> activePanel = ActivePanel.NONE
                }
            }

            SakinaTheme(config = config.theme) {
                val tokens = LocalSakinaTokens.current
                val pagerState = rememberPagerState(pageCount = { config.desktopPages.coerceAtLeast(1) })
                val scrollFraction = if (config.desktopPages > 1) {
                    (pagerState.currentPage + pagerState.currentPageOffsetFraction) / (config.desktopPages - 1).toFloat()
                } else 0.5f

                LaunchedEffect(config.theme.statusBarContrast, config.theme.hideStatusBarOnDesktop, tokens.isDark, activePanel) {
                    val controller = WindowCompat.getInsetsController(window, window.decorView)
                    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    val darkIcons = when (config.theme.statusBarContrast) {
                        StatusBarContrast.AUTO -> !tokens.isDark
                        StatusBarContrast.LIGHT_ICONS -> false
                        StatusBarContrast.DARK_ICONS -> true
                    }
                    controller.isAppearanceLightStatusBars = darkIcons
                    val hideNow = config.theme.hideStatusBarOnDesktop && activePanel == ActivePanel.NONE
                    if (hideNow) controller.hide(WindowInsetsCompat.Type.statusBars())
                    else controller.show(WindowInsetsCompat.Type.statusBars())
                }

                val appLookup = remember(installedApps) { installedApps.associateBy { it.packageName } }
                val resolveIcon: (String) -> android.graphics.Bitmap? = remember(
                    config.iconPackPackage,
                    config.perAppIconOverrides,
                    appLookup
                ) {
                    { pkg ->
                        IconPackManager.loadIconForApp(
                            context = this@MainActivity,
                            app = appLookup[pkg],
                            packageName = pkg,
                            activePackPackage = config.iconPackPackage,
                            perAppOverrides = config.perAppIconOverrides
                        )
                    }
                }

                fun launchSystemWidgetPicker(page: Int) {
                    pendingWidgetPage = page
                    pendingWidgetId = appWidgetHost.allocateAppWidgetId()
                    widgetPickLauncher.launch(
                        Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
                            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId)
                        }
                    )
                }

                fun dispatchGesture(binding: GestureBinding) {
                    when (binding.action) {
                        GestureActionType.NONE -> Unit
                        GestureActionType.OPEN_DRAWER -> activePanel = ActivePanel.DRAWER
                        GestureActionType.OPEN_RECENTS -> {
                            viewModel.refreshAppsAndStatus()
                            activePanel = ActivePanel.RECENTS
                        }
                        GestureActionType.OPEN_FOCUS_SCREEN -> activePanel = ActivePanel.FOCUS
                        GestureActionType.OPEN_SEARCH -> activePanel = ActivePanel.SEARCH
                        GestureActionType.OPEN_VOICE_ASSISTANT -> activePanel = ActivePanel.VOICE
                        GestureActionType.EXPAND_NOTIFICATIONS -> AppCatalog.expandNotificationShade(this@MainActivity)
                        GestureActionType.OPEN_SETTINGS -> {
                            settingsSection = SettingsSection.THEME
                            activePanel = ActivePanel.SETTINGS
                        }
                        GestureActionType.LAUNCH_APP -> viewModel.launchAppSafely(binding.targetPackage)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    DesktopWallpaperLayer(config = config.wallpaper, scrollFraction = scrollFraction)

                    if (!config.theme.hideStatusBarOnDesktop) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsTopHeight(WindowInsets.statusBars)
                                .background(tokens.statusBarTint)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (!config.theme.hideStatusBarOnDesktop) Modifier.statusBarsPadding() else Modifier)
                            .navigationBarsPadding()
                    ) {
                        if (!isDefaultHome) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .clip(RoundedCornerShape(tokens.cornerRadius))
                                    .background(tokens.surface)
                                    .border(1.dp, tokens.border, RoundedCornerShape(tokens.cornerRadius))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.home_set_default_banner),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = tokens.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.padding(4.dp))
                                Button(onClick = { AppCatalog.openHomeSettings(this@MainActivity) }) {
                                    Text(stringResource(R.string.home_set_default_cta))
                                }
                            }
                        }

                        if (config.spiritual.showTopAdhkarBanner) {
                            NovaFloatingTopBar(
                                currentDhikr = currentDhikr,
                                spiritual = config.spiritual,
                                nowTime = nowTime,
                                nowPlaying = nowPlaying,
                                onCycleDhikr = viewModel::cycleDhikr,
                                onMusicPrev = viewModel::musicPrevious,
                                onMusicPlayPause = viewModel::musicPlayPause,
                                onMusicNext = viewModel::musicNext,
                                onOpenNovaHub = { activePanel = ActivePanel.SPIRITUAL }
                            )
                        }

                        DesktopWorkspace(
                            config = config,
                            pagerState = pagerState,
                            installedApps = installedApps,
                            badgeCounts = badgeCounts,
                            nowTime = nowTime,
                            nowPlaying = nowPlaying,
                            telemetry = telemetry,
                            weather = weather,
                            currentDhikr = currentDhikr,
                            iconCacheVersion = iconCacheVersion,
                            appWidgetHost = appWidgetHost,
                            iconLoader = resolveIcon,
                            onLaunchApp = viewModel::launchAppSafely,
                            onOpenDesktopFolder = { openFolderId = it },
                            onCreateDesktopFolder = viewModel::createAndAddFolderToDesktop,
                            onAddExistingFolderToDesktop = viewModel::addExistingFolderToDesktop,
                            onToggleLockDesktop = viewModel::toggleLockDesktop,
                            onRefreshWeather = { viewModel.refreshWeather(true) },
                            onMoveItem = viewModel::moveDesktopItem,
                            onResizeItem = viewModel::resizeDesktopItem,
                            onRemoveItem = viewModel::removeDesktopItem,
                            onAddAppShortcut = viewModel::addAppToDesktop,
                            onAddBuiltinWidget = viewModel::addBuiltinWidget,
                            onPickSystemWidget = ::launchSystemWidgetPicker,
                            onAddDesktopPage = viewModel::addDesktopPage,
                            onToggleDockPin = viewModel::toggleDockPin,
                            onOpenAppInfo = { AppCatalog.openAppInfo(this@MainActivity, it) },
                            onOpenIconOverride = {
                                settingsSection = SettingsSection.ICON_PACKS
                                activePanel = ActivePanel.SETTINGS
                            },
                            onSendToPhone = viewModel::sendToPhone,
                            onMusicPrev = viewModel::musicPrevious,
                            onMusicPlayPause = viewModel::musicPlayPause,
                            onMusicNext = viewModel::musicNext,
                            onSaveStickyNote = viewModel::saveStickyNote,
                            onAddQuickTask = viewModel::addQuickTask,
                            onToggleQuickTask = viewModel::toggleQuickTask,
                            onDeleteQuickTask = viewModel::deleteQuickTask,
                            onCycleDhikr = viewModel::cycleDhikr,
                            onOpenSpiritualSheet = { activePanel = ActivePanel.SPIRITUAL },
                            onOpenClockStudio = {
                                settingsSection = SettingsSection.CLOCKS
                                activePanel = ActivePanel.SETTINGS
                            },
                            onOpenWallpaperSettings = {
                                settingsSection = SettingsSection.WALLPAPER
                                activePanel = ActivePanel.SETTINGS
                            },
                            onOpenWidgetsBoard = { activePanel = ActivePanel.WIDGETS_BOARD },
                            onOpenFocusScreen = { activePanel = ActivePanel.FOCUS },
                            onOpenSettings = {
                                settingsSection = SettingsSection.THEME
                                activePanel = ActivePanel.SETTINGS
                            },
                            onGestureSwipeUp = { dispatchGesture(config.gestures.swipeUp) },
                            onGestureSwipeDown = { dispatchGesture(config.gestures.swipeDown) },
                            onGestureTwoFinger = { dispatchGesture(config.gestures.twoFingerSwipe) },
                            onGestureDoubleTap = { dispatchGesture(config.gestures.doubleTap) },
                            onGestureLongPress = { dispatchGesture(config.gestures.longPress) },
                            modifier = Modifier.weight(1f)
                        )

                        DesktopTaskbar(
                            config = config,
                            installedApps = installedApps,
                            runningApps = recents.recentTasks,
                            badgeCounts = badgeCounts,
                            nowTime = nowTime,
                            telemetry = telemetry,
                            weather = weather,
                            iconCacheVersion = iconCacheVersion,
                            iconLoader = resolveIcon,
                            onOpenStartMenu = {
                                activePanel = if (activePanel == ActivePanel.START_MENU) ActivePanel.NONE else ActivePanel.START_MENU
                            },
                            onOpenWidgetsBoard = {
                                activePanel = if (activePanel == ActivePanel.WIDGETS_BOARD) ActivePanel.NONE else ActivePanel.WIDGETS_BOARD
                            },
                            onOpenSearch = { activePanel = ActivePanel.SEARCH },
                            onOpenDrawer = { activePanel = ActivePanel.DRAWER },
                            onOpenRecents = {
                                viewModel.refreshAppsAndStatus()
                                activePanel = ActivePanel.RECENTS
                            },
                            onOpenVoice = { activePanel = ActivePanel.VOICE },
                            onOpenPhoneHub = { activePanel = ActivePanel.HONOR_PHONE },
                            onOpenQuickSettings = {
                                activePanel = if (activePanel == ActivePanel.QUICK_SETTINGS) ActivePanel.NONE else ActivePanel.QUICK_SETTINGS
                            },
                            onOpenFocusScreen = { activePanel = ActivePanel.FOCUS },
                            onLaunchApp = viewModel::launchAppSafely,
                            onToggleDockPin = viewModel::toggleDockPin
                        )
                    }

                    // Side Edge Pull Strip (Right / Left / Hidden configurable)
                    if (activePanel == ActivePanel.NONE && openFolderId == null && config.grid.sideBoardEdge != SideBoardEdge.HIDDEN) {
                        SideBoardEdgeHandle(
                            edge = config.grid.sideBoardEdge,
                            handleAlpha = config.grid.sideBoardHandleAlpha,
                            onOpen = { activePanel = ActivePanel.SIDE_BOARD },
                            modifier = Modifier
                                .align(
                                    if (config.grid.sideBoardEdge == SideBoardEdge.LEFT) {
                                        AbsoluteAlignment.CenterLeft
                                    } else {
                                        AbsoluteAlignment.CenterRight
                                    }
                                )
                                .padding(bottom = 52.dp)
                        )
                    }

                    when (activePanel) {
                        ActivePanel.START_MENU -> Windows11StartMenuOverlay(
                            config = config,
                            installedApps = installedApps,
                            recentApps = recents.recentTasks,
                            badgeCounts = badgeCounts,
                            nowTime = nowTime,
                            weather = weather,
                            iconCacheVersion = iconCacheVersion,
                            iconLoader = resolveIcon,
                            onLaunchApp = viewModel::launchAppSafely,
                            onOpenAllAppsDrawer = { activePanel = ActivePanel.DRAWER },
                            onOpenClockStudio = {
                                settingsSection = SettingsSection.CLOCKS
                                activePanel = ActivePanel.SETTINGS
                            },
                            onOpenNovaHub = { activePanel = ActivePanel.SPIRITUAL },
                            onOpenPhoneHub = { activePanel = ActivePanel.HONOR_PHONE },
                            onOpenSettings = {
                                settingsSection = SettingsSection.THEME
                                activePanel = ActivePanel.SETTINGS
                            },
                            onOpenFocusScreen = { activePanel = ActivePanel.FOCUS },
                            onDismiss = { activePanel = ActivePanel.NONE }
                        )

                        ActivePanel.QUICK_SETTINGS -> Windows11QuickSettingsFlyout(
                            nowPlaying = nowPlaying,
                            telemetry = telemetry,
                            desktopLocked = config.grid.lockDesktop,
                            onMusicPrev = viewModel::musicPrevious,
                            onMusicPlayPause = viewModel::musicPlayPause,
                            onMusicNext = viewModel::musicNext,
                            onVolumeChange = viewModel::setVolumePercent,
                            onToggleLockDesktop = viewModel::toggleLockDesktop,
                            onOpenSideBoard = { activePanel = ActivePanel.SIDE_BOARD },
                            onOpenPhoneHub = { activePanel = ActivePanel.HONOR_PHONE },
                            onOpenNovaHub = { activePanel = ActivePanel.SPIRITUAL },
                            onOpenFocusScreen = { activePanel = ActivePanel.FOCUS },
                            onOpenSettings = {
                                settingsSection = SettingsSection.THEME
                                activePanel = ActivePanel.SETTINGS
                            },
                            onDismiss = { activePanel = ActivePanel.NONE }
                        )

                        ActivePanel.WIDGETS_BOARD -> WidgetsBoardOverlay(
                            onAddBuiltinWidget = { type -> viewModel.addBuiltinWidget(pagerState.currentPage, type) },
                            onPickSystemWidget = { launchSystemWidgetPicker(pagerState.currentPage) },
                            onOpenClockStudio = {
                                settingsSection = SettingsSection.CLOCKS
                                activePanel = ActivePanel.SETTINGS
                            },
                            onDismiss = { activePanel = ActivePanel.NONE }
                        )

                        ActivePanel.HONOR_PHONE -> HonorPhoneHubOverlay(
                            phoneConfig = config.phoneLink,
                            connectionState = phoneLinkState,
                            lastError = phoneLinkError,
                            mirroredNotifications = mirroredPhoneNotifications,
                            lastReceivedClipboard = lastPhoneClipboard,
                            onUpdatePhoneConfig = viewModel::updatePhoneLink,
                            onConnect = viewModel::connectPhoneLink,
                            onDisconnect = viewModel::disconnectPhoneLink,
                            onSendToPhone = viewModel::sendToPhone,
                            onSyncClipboardStub = viewModel::syncClipboardStub,
                            onDismiss = { activePanel = ActivePanel.NONE }
                        )

                        ActivePanel.DRAWER -> AppDrawerScreen(
                            config = config,
                            installedApps = installedApps,
                            badgeCounts = badgeCounts,
                            iconCacheVersion = iconCacheVersion,
                            iconLoader = resolveIcon,
                            onLaunchApp = viewModel::launchAppSafely,
                            onAddToDesktop = { app -> viewModel.addAppToDesktop(pagerState.currentPage, app) },
                            onToggleDockPin = viewModel::toggleDockPin,
                            onToggleHideApp = viewModel::toggleHiddenApp,
                            onCreateFolder = viewModel::createFolder,
                            onDeleteFolder = viewModel::deleteFolder,
                            onToggleAppInFolder = viewModel::toggleAppInFolder,
                            onOpenIconOverride = {
                                settingsSection = SettingsSection.ICON_PACKS
                                activePanel = ActivePanel.SETTINGS
                            },
                            onOpenAppInfo = { AppCatalog.openAppInfo(this@MainActivity, it) },
                            onDismiss = { activePanel = ActivePanel.NONE }
                        )

                        ActivePanel.RECENTS -> {
                            val fallback = remember(installedApps, config.dockPackages) {
                                val pinned = config.dockPackages.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
                                (pinned + installedApps).distinctBy { it.packageName }
                            }
                            RecentsCarouselOverlay(
                                snapshot = recents,
                                fallbackApps = fallback,
                                badgeCounts = badgeCounts,
                                iconCacheVersion = iconCacheVersion,
                                iconLoader = resolveIcon,
                                onLaunchApp = viewModel::launchAppSafely,
                                onOpenAppInfo = { AppCatalog.openAppInfo(this@MainActivity, it) },
                                onGrantUsageAccess = { AppCatalog.openUsageAccessSettings(this@MainActivity) },
                                onDismiss = { activePanel = ActivePanel.NONE }
                            )
                        }

                        ActivePanel.SEARCH -> GlobalSearchOverlay(
                            installedApps = installedApps,
                            contactsPermissionGranted = contactsGranted,
                            iconCacheVersion = iconCacheVersion,
                            iconLoader = resolveIcon,
                            onRequestContactsPermission = { contactsPermLauncher.launch(Manifest.permission.READ_CONTACTS) },
                            onLaunchApp = viewModel::launchAppSafely,
                            onCopyText = viewModel::copyTextWithToast,
                            onExecuteCommand = { cmd ->
                                when (cmd) {
                                    SpotlightAction.OPEN_CLOCK_STUDIO -> {
                                        settingsSection = SettingsSection.CLOCKS
                                        activePanel = ActivePanel.SETTINGS
                                    }
                                    SpotlightAction.OPEN_WALLPAPER -> {
                                        settingsSection = SettingsSection.WALLPAPER
                                        activePanel = ActivePanel.SETTINGS
                                    }
                                    SpotlightAction.OPEN_THEME -> {
                                        settingsSection = SettingsSection.THEME
                                        activePanel = ActivePanel.SETTINGS
                                    }
                                    SpotlightAction.OPEN_SPIRITUAL -> activePanel = ActivePanel.SPIRITUAL
                                    SpotlightAction.OPEN_SIDE_BOARD -> activePanel = ActivePanel.SIDE_BOARD
                                    SpotlightAction.OPEN_WIDGETS_BOARD -> activePanel = ActivePanel.WIDGETS_BOARD
                                    SpotlightAction.OPEN_HONOR_PHONE -> activePanel = ActivePanel.HONOR_PHONE
                                    SpotlightAction.OPEN_FOCUS -> activePanel = ActivePanel.FOCUS
                                    SpotlightAction.TOGGLE_LOCK_DESKTOP -> viewModel.toggleLockDesktop()
                                    SpotlightAction.OPEN_SETTINGS -> {
                                        settingsSection = SettingsSection.THEME
                                        activePanel = ActivePanel.SETTINGS
                                    }
                                }
                            },
                            onDismiss = { activePanel = ActivePanel.NONE }
                        )

                        ActivePanel.FOCUS -> FocusScreenOverlay(
                            nowTime = nowTime,
                            spiritual = config.spiritual,
                            weather = weather,
                            currentDhikr = currentDhikr,
                            notifications = notifications,
                            notificationAccessGranted = SakinaNotificationListener.isEnabled(this@MainActivity),
                            onRefreshWeather = { viewModel.refreshWeather(true) },
                            onCycleDhikr = viewModel::cycleDhikr,
                            onOpenNotificationSettings = { AppCatalog.openNotificationListenerSettings(this@MainActivity) },
                            onReturnToDesktop = { activePanel = ActivePanel.NONE }
                        )

                        ActivePanel.SPIRITUAL -> AdhkarAndPrayerOverlay(
                            spiritual = config.spiritual,
                            nowTime = nowTime,
                            onUpdateSpiritual = viewModel::updateSpiritual,
                            onCopyText = viewModel::copyTextWithToast,
                            onDismiss = { activePanel = ActivePanel.NONE }
                        )

                        ActivePanel.SETTINGS -> SettingsScreen(
                            config = config,
                            installedApps = installedApps,
                            notificationAccessGranted = SakinaNotificationListener.isEnabled(this@MainActivity),
                            initialSection = settingsSection,
                            onApplyTheme = {
                                viewModel.updateTheme(it)
                                viewModel.showToast(getString(R.string.theme_applied_toast))
                            },
                            onExportThemeJson = { exportThemeLauncher.launch("sakina_theme.json") },
                            onImportThemeJson = { importThemeLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            onUpdateGrid = viewModel::updateGrid,
                            onResetWin11Layout = viewModel::applyWin11NovaDefaultLayout,
                            onUpdateWallpaper = viewModel::updateWallpaper,
                            onPickWallpaperImage = { wallpaperPickerLauncher.launch("image/*") },
                            onSetBadgesEnabled = viewModel::setBadgesEnabled,
                            onToggleHiddenApp = viewModel::toggleHiddenApp,
                            onOpenNotificationSettings = { AppCatalog.openNotificationListenerSettings(this@MainActivity) },
                            onOpenDefaultLauncherSettings = { AppCatalog.openHomeSettings(this@MainActivity) },
                            onSaveLocalBackup = viewModel::saveLocalBackup,
                            onRestoreLocalBackup = viewModel::restoreLocalBackup,
                            onExportSafBackup = { exportBackupLauncher.launch("sakina_backup_v4.json") },
                            onImportSafBackup = { importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            clockSettingsContent = {
                                ClockStudioSettingsPane(
                                    clock = config.clock,
                                    nowTime = nowTime,
                                    onUpdateClock = viewModel::updateClock
                                )
                            },
                            spiritualSettingsContent = {
                                SpiritualSettingsPane(
                                    spiritual = config.spiritual,
                                    onUpdateSpiritual = viewModel::updateSpiritual,
                                    onOpenSpiritualSheet = { activePanel = ActivePanel.SPIRITUAL }
                                )
                            },
                            iconPacksContent = {
                                IconPacksSettingsPane(
                                    config = config,
                                    installedApps = installedApps,
                                    onSelectIconPack = viewModel::setIconPack,
                                    onSetPerAppOverride = viewModel::setPerAppIconOverride
                                )
                            },
                            gesturesContent = {
                                GesturesSettingsPane(
                                    gestures = config.gestures,
                                    installedApps = installedApps,
                                    onUpdateGestures = viewModel::updateGestures
                                )
                            },
                            voiceSettingsContent = {
                                VoiceSettingsPane(
                                    voice = config.voice,
                                    longPressOpensVoice = config.gestures.longPress.action == GestureActionType.OPEN_VOICE_ASSISTANT,
                                    onToggleLongPressVoice = { enabled ->
                                        viewModel.updateGestures { g ->
                                            g.copy(
                                                longPress = if (enabled) {
                                                    GestureBinding(GestureActionType.OPEN_VOICE_ASSISTANT)
                                                } else {
                                                    GestureBinding(GestureActionType.NONE)
                                                }
                                            )
                                        }
                                    },
                                    onUpdateVoice = viewModel::updateVoice
                                )
                            },
                            phoneLinkSettingsContent = {
                                PhoneLinkSettingsPane(
                                    phoneConfig = config.phoneLink,
                                    connectionState = phoneLinkState,
                                    lastError = phoneLinkError,
                                    mirroredNotifications = mirroredPhoneNotifications,
                                    lastReceivedClipboard = lastPhoneClipboard,
                                    onUpdatePhoneConfig = viewModel::updatePhoneLink,
                                    onConnect = viewModel::connectPhoneLink,
                                    onDisconnect = viewModel::disconnectPhoneLink,
                                    onSendToPhone = viewModel::sendToPhone,
                                    onSyncClipboardStub = viewModel::syncClipboardStub
                                )
                            },
                            onDismiss = { activePanel = ActivePanel.NONE }
                        )

                        ActivePanel.VOICE -> VoiceAssistantOverlay(
                            voiceConfig = config.voice,
                            installedApps = installedApps,
                            onRequestMicPermission = { micPermLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                            onExecuteAction = { action ->
                                when (action) {
                                    AssistantAction.None -> Unit
                                    is AssistantAction.LaunchApp -> {
                                        activePanel = ActivePanel.NONE
                                        viewModel.launchAppSafely(action.packageName)
                                    }
                                    AssistantAction.OpenFocusScreen -> activePanel = ActivePanel.FOCUS
                                    AssistantAction.OpenDrawer -> activePanel = ActivePanel.DRAWER
                                    AssistantAction.OpenSettings -> {
                                        settingsSection = SettingsSection.THEME
                                        activePanel = ActivePanel.SETTINGS
                                    }
                                    AssistantAction.OpenRecents -> {
                                        viewModel.refreshAppsAndStatus()
                                        activePanel = ActivePanel.RECENTS
                                    }
                                    AssistantAction.OpenSearch -> activePanel = ActivePanel.SEARCH
                                    AssistantAction.OpenSpiritual -> activePanel = ActivePanel.SPIRITUAL
                                }
                            },
                            onDismiss = { activePanel = ActivePanel.NONE }
                        )

                        ActivePanel.SIDE_BOARD,
                        ActivePanel.NONE -> Unit
                    }

                    // Animated Slide-Out Side Nova & Sakina Board (opened via Right or Left edge strip)
                    SideNovaBoardOverlay(
                        visible = activePanel == ActivePanel.SIDE_BOARD,
                        config = config,
                        nowTime = nowTime,
                        telemetry = telemetry,
                        weather = weather,
                        currentDhikr = currentDhikr,
                        onRefreshWeather = { viewModel.refreshWeather(true) },
                        onFlipSideEdge = viewModel::flipSideBoardEdge,
                        onCycleDhikr = viewModel::cycleDhikr,
                        onOpenSpiritualSheet = { activePanel = ActivePanel.SPIRITUAL },
                        onAddQuickTask = viewModel::addQuickTask,
                        onToggleQuickTask = viewModel::toggleQuickTask,
                        onDeleteQuickTask = viewModel::deleteQuickTask,
                        onOpenWidgetsBoard = { activePanel = ActivePanel.WIDGETS_BOARD },
                        onDismiss = { activePanel = ActivePanel.NONE }
                    )

                    // Windows 11 Frosted Desktop Folder Popup Overlay
                    openFolderId?.let { fId ->
                        val activeFolder = config.folders.firstOrNull { it.id == fId }
                        if (activeFolder != null) {
                            DesktopFolderPopupOverlay(
                                folder = activeFolder,
                                installedApps = installedApps,
                                badgeCounts = badgeCounts,
                                badgesEnabled = config.badgesEnabled,
                                iconCacheVersion = iconCacheVersion,
                                iconLoader = resolveIcon,
                                onLaunchApp = viewModel::launchAppSafely,
                                onRenameFolder = viewModel::renameFolder,
                                onToggleAppInFolder = viewModel::toggleAppInFolder,
                                onDismiss = { openFolderId = null }
                            )
                        } else {
                            openFolderId = null
                        }
                    }

                    AnimatedVisibility(
                        visible = toastMessage != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 86.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(tokens.surfaceElevated)
                                .border(1.dp, tokens.accent.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Text(toastMessage.orEmpty(), style = MaterialTheme.typography.bodySmall, color = tokens.textPrimary)
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        runCatching { appWidgetHost.startListening() }
    }

    override fun onStop() {
        super.onStop()
        runCatching { appWidgetHost.stopListening() }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshAppsAndStatus()
    }

    companion object {
        private const val APPWIDGET_HOST_ID = 1024
    }
}
