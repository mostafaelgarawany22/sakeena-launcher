package com.sakeena.launcher.ui

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sakeena.launcher.bridge.BridgeClient
import com.sakeena.launcher.bridge.BridgeConstants
import com.sakeena.launcher.bridge.DiscoveredBridge
import com.sakeena.launcher.bridge.NsdDiscoveryManager
import com.sakeena.launcher.bridge.PhoneBridgeService
import com.sakeena.launcher.bridge.PhoneDeviceInfo
import com.sakeena.launcher.bridge.PhoneNotificationDto
import com.sakeena.launcher.bridge.RemoteAppItem
import com.sakeena.launcher.bridge.RemoteFileItem
import com.sakeena.launcher.data.AppLanguage
import com.sakeena.launcher.data.AppMode
import com.sakeena.launcher.data.LauncherPreferences
import com.sakeena.launcher.data.PairedPhoneConfig
import com.sakeena.launcher.data.QuickNote
import com.sakeena.launcher.data.SakeenaRepository
import com.sakeena.launcher.data.ScheduleBlock
import com.sakeena.launcher.data.TaskItem
import com.sakeena.launcher.data.TaskPriority
import com.sakeena.launcher.data.ThemePreset
import com.sakeena.launcher.islamic.AdhkarCatalog
import com.sakeena.launcher.islamic.DailyPrayerSchedule
import com.sakeena.launcher.islamic.DhikrItem
import com.sakeena.launcher.islamic.PrayerTimesCalculator
import com.sakeena.launcher.system.InstalledApp
import com.sakeena.launcher.system.SystemIntegration
import com.sakeena.launcher.ui.island.CompanionMood
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

enum class PomodoroPhase(val minutes: Int) {
    FOCUS(25),
    SHORT_BREAK(5),
    LONG_BREAK(15)
}

data class PomodoroUiState(
    val phase: PomodoroPhase = PomodoroPhase.FOCUS,
    val remainingSeconds: Int = PomodoroPhase.FOCUS.minutes * 60,
    val totalSeconds: Int = PomodoroPhase.FOCUS.minutes * 60,
    val isRunning: Boolean = false
)

data class PhoneBridgeClientState(
    val connected: Boolean = false,
    val connecting: Boolean = false,
    val error: String? = null,
    val deviceInfo: PhoneDeviceInfo? = null,
    val notifications: List<PhoneNotificationDto> = emptyList(),
    val phoneApps: List<RemoteAppItem> = emptyList(),
    val lastSyncedClipboard: String = "",
    val remoteFilesPath: String = "@downloads",
    val remoteParentPath: String? = null,
    val remoteFiles: List<RemoteFileItem> = emptyList(),
    val loadingRemoteFiles: Boolean = false
)

class SakeenaViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SakeenaRepository(application)
    private val bridgeClient = BridgeClient()
    private val nsdDiscovery = NsdDiscoveryManager(application)

    val preferences: StateFlow<LauncherPreferences> = repo.preferencesFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        LauncherPreferences()
    )

    val tasks: StateFlow<List<TaskItem>> = repo.tasksFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        emptyList()
    )

    val notes: StateFlow<List<QuickNote>> = repo.notesFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        emptyList()
    )

    val customSchedule: StateFlow<List<ScheduleBlock>> = repo.scheduleFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        emptyList()
    )

    private val _calendarEvents = MutableStateFlow<List<ScheduleBlock>>(emptyList())
    val calendarEvents: StateFlow<List<ScheduleBlock>> = _calendarEvents.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _nowTime = MutableStateFlow(LocalTime.now())
    val nowTime: StateFlow<LocalTime> = _nowTime.asStateFlow()

    private val _prayerSchedule = MutableStateFlow(
        PrayerTimesCalculator.calculate(PrayerTimesCalculator.cityById("cairo"))
    )
    val prayerSchedule: StateFlow<DailyPrayerSchedule> = _prayerSchedule.asStateFlow()

    private val _currentDhikrIndex = MutableStateFlow(0)
    val currentDhikr: StateFlow<DhikrItem> = MutableStateFlow(AdhkarCatalog.items.first()).also { flow ->
        viewModelScope.launch {
            _currentDhikrIndex.collectLatest { idx ->
                flow.value = AdhkarCatalog.items[idx % AdhkarCatalog.items.size]
            }
        }
    }

    private val _companionMood = MutableStateFlow(CompanionMood.CALM)
    val companionMood: StateFlow<CompanionMood> = _companionMood.asStateFlow()

    private val _companionNote = MutableStateFlow("")
    val companionNote: StateFlow<String> = _companionNote.asStateFlow()

    private val _pomodoro = MutableStateFlow(PomodoroUiState())
    val pomodoro: StateFlow<PomodoroUiState> = _pomodoro.asStateFlow()

    private val _phoneState = MutableStateFlow(PhoneBridgeClientState())
    val phoneState: StateFlow<PhoneBridgeClientState> = _phoneState.asStateFlow()

    val discoveredBridges: StateFlow<List<DiscoveredBridge>> = nsdDiscovery.discovered

    private val _localFilesPath = MutableStateFlow("@downloads")
    val localFilesPath: StateFlow<String> = _localFilesPath.asStateFlow()

    private val _localFiles = MutableStateFlow<List<RemoteFileItem>>(emptyList())
    val localFiles: StateFlow<List<RemoteFileItem>> = _localFiles.asStateFlow()

    private val _hasFilesAccess = MutableStateFlow(SystemIntegration.hasAllFilesAccess())
    val hasFilesAccess: StateFlow<Boolean> = _hasFilesAccess.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private var pomodoroJob: Job? = null
    private var bridgePollingJob: Job? = null

    init {
        refreshSystemData()
        startClockAndDhikrTicker()
        observePreferences()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferences.collectLatest { prefs ->
                val city = PrayerTimesCalculator.cityById(prefs.cityId)
                _prayerSchedule.value = PrayerTimesCalculator.calculate(city, LocalDate.now())
                refreshCompanionGreeting(prefs.language)

                if (prefs.appMode == AppMode.TABLET_LAUNCHER) {
                    nsdDiscovery.startDiscovery()
                    val cfg = prefs.pairedPhone
                    if (cfg.autoConnect && cfg.host.isNotBlank() && cfg.pin.isNotBlank() && !_phoneState.value.connected) {
                        connectToPhone(cfg.host, cfg.port, cfg.pin, saveConfig = false)
                    }
                } else {
                    nsdDiscovery.stopDiscovery()
                }
            }
        }
    }

    private fun startClockAndDhikrTicker() {
        viewModelScope.launch {
            var tickSeconds = 0
            while (isActive) {
                _nowTime.value = LocalTime.now()
                val intervalSec = (preferences.value.wellness.dhikrIntervalMinutes.coerceAtLeast(1)) * 60
                if (tickSeconds > 0 && tickSeconds % intervalSec == 0) {
                    nextDhikr()
                }
                // Gentle 20-minute eye rest & hydration companion check
                if (tickSeconds > 0 && tickSeconds % (20 * 60) == 0 && preferences.value.wellness.eyeRestEnabled) {
                    _companionMood.value = CompanionMood.EYE_REST
                    _companionNote.value = if (preferences.value.language == AppLanguage.AR) {
                        "حان وقت راحة عينيك ٢٠ ثانية — انظر لنقطة بعيدة واشرب رشفة ماء"
                    } else {
                        "20-20-20 Eye Break — look away for 20 seconds and sip some water"
                    }
                }
                delay(1000)
                tickSeconds++
            }
        }
    }

    fun refreshSystemData() {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val apps = SystemIntegration.queryInstalledApps(ctx)
            _installedApps.value = apps
            _hasFilesAccess.value = SystemIntegration.hasAllFilesAccess()
            _calendarEvents.value = SystemIntegration.readTodayCalendarEvents(ctx)
            loadLocalFiles(_localFilesPath.value)

            // Seed default pinned dock apps once if empty
            if (preferences.value.pinnedPackages.isEmpty() && apps.isNotEmpty()) {
                val preferred = listOf("chrome", "browser", "notes", "keep", "files", "youtube", "calendar", "settings")
                val picked = preferred.mapNotNull { hint ->
                    apps.firstOrNull { it.packageName.lowercase().contains(hint) }?.packageName
                }.distinct().take(5).ifEmpty { apps.take(5).map { it.packageName } }
                repo.updatePreferences { it.copy(pinnedPackages = picked) }
            }
        }
    }

    fun selectDeviceMode(mode: AppMode) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            SystemIntegration.setTabletHomeAliasEnabled(ctx, mode == AppMode.TABLET_LAUNCHER)
            if (mode == AppMode.TABLET_LAUNCHER) {
                PhoneBridgeService.stop(ctx)
            }
            repo.updatePreferences { it.copy(modeConfigured = true, appMode = mode) }
        }
    }

    fun setTheme(preset: ThemePreset) {
        viewModelScope.launch {
            repo.updatePreferences { it.copy(theme = preset) }
        }
    }

    fun cycleTheme() {
        val values = ThemePreset.entries
        val next = values[(values.indexOf(preferences.value.theme) + 1) % values.size]
        setTheme(next)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repo.updatePreferences { it.copy(language = language) }
        }
    }

    fun setCity(cityId: String) {
        viewModelScope.launch {
            repo.updatePreferences { it.copy(cityId = cityId) }
        }
    }

    fun setUseSystemWallpaper(enabled: Boolean) {
        viewModelScope.launch {
            repo.updatePreferences { it.copy(useSystemWallpaper = enabled) }
        }
    }

    fun setDhikrIntervalMinutes(minutes: Int) {
        viewModelScope.launch {
            repo.updatePreferences {
                it.copy(wellness = it.wellness.copy(dhikrIntervalMinutes = minutes.coerceIn(1, 30)))
            }
        }
    }

    fun togglePinApp(packageName: String) {
        viewModelScope.launch {
            repo.updatePreferences { prefs ->
                val list = prefs.pinnedPackages.toMutableList()
                if (list.contains(packageName)) list.remove(packageName) else list.add(0, packageName)
                prefs.copy(pinnedPackages = list.take(8))
            }
        }
    }

    // === Living Island & Wellness ===
    fun nextDhikr() {
        _currentDhikrIndex.value = (_currentDhikrIndex.value + 1) % AdhkarCatalog.items.size
    }

    fun incrementTasbih() {
        viewModelScope.launch {
            repo.updatePreferences {
                it.copy(wellness = it.wellness.copy(tasbihCount = it.wellness.tasbihCount + 1))
            }
        }
    }

    fun resetTasbih() {
        viewModelScope.launch {
            repo.updatePreferences {
                it.copy(wellness = it.wellness.copy(tasbihCount = 0))
            }
        }
    }

    fun drinkWater() {
        viewModelScope.launch {
            repo.updatePreferences {
                val next = (it.wellness.waterCups + 1).coerceAtMost(it.wellness.waterGoal)
                it.copy(wellness = it.wellness.copy(waterCups = next))
            }
            _companionMood.value = CompanionMood.HYDRATE
            _companionNote.value = if (preferences.value.language == AppLanguage.AR) {
                "بالهناء والشفاء! حافظ على ترطيبك طوال اليوم"
            } else {
                "Nice! Staying hydrated keeps your mind sharp"
            }
        }
    }

    fun toggleEyeRest(enabled: Boolean) {
        viewModelScope.launch {
            repo.updatePreferences {
                it.copy(wellness = it.wellness.copy(eyeRestEnabled = enabled))
            }
        }
    }

    private fun refreshCompanionGreeting(language: AppLanguage) {
        val hour = LocalTime.now().hour
        _companionNote.value = if (language == AppLanguage.AR) {
            when (hour) {
                in 5..11 -> "صباح السكينة والبركة — لنبدأ يومنا بتركيز هادئ"
                in 12..16 -> "وقت الإنجاز — خطوة هادئة واحدة تصنع فرقًا كبيرًا"
                in 17..20 -> "مساء الخير — راجع مهامك وخذ نفسًا عميقًا"
                else -> "هدوء الليل مثالي للتأمل وترتيب أفكار الغد"
            }
        } else {
            when (hour) {
                in 5..11 -> "Peaceful morning — let's start with calm focus"
                in 12..16 -> "Steady afternoon flow — one clear step at a time"
                in 17..20 -> "Calm evening — wrap up gently and recharge"
                else -> "Quiet night — perfect for light reading and planning"
            }
        }
    }

    // === Pomodoro Focus Timer ===
    fun selectPomodoroPhase(phase: PomodoroPhase) {
        pomodoroJob?.cancel()
        _pomodoro.value = PomodoroUiState(
            phase = phase,
            remainingSeconds = phase.minutes * 60,
            totalSeconds = phase.minutes * 60,
            isRunning = false
        )
        _companionMood.value = CompanionMood.CALM
    }

    fun togglePomodoro() {
        val current = _pomodoro.value
        if (current.isRunning) {
            pomodoroJob?.cancel()
            _pomodoro.value = current.copy(isRunning = false)
            _companionMood.value = CompanionMood.CALM
        } else {
            _pomodoro.value = current.copy(isRunning = true)
            _companionMood.value = CompanionMood.FOCUSING
            pomodoroJob?.cancel()
            pomodoroJob = viewModelScope.launch {
                while (isActive && _pomodoro.value.remainingSeconds > 0) {
                    delay(1000)
                    val next = _pomodoro.value.remainingSeconds - 1
                    _pomodoro.value = _pomodoro.value.copy(remainingSeconds = next)
                }
                if (_pomodoro.value.remainingSeconds <= 0) {
                    _pomodoro.value = _pomodoro.value.copy(isRunning = false)
                    if (_pomodoro.value.phase == PomodoroPhase.FOCUS) {
                        repo.updatePreferences {
                            it.copy(wellness = it.wellness.copy(focusSessionsToday = it.wellness.focusSessionsToday + 1))
                        }
                    }
                    celebrate(
                        if (preferences.value.language == AppLanguage.AR) "أحسنت! أتممت جلسة التركيز بنجاح"
                        else "Well done! Focus session completed"
                    )
                }
            }
        }
    }

    fun resetPomodoro() {
        selectPomodoroPhase(_pomodoro.value.phase)
    }

    private fun celebrate(message: String) {
        _companionMood.value = CompanionMood.CELEBRATING
        _companionNote.value = message
        showBanner(message)
        viewModelScope.launch {
            delay(6000)
            if (_companionMood.value == CompanionMood.CELEBRATING) {
                _companionMood.value = CompanionMood.CALM
            }
        }
    }

    // === Tasks ===
    fun addTask(title: String, priority: TaskPriority = TaskPriority.NORMAL) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val updated = listOf(TaskItem(UUID.randomUUID().toString(), clean, false, priority)) + tasks.value
            repo.saveTasks(updated)
        }
    }

    fun toggleTask(id: String) {
        viewModelScope.launch {
            var completedNow = false
            val updated = tasks.value.map {
                if (it.id == id) {
                    if (!it.done) completedNow = true
                    it.copy(done = !it.done)
                } else it
            }
            repo.saveTasks(updated)
            if (completedNow) {
                celebrate(
                    if (preferences.value.language == AppLanguage.AR) "إنجاز رائع! خطوة جديدة للأمام"
                    else "Great job! Task checked off"
                )
            }
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch {
            repo.saveTasks(tasks.value.filterNot { it.id == id })
        }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch {
            repo.saveTasks(tasks.value.filterNot { it.done })
        }
    }

    // === Notes ===
    fun addNote(title: String, body: String) {
        val cleanBody = body.trim()
        val cleanTitle = title.trim().ifBlank { cleanBody.take(28) }
        if (cleanTitle.isBlank()) return
        viewModelScope.launch {
            val note = QuickNote(UUID.randomUUID().toString(), cleanTitle, cleanBody)
            repo.saveNotes(listOf(note) + notes.value)
        }
    }

    fun deleteNote(id: String) {
        viewModelScope.launch {
            repo.saveNotes(notes.value.filterNot { it.id == id })
        }
    }

    fun togglePinNote(id: String) {
        viewModelScope.launch {
            val updated = notes.value.map { if (it.id == id) it.copy(pinned = !it.pinned) else it }
                .sortedByDescending { it.pinned }
            repo.saveNotes(updated)
        }
    }

    // === Schedule ===
    fun addScheduleBlock(title: String, startTime: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val block = ScheduleBlock(
                id = UUID.randomUUID().toString(),
                title = clean,
                startTime = startTime.trim().ifBlank { "12:00" }
            )
            val updated = (customSchedule.value + block).sortedBy { it.startTime }
            repo.saveSchedule(updated)
        }
    }

    fun deleteScheduleBlock(id: String) {
        viewModelScope.launch {
            repo.saveSchedule(customSchedule.value.filterNot { it.id == id })
        }
    }

    // === Local File Explorer ===
    fun loadLocalFiles(path: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _hasFilesAccess.value = SystemIntegration.hasAllFilesAccess()
            val (resolved, items) = SystemIntegration.listLocalFiles(path)
            _localFilesPath.value = resolved
            _localFiles.value = items
        }
    }

    // === Honor 60 Bridge Client ===
    fun connectToPhone(host: String, port: Int = BridgeConstants.DEFAULT_PORT, pin: String, saveConfig: Boolean = true) {
        val cleanHost = host.trim()
        val cleanPin = pin.trim()
        if (cleanHost.isBlank() || cleanPin.isBlank()) return

        viewModelScope.launch {
            _phoneState.value = _phoneState.value.copy(connecting = true, error = null)
            val infoRes = bridgeClient.fetchInfo(cleanHost, port, cleanPin)
            infoRes.onSuccess { info ->
                if (saveConfig) {
                    repo.updatePreferences {
                        it.copy(
                            pairedPhone = PairedPhoneConfig(
                                host = cleanHost,
                                port = port,
                                pin = cleanPin,
                                deviceName = info.model.ifBlank { "Honor 60" },
                                autoConnect = true
                            )
                        )
                    }
                }
                _phoneState.value = _phoneState.value.copy(
                    connected = true,
                    connecting = false,
                    error = null,
                    deviceInfo = info
                )
                refreshPhoneDetails()
                loadPhoneFiles("@downloads")
                startBridgePolling()
            }.onFailure { err ->
                _phoneState.value = _phoneState.value.copy(
                    connected = false,
                    connecting = false,
                    error = err.message ?: "Connection failed"
                )
            }
        }
    }

    fun disconnectPhone() {
        bridgePollingJob?.cancel()
        _phoneState.value = PhoneBridgeClientState()
        viewModelScope.launch {
            repo.updatePreferences {
                it.copy(pairedPhone = it.pairedPhone.copy(autoConnect = false))
            }
        }
    }

    private fun startBridgePolling() {
        bridgePollingJob?.cancel()
        bridgePollingJob = viewModelScope.launch {
            while (isActive && _phoneState.value.connected) {
                delay(6500)
                refreshPhoneDetails()
            }
        }
    }

    fun refreshPhoneDetails() {
        val cfg = preferences.value.pairedPhone
        if (cfg.host.isBlank() || cfg.pin.isBlank()) return
        viewModelScope.launch {
            val infoRes = bridgeClient.fetchInfo(cfg.host, cfg.port, cfg.pin)
            if (infoRes.isSuccess) {
                val notifs = bridgeClient.fetchNotifications(cfg.host, cfg.port, cfg.pin).getOrDefault(emptyList())
                val apps = if (_phoneState.value.phoneApps.isEmpty()) {
                    bridgeClient.fetchApps(cfg.host, cfg.port, cfg.pin).getOrDefault(emptyList())
                } else _phoneState.value.phoneApps
                _phoneState.value = _phoneState.value.copy(
                    connected = true,
                    deviceInfo = infoRes.getOrNull(),
                    notifications = notifs,
                    phoneApps = apps,
                    error = null
                )
            } else {
                _phoneState.value = _phoneState.value.copy(connected = false)
            }
        }
    }

    fun loadPhoneFiles(path: String) {
        val cfg = preferences.value.pairedPhone
        if (!_phoneState.value.connected || cfg.host.isBlank()) return
        viewModelScope.launch {
            _phoneState.value = _phoneState.value.copy(loadingRemoteFiles = true)
            bridgeClient.listFiles(cfg.host, cfg.port, cfg.pin, path).onSuccess { resp ->
                _phoneState.value = _phoneState.value.copy(
                    remoteFilesPath = resp.currentPath,
                    remoteParentPath = resp.parentPath,
                    remoteFiles = resp.items,
                    loadingRemoteFiles = false
                )
            }.onFailure {
                _phoneState.value = _phoneState.value.copy(loadingRemoteFiles = false)
            }
        }
    }

    fun downloadAndOpenPhoneFile(item: RemoteFileItem, openAfter: Boolean = true) {
        val cfg = preferences.value.pairedPhone
        if (!_phoneState.value.connected) return
        viewModelScope.launch {
            val outDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "SakeenaBridge"
            )
            val target = File(outDir, item.name)
            showBanner("↓ ${item.name}…")
            bridgeClient.downloadFile(cfg.host, cfg.port, cfg.pin, item.path, target)
                .onSuccess { file ->
                    showBanner(
                        if (preferences.value.language == AppLanguage.AR) "تم حفظ ${file.name} في التحميلات"
                        else "Saved ${file.name} to Downloads"
                    )
                    if (openAfter) {
                        SystemIntegration.openLocalFile(getApplication(), file)
                    }
                }
                .onFailure {
                    showBanner("Error: ${it.message}")
                }
        }
    }

    fun sendLocalFileToPhone(item: RemoteFileItem) {
        val cfg = preferences.value.pairedPhone
        if (!_phoneState.value.connected) {
            showBanner(
                if (preferences.value.language == AppLanguage.AR) "اتصل بتليفون Honor 60 أولاً"
                else "Connect Honor 60 first"
            )
            return
        }
        val file = File(item.path)
        if (!file.exists() || !file.isFile) return
        viewModelScope.launch {
            showBanner("↑ ${file.name}…")
            bridgeClient.uploadFile(cfg.host, cfg.port, cfg.pin, file).onSuccess { ok ->
                if (ok) {
                    showBanner(
                        if (preferences.value.language == AppLanguage.AR) "تم إرسال ${file.name} إلى Honor 60"
                        else "Sent ${file.name} to Honor 60"
                    )
                }
            }
        }
    }

    fun pullClipboardFromPhone() {
        val cfg = preferences.value.pairedPhone
        if (!_phoneState.value.connected) return
        viewModelScope.launch {
            bridgeClient.pullClipboard(cfg.host, cfg.port, cfg.pin).onSuccess { payload ->
                if (payload.text.isNotBlank()) {
                    copyToTabletClipboard(payload.text)
                    _phoneState.value = _phoneState.value.copy(lastSyncedClipboard = payload.text)
                    showBanner(
                        if (preferences.value.language == AppLanguage.AR) "تم جلب النص من Honor 60 للحافظة"
                        else "Copied from Honor 60 clipboard"
                    )
                }
            }
        }
    }

    fun pushClipboardToPhone(customText: String? = null) {
        val cfg = preferences.value.pairedPhone
        if (!_phoneState.value.connected) return
        val text = customText ?: readTabletClipboard()
        if (text.isBlank()) return
        viewModelScope.launch {
            bridgeClient.pushClipboard(cfg.host, cfg.port, cfg.pin, text).onSuccess {
                _phoneState.value = _phoneState.value.copy(lastSyncedClipboard = text)
                showBanner(
                    if (preferences.value.language == AppLanguage.AR) "تم إرسال النص لحافظة Honor 60"
                    else "Sent text to Honor 60 clipboard"
                )
            }
        }
    }

    fun dismissPhoneNotification(key: String) {
        val cfg = preferences.value.pairedPhone
        if (!_phoneState.value.connected) return
        viewModelScope.launch {
            bridgeClient.dismissNotification(cfg.host, cfg.port, cfg.pin, key)
            refreshPhoneDetails()
        }
    }

    fun launchPhoneApp(packageName: String) {
        val cfg = preferences.value.pairedPhone
        if (!_phoneState.value.connected) return
        viewModelScope.launch {
            bridgeClient.launchApp(cfg.host, cfg.port, cfg.pin, packageName).onSuccess {
                showBanner(
                    if (preferences.value.language == AppLanguage.AR) "تم فتح التطبيق على Honor 60"
                    else "Launched app on Honor 60"
                )
            }
        }
    }

    fun openUrlOnPhone(url: String) {
        val cfg = preferences.value.pairedPhone
        if (!_phoneState.value.connected || url.isBlank()) return
        viewModelScope.launch {
            bridgeClient.openUrl(cfg.host, cfg.port, cfg.pin, url.trim()).onSuccess {
                showBanner(
                    if (preferences.value.language == AppLanguage.AR) "تم فتح الرابط على Honor 60"
                    else "Opened URL on Honor 60"
                )
            }
        }
    }

    fun ringPhone() {
        val cfg = preferences.value.pairedPhone
        if (!_phoneState.value.connected) return
        viewModelScope.launch {
            bridgeClient.ringPhone(cfg.host, cfg.port, cfg.pin).onSuccess {
                showBanner(
                    if (preferences.value.language == AppLanguage.AR) "جارٍ رنين Honor 60…"
                    else "Ringing Honor 60…"
                )
            }
        }
    }

    fun sendPhoneMedia(cmd: String) {
        val cfg = preferences.value.pairedPhone
        if (!_phoneState.value.connected) return
        viewModelScope.launch {
            bridgeClient.sendMediaCommand(cfg.host, cfg.port, cfg.pin, cmd)
        }
    }

    fun copyToTabletClipboard(text: String) {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Sakeena", text))
    }

    fun readTabletClipboard(): String {
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        return cm.primaryClip?.getItemAt(0)?.coerceToText(getApplication())?.toString().orEmpty()
    }

    fun showBanner(msg: String) {
        _bannerMessage.value = msg
        viewModelScope.launch {
            delay(3200)
            if (_bannerMessage.value == msg) _bannerMessage.value = null
        }
    }

    override fun onCleared() {
        nsdDiscovery.stopDiscovery()
        super.onCleared()
    }
}
