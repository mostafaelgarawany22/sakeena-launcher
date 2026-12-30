package com.sakeena.launcher.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sakeena.core.ui.ThemeConfig
import com.sakeena.core.ui.ThemeJsonCodec
import com.sakeena.launcher.R
import com.sakeena.launcher.data.AppFolder
import com.sakeena.launcher.data.ConfigStore
import com.sakeena.launcher.data.DesktopItem
import com.sakeena.launcher.data.DesktopItemType
import com.sakeena.launcher.data.GestureBinding
import com.sakeena.launcher.data.GestureConfig
import com.sakeena.launcher.data.GridConfig
import com.sakeena.launcher.data.IconOverrideEntry
import com.sakeena.launcher.data.LauncherConfig
import com.sakeena.launcher.data.PhoneLinkConfig
import com.sakeena.launcher.data.SpiritualConfig
import com.sakeena.launcher.data.VoiceConfig
import com.sakeena.launcher.data.WallpaperConfig
import com.sakeena.launcher.islamic.AdhkarCatalog
import com.sakeena.launcher.notifications.ActiveNotificationItem
import com.sakeena.launcher.notifications.SakinaNotificationListener
import com.sakeena.launcher.phonelink.PhoneLinkClient
import com.sakeena.launcher.phonelink.PhoneLinkState
import com.sakeena.launcher.system.AppCatalog
import com.sakeena.launcher.system.InstalledAppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.util.UUID

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val store = ConfigStore(application)

    val config: StateFlow<LauncherConfig> = store.configFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        LauncherConfig()
    )

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _recents = MutableStateFlow(com.sakeena.launcher.system.RecentsSnapshot(false, emptyList()))
    val recents: StateFlow<com.sakeena.launcher.system.RecentsSnapshot> = _recents.asStateFlow()

    private val _isDefaultHome = MutableStateFlow(AppCatalog.isDefaultLauncher(application))
    val isDefaultHome: StateFlow<Boolean> = _isDefaultHome.asStateFlow()

    private val _nowTime = MutableStateFlow(LocalTime.now())
    val nowTime: StateFlow<LocalTime> = _nowTime.asStateFlow()

    private val _dhikrIndex = MutableStateFlow(0)
    val dhikrIndex: StateFlow<Int> = _dhikrIndex.asStateFlow()

    private val _iconCacheVersion = MutableStateFlow(0)
    val iconCacheVersion: StateFlow<Int> = _iconCacheVersion.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val badgeCounts: StateFlow<Map<String, Int>> = SakinaNotificationListener.badgeCounts
    val tabletNotifications: StateFlow<List<ActiveNotificationItem>> = SakinaNotificationListener.notifications

    val phoneLinkState: StateFlow<PhoneLinkState> = PhoneLinkClient.state
    val phoneLinkError: StateFlow<String?> = PhoneLinkClient.lastError
    val mirroredPhoneNotifications: StateFlow<List<ActiveNotificationItem>> = PhoneLinkClient.mirroredNotifications
    val lastPhoneClipboard: StateFlow<String?> = PhoneLinkClient.lastReceivedClipboard

    val combinedNotifications: StateFlow<List<ActiveNotificationItem>> = combine(
        SakinaNotificationListener.notifications,
        PhoneLinkClient.mirroredNotifications,
        config
    ) { tablet, phone, cfg ->
        val merged = if (cfg.phoneLink.enabled) tablet + phone else tablet
        merged.sortedByDescending { it.postTime }.take(50)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        refreshAppsAndStatus()
        viewModelScope.launch {
            while (isActive) {
                _nowTime.value = LocalTime.now()
                delay(1000)
            }
        }
        viewModelScope.launch {
            while (isActive) {
                delay(180_000L)
                cycleDhikr()
            }
        }
    }

    fun cycleDhikr() {
        val size = AdhkarCatalog.items.size
        if (size > 0) {
            _dhikrIndex.value = (_dhikrIndex.value + 1) % size
        }
    }

    fun refreshAppsAndStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val apps = AppCatalog.queryInstalledApps(ctx)
            _installedApps.value = apps
            _recents.value = com.sakeena.launcher.system.UsageRecentsProvider.queryRecents(ctx, apps)
            _isDefaultHome.value = AppCatalog.isDefaultLauncher(ctx)

            val cfg = config.value
            if (!cfg.desktopSeeded && apps.isNotEmpty()) {
                val seededItems = mutableListOf<DesktopItem>(
                    DesktopItem(
                        id = "w_clock",
                        type = DesktopItemType.BUILTIN_CLOCK,
                        page = 0,
                        col = 0,
                        row = 0,
                        spanX = 2,
                        spanY = 1,
                        label = ctx.getString(R.string.widget_clock_title)
                    ),
                    DesktopItem(
                        id = "w_adhkar",
                        type = DesktopItemType.BUILTIN_ADHKAR,
                        page = 0,
                        col = 2,
                        row = 0,
                        spanX = 2,
                        spanY = 1,
                        label = ctx.getString(R.string.widget_adhkar_title)
                    ),
                    DesktopItem(
                        id = "w_prayer",
                        type = DesktopItemType.BUILTIN_PRAYER,
                        page = 0,
                        col = 4.coerceAtMost((cfg.grid.desktopCols - 2).coerceAtLeast(0)),
                        row = 0,
                        spanX = 2,
                        spanY = 1,
                        label = ctx.getString(R.string.widget_prayer_title)
                    )
                )
                apps.take(cfg.grid.desktopCols * 2).forEachIndexed { idx, app ->
                    val col = idx % cfg.grid.desktopCols
                    val row = 1 + (idx / cfg.grid.desktopCols)
                    if (row < cfg.grid.desktopRows) {
                        seededItems.add(
                            DesktopItem(
                                id = UUID.randomUUID().toString(),
                                type = DesktopItemType.APP_SHORTCUT,
                                page = 0,
                                col = col,
                                row = row,
                                spanX = 1,
                                spanY = 1,
                                packageName = app.packageName,
                                label = app.label
                            )
                        )
                    }
                }
                val initialDock = apps.take(cfg.grid.dockMaxIcons).map { it.packageName }
                store.update {
                    it.copy(
                        desktopSeeded = true,
                        desktopItems = seededItems,
                        dockPackages = it.dockPackages.ifEmpty { initialDock }
                    )
                }
            }
        }
    }

    fun launchAppSafely(packageName: String) {
        val ctx = getApplication<Application>()
        if (!AppCatalog.launchApp(ctx, packageName)) {
            showToast(ctx.getString(R.string.home_target_missing))
        }
    }

    // === Desktop Item Operations ===
    fun moveDesktopItem(itemId: String, page: Int, col: Int, row: Int) {
        viewModelScope.launch {
            store.update { cfg ->
                val maxCols = cfg.grid.desktopCols
                val maxRows = cfg.grid.desktopRows
                cfg.copy(
                    desktopItems = cfg.desktopItems.map { item ->
                        if (item.id == itemId) {
                            item.copy(
                                page = page.coerceIn(0, cfg.desktopPages - 1),
                                col = col.coerceIn(0, (maxCols - item.spanX).coerceAtLeast(0)),
                                row = row.coerceIn(0, (maxRows - item.spanY).coerceAtLeast(0))
                            )
                        } else item
                    }
                )
            }
        }
    }

    fun resizeDesktopItem(itemId: String, spanX: Int, spanY: Int) {
        viewModelScope.launch {
            store.update { cfg ->
                val maxCols = cfg.grid.desktopCols
                val maxRows = cfg.grid.desktopRows
                cfg.copy(
                    desktopItems = cfg.desktopItems.map { item ->
                        if (item.id == itemId) {
                            val sx = spanX.coerceIn(1, maxCols)
                            val sy = spanY.coerceIn(1, maxRows)
                            item.copy(
                                spanX = sx,
                                spanY = sy,
                                col = item.col.coerceIn(0, (maxCols - sx).coerceAtLeast(0)),
                                row = item.row.coerceIn(0, (maxRows - sy).coerceAtLeast(0))
                            )
                        } else item
                    }
                )
            }
        }
    }

    fun removeDesktopItem(itemId: String) {
        viewModelScope.launch {
            store.update { cfg ->
                cfg.copy(desktopItems = cfg.desktopItems.filterNot { it.id == itemId })
            }
        }
    }

    fun addAppToDesktop(page: Int, app: InstalledAppInfo) {
        viewModelScope.launch {
            store.update { cfg ->
                val (c, r) = findFirstFreeCell(cfg, page, 1, 1)
                cfg.copy(
                    desktopItems = cfg.desktopItems + DesktopItem(
                        id = UUID.randomUUID().toString(),
                        type = DesktopItemType.APP_SHORTCUT,
                        page = page,
                        col = c,
                        row = r,
                        spanX = 1,
                        spanY = 1,
                        packageName = app.packageName,
                        label = app.label
                    )
                )
            }
        }
    }

    fun addBuiltinWidget(page: Int, type: DesktopItemType) {
        val ctx = getApplication<Application>()
        val label = when (type) {
            DesktopItemType.BUILTIN_CLOCK -> ctx.getString(R.string.widget_clock_title)
            DesktopItemType.BUILTIN_FOCUS -> ctx.getString(R.string.focus_screen_title)
            DesktopItemType.BUILTIN_WEATHER -> ctx.getString(R.string.widget_weather_title)
            DesktopItemType.BUILTIN_ADHKAR -> ctx.getString(R.string.widget_adhkar_title)
            DesktopItemType.BUILTIN_PRAYER -> ctx.getString(R.string.widget_prayer_title)
            else -> ""
        }
        viewModelScope.launch {
            store.update { cfg ->
                val spanX = 2.coerceAtMost(cfg.grid.desktopCols)
                val (c, r) = findFirstFreeCell(cfg, page, spanX, 1)
                cfg.copy(
                    desktopItems = cfg.desktopItems + DesktopItem(
                        id = UUID.randomUUID().toString(),
                        type = type,
                        page = page,
                        col = c,
                        row = r,
                        spanX = spanX,
                        spanY = 1,
                        label = label
                    )
                )
            }
        }
    }

    fun addAndroidWidget(page: Int, appWidgetId: Int, label: String) {
        viewModelScope.launch {
            store.update { cfg ->
                val spanX = 2.coerceAtMost(cfg.grid.desktopCols)
                val spanY = 2.coerceAtMost(cfg.grid.desktopRows)
                val (c, r) = findFirstFreeCell(cfg, page, spanX, spanY)
                cfg.copy(
                    desktopItems = cfg.desktopItems + DesktopItem(
                        id = UUID.randomUUID().toString(),
                        type = DesktopItemType.ANDROID_WIDGET,
                        page = page,
                        col = c,
                        row = r,
                        spanX = spanX,
                        spanY = spanY,
                        label = label,
                        appWidgetId = appWidgetId
                    )
                )
            }
        }
    }

    fun addDesktopPage() {
        viewModelScope.launch {
            store.update { it.copy(desktopPages = (it.desktopPages + 1).coerceAtMost(7)) }
        }
    }

    private fun findFirstFreeCell(cfg: LauncherConfig, page: Int, spanX: Int, spanY: Int): Pair<Int, Int> {
        val cols = cfg.grid.desktopCols
        val rows = cfg.grid.desktopRows
        val occupied = Array(rows) { BooleanArray(cols) }
        cfg.desktopItems.filter { it.page == page }.forEach { item ->
            for (r in item.row until (item.row + item.spanY).coerceAtMost(rows)) {
                for (c in item.col until (item.col + item.spanX).coerceAtMost(cols)) {
                    if (r in 0 until rows && c in 0 until cols) occupied[r][c] = true
                }
            }
        }
        for (r in 0..(rows - spanY).coerceAtLeast(0)) {
            for (c in 0..(cols - spanX).coerceAtLeast(0)) {
                var free = true
                for (dr in 0 until spanY) {
                    for (dc in 0 until spanX) {
                        if (occupied[r + dr][c + dc]) free = false
                    }
                }
                if (free) return c to r
            }
        }
        return 0 to 0
    }

    // === Dock, Folders, Hidden Apps ===
    fun toggleDockPin(packageName: String) {
        viewModelScope.launch {
            store.update { cfg ->
                val list = cfg.dockPackages.toMutableList()
                if (list.contains(packageName)) list.remove(packageName) else list.add(packageName)
                cfg.copy(dockPackages = list.take(cfg.grid.dockMaxIcons))
            }
        }
    }

    fun createFolder(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            store.update { cfg ->
                cfg.copy(folders = cfg.folders + AppFolder(UUID.randomUUID().toString(), clean))
            }
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            store.update { cfg ->
                cfg.copy(folders = cfg.folders.filterNot { it.id == folderId })
            }
        }
    }

    fun toggleAppInFolder(folderId: String, packageName: String) {
        viewModelScope.launch {
            store.update { cfg ->
                cfg.copy(
                    folders = cfg.folders.map { f ->
                        if (f.id == folderId) {
                            val next = if (f.packages.contains(packageName)) {
                                f.packages - packageName
                            } else {
                                f.packages + packageName
                            }
                            f.copy(packages = next)
                        } else f
                    }
                )
            }
        }
    }

    fun toggleHiddenApp(packageName: String) {
        viewModelScope.launch {
            store.update { cfg ->
                val next = if (cfg.hiddenPackages.contains(packageName)) {
                    cfg.hiddenPackages - packageName
                } else {
                    cfg.hiddenPackages + packageName
                }
                cfg.copy(hiddenPackages = next)
            }
        }
    }

    // === Settings Updaters ===
    fun updateTheme(theme: ThemeConfig) {
        viewModelScope.launch { store.update { it.copy(theme = theme) } }
    }

    fun updateGrid(transform: (GridConfig) -> GridConfig) {
        viewModelScope.launch { store.update { it.copy(grid = transform(it.grid)) } }
    }

    fun updateWallpaper(transform: (WallpaperConfig) -> WallpaperConfig) {
        viewModelScope.launch { store.update { it.copy(wallpaper = transform(it.wallpaper)) } }
    }

    fun importWallpaperFromGallery(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val path = AppCatalog.importWallpaperUri(ctx, uri)
            if (path != null) {
                store.update {
                    it.copy(wallpaper = it.wallpaper.copy(customImagePath = path, useSystemWallpaper = false))
                }
                showToast(ctx.getString(R.string.wallpaper_updated_toast))
            }
        }
    }

    fun setIconPack(packPackage: String) {
        viewModelScope.launch {
            AppCatalog.clearIconCache()
            store.update { it.copy(iconPackPackage = packPackage) }
            _iconCacheVersion.value++
        }
    }

    fun setPerAppIconOverride(appPackage: String, entry: IconOverrideEntry?) {
        viewModelScope.launch {
            AppCatalog.clearIconCache()
            store.update { cfg ->
                val next = cfg.perAppIconOverrides.toMutableMap()
                if (entry == null) next.remove(appPackage) else next[appPackage] = entry
                cfg.copy(perAppIconOverrides = next)
            }
            _iconCacheVersion.value++
        }
    }

    fun updateGestures(transform: (GestureConfig) -> GestureConfig) {
        viewModelScope.launch { store.update { it.copy(gestures = transform(it.gestures)) } }
    }

    fun setBadgesEnabled(enabled: Boolean) {
        viewModelScope.launch { store.update { it.copy(badgesEnabled = enabled) } }
    }

    fun updateVoice(transform: (VoiceConfig) -> VoiceConfig) {
        viewModelScope.launch { store.update { it.copy(voice = transform(it.voice)) } }
    }

    fun updatePhoneLink(transform: (PhoneLinkConfig) -> PhoneLinkConfig) {
        viewModelScope.launch {
            store.update { cur ->
                val next = transform(cur.phoneLink)
                if (!next.enabled) PhoneLinkClient.disconnect()
                cur.copy(phoneLink = next)
            }
        }
    }

    fun connectPhoneLink() {
        val cfg = config.value.phoneLink
        if (!cfg.enabled) return
        PhoneLinkClient.connect(cfg.wsUrl, cfg.pairingToken)
    }

    fun disconnectPhoneLink() {
        PhoneLinkClient.disconnect()
    }

    fun sendToPhone(text: String) {
        val ctx = getApplication<Application>()
        if (!config.value.phoneLink.enabled) {
            showToast(ctx.getString(R.string.phone_not_connected_toast))
            return
        }
        val ok = PhoneLinkClient.sendShare(text)
        showToast(
            ctx.getString(if (ok) R.string.phone_sent_toast else R.string.phone_not_connected_toast)
        )
    }

    fun syncClipboardStub() {
        val ctx = getApplication<Application>()
        val clip = readClipboard()
        if (clip.isBlank()) {
            showToast(ctx.getString(R.string.phone_clipboard_empty_toast))
            return
        }
        val sent = PhoneLinkClient.sendClipboardStub(clip)
        showToast(
            ctx.getString(if (sent) R.string.phone_clipboard_stub_msg else R.string.phone_not_connected_toast)
        )
    }

    fun updateSpiritual(transform: (SpiritualConfig) -> SpiritualConfig) {
        viewModelScope.launch { store.update { it.copy(spiritual = transform(it.spiritual)) } }
    }

    fun copyTextWithToast(text: String) {
        writeClipboard(text)
        showToast(getApplication<Application>().getString(R.string.spiritual_copied_toast))
    }

    // === Theme & Full Backup JSON ===
    fun exportThemeToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            runCatching {
                val raw = ThemeJsonCodec.encode(config.value.theme)
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(raw.toByteArray()) }
            }.onSuccess {
                showToast(ctx.getString(R.string.theme_exported_toast))
            }.onFailure {
                showToast(ctx.getString(R.string.backup_failed_toast))
            }
        }
    }

    fun importThemeFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val raw = runCatching {
                ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (raw.isNullOrBlank()) {
                showToast(ctx.getString(R.string.theme_import_failed))
                return@launch
            }
            ThemeJsonCodec.decode(raw).onSuccess { theme ->
                store.update { it.copy(theme = theme) }
                showToast(ctx.getString(R.string.theme_imported_toast))
            }.onFailure {
                showToast(ctx.getString(R.string.theme_import_failed))
            }
        }
    }

    fun saveLocalBackup() {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            store.saveLocalBackup()
                .onSuccess { showToast(ctx.getString(R.string.backup_saved_toast)) }
                .onFailure { showToast(ctx.getString(R.string.backup_failed_toast)) }
        }
    }

    fun restoreLocalBackup() {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            store.restoreLocalBackup()
                .onSuccess {
                    AppCatalog.clearIconCache()
                    _iconCacheVersion.value++
                    showToast(ctx.getString(R.string.backup_restored_toast))
                }
                .onFailure { showToast(ctx.getString(R.string.backup_failed_toast)) }
        }
    }

    fun exportFullBackupToUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            runCatching {
                val raw = store.exportJson()
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(raw.toByteArray()) }
            }.onSuccess {
                showToast(ctx.getString(R.string.backup_saved_toast))
            }.onFailure {
                showToast(ctx.getString(R.string.backup_failed_toast))
            }
        }
    }

    fun importFullBackupFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val raw = runCatching {
                ctx.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (raw.isNullOrBlank()) {
                showToast(ctx.getString(R.string.backup_failed_toast))
                return@launch
            }
            store.importJson(raw).onSuccess {
                AppCatalog.clearIconCache()
                _iconCacheVersion.value++
                showToast(ctx.getString(R.string.backup_restored_toast))
            }.onFailure {
                showToast(ctx.getString(R.string.backup_failed_toast))
            }
        }
    }

    fun readClipboard(): String {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        return cm.primaryClip?.getItemAt(0)?.coerceToText(getApplication())?.toString().orEmpty()
    }

    fun writeClipboard(text: String) {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Sakina", text))
    }

    fun showToast(message: String) {
        _toastMessage.value = message
        viewModelScope.launch {
            delay(2800)
            if (_toastMessage.value == message) _toastMessage.value = null
        }
    }
}
