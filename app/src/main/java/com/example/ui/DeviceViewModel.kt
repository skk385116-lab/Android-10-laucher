package com.example.ui

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DevicePreferencesRepository
import com.example.model.AlarmItem
import com.example.model.Android10Specs
import com.example.model.CallRecord
import com.example.model.ChatMessage
import com.example.model.ContactItem
import com.example.model.CustomInstalledApp
import com.example.model.MessageThread
import com.example.model.NavigationMode
import com.example.model.NoteItem
import com.example.model.NotificationItem
import com.example.model.SettingsRoute
import com.example.model.VirtualApkCatalog
import com.example.model.VirtualApkPackage
import com.example.model.VirtualApp
import com.example.model.VirtualFileItem
import com.example.model.WallpaperOption
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class DeviceUiState(
  // System shell state
  val isLocked: Boolean = true,
  val isRebooting: Boolean = false,
  val isPoweredOff: Boolean = false,
  val showPowerMenu: Boolean = false,
  val isQuickSettingsOpen: Boolean = false,
  val isQuickSettingsExpanded: Boolean = false,
  val isAppDrawerOpen: Boolean = false,
  val isRecentsOpen: Boolean = false,
  val drawerSearchQuery: String = "",
  val activeApp: VirtualApp? = null,
  val recentApps: List<VirtualApp> = listOf(VirtualApp.SETTINGS, VirtualApp.MESSAGES, VirtualApp.CALCULATOR),
  val toastMessage: String? = null,
  // Clock & Status
  val statusTime: String = "9:10",
  val lockDate: String = "Tue, Dec 8",
  val batteryLevel: Int = 87,
  val isCharging: Boolean = true,
  // Persisted OS Preferences
  val darkTheme: Boolean = false,
  val navigationMode: NavigationMode = NavigationMode.GESTURE,
  val wallpaper: WallpaperOption = WallpaperOption.PIXEL_DARK_WAVE,
  val brightness: Float = 0.95f,
  val wifiEnabled: Boolean = true,
  val hasHostInternet: Boolean = true,
  val bluetoothEnabled: Boolean = true,
  val dndEnabled: Boolean = false,
  val batterySaver: Boolean = false,
  val flashlightOn: Boolean = false,
  val autoRotate: Boolean = true,
  val airplaneMode: Boolean = false,
  val deviceName: String = Android10Specs.HARDWARE_MODEL,
  val developerOptionsUnlocked: Boolean = true,
  // Developer options toggles
  val smallestWidthDp: Int = 411,
  val animationScale: String = "1x",
  val showLayoutBounds: Boolean = false,
  val showTouches: Boolean = false,
  val usbDebugging: Boolean = true,
  val forceAllowAppsOnExternal: Boolean = false,
  val forceActivitiesResizable: Boolean = false,
  val enableFreeformWindows: Boolean = false,
  val forceDesktopMode: Boolean = false,
  val isFreeformMaximized: Boolean = false,
  // Settings navigation & Easter Egg
  val settingsRoute: SettingsRoute = SettingsRoute.HOME,
  val settingsSearchQuery: String = "",
  val mediaVolume: Float = 0.7f,
  val ringVolume: Float = 0.8f,
  val alarmVolume: Float = 0.85f,
  val androidVersionTapCount: Int = 0,
  val buildNumberTapCount: Int = 0,
  // Notifications
  val notifications: List<NotificationItem> = defaultNotifications(),
  // Phone app
  val dialInput: String = "",
  val activeCallName: String? = null,
  val activeCallNumber: String? = null,
  val activeCallSeconds: Int = 0,
  val isCallMuted: Boolean = false,
  val isSpeakerOn: Boolean = false,
  val contacts: List<ContactItem> = defaultContacts(),
  val callHistory: List<CallRecord> = defaultCallHistory(),
  // Messages app
  val messageThreads: List<MessageThread> = defaultMessageThreads(),
  val selectedThreadId: String? = null,
  // Calculator app
  val calcExpression: String = "",
  val calcResult: String = "0",
  // Clock app
  val alarms: List<AlarmItem> = defaultAlarms(),
  val stopwatchRunning: Boolean = false,
  val stopwatchMillis: Long = 0L,
  val stopwatchLaps: List<Long> = emptyList(),
  val timerDurationSeconds: Int = 300,
  val timerRemainingSeconds: Int = 300,
  val timerRunning: Boolean = false,
  // Notes app
  val notes: List<NoteItem> = defaultNotes(),
  // Files app
  val virtualFiles: List<VirtualFileItem> = defaultVirtualFiles(),
  val selectedFolder: String = "All",
  // Chrome & Package Installer
  val chromeTabIndex: Int = 0,
  val chromeCurrentUrl: String = "chrome://newtab",
  val chromeUrlInput: String = "chrome://newtab",
  val chromeHistory: List<String> = listOf("chrome://newtab"),
  val chromeForwardStack: List<String> = emptyList(),
  val installedApps: Set<VirtualApp> = VirtualApp.entries.filter { it.isPreinstalled }.toSet(),
  val customApkPackages: List<VirtualApkPackage> = emptyList(),
  val customInstalledApps: List<CustomInstalledApp> = emptyList(),
  val activeCustomApp: CustomInstalledApp? = null,
  val chromeUnknownSourcesAllowed: Boolean = false,
  val downloadingApkId: String? = null,
  val downloadProgress: Float = 0f,
  val downloadedApkIds: Set<String> = setOf("apk_mt"),
  val pendingInstallApk: VirtualApkPackage? = null,
  val isInstallingApk: Boolean = false,
  val installCompleteApkId: String? = null,
  // MT Manager Dual-Pane State
  val mtLeftPath: String = "/storage/emulated/0",
  val mtRightPath: String = "/storage/emulated/0/Download",
  val mtActivePane: Int = 0,
  val mtSelectedFileId: String? = null,
)

class DeviceViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = DevicePreferencesRepository(application.applicationContext)
  private val _uiState = MutableStateFlow(DeviceUiState())
  val uiState: StateFlow<DeviceUiState> = _uiState.asStateFlow()

  private var toastJob: kotlinx.coroutines.Job? = null
  private var stopwatchTimerJob: kotlinx.coroutines.Job? = null
  private val connectivityManager: ConnectivityManager? = runCatching {
    application.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
  }.getOrNull()
  private var hostNetworkCallback: ConnectivityManager.NetworkCallback? = null

  init {
    refreshHostInternetState()
    registerHostNetworkCallback()

    viewModelScope.launch {
      repo.prefsFlow.collect { prefs ->
        val wallpaper = WallpaperOption.entries.getOrElse(prefs.wallpaperIndex) { WallpaperOption.PIXEL_DARK_WAVE }
        _uiState.update {
          it.copy(
            darkTheme = prefs.darkTheme,
            navigationMode = prefs.navigationMode,
            wallpaper = wallpaper,
            brightness = prefs.brightness,
            wifiEnabled = true,
            bluetoothEnabled = prefs.bluetoothEnabled,
            dndEnabled = prefs.dndEnabled,
            batterySaver = prefs.batterySaver,
            autoRotate = prefs.autoRotate,
            airplaneMode = prefs.airplaneMode,
            deviceName = prefs.deviceName,
            developerOptionsUnlocked = prefs.developerOptionsUnlocked,
            smallestWidthDp = prefs.smallestWidthDp,
            forceAllowAppsOnExternal = prefs.forceAllowAppsOnExternal,
            forceActivitiesResizable = prefs.forceActivitiesResizable,
            enableFreeformWindows = prefs.enableFreeformWindows,
            forceDesktopMode = prefs.forceDesktopMode,
          )
        }
      }
    }

    // Low-power OS clock & call/charging ticker (only emits state when values change)
    viewModelScope.launch {
      val timeFmt = SimpleDateFormat("h:mm", Locale.getDefault())
      val dateFmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
      var chargeSeconds = 0
      while (isActive) {
        val now = Date()
        val formattedTime = timeFmt.format(now)
        val formattedDate = dateFmt.format(now)
        val hasActiveCall = _uiState.value.activeCallName != null
        val stepSeconds = if (hasActiveCall) 1 else 15
        chargeSeconds += stepSeconds
        val shouldChargeTick = chargeSeconds >= 15
        if (shouldChargeTick) chargeSeconds = 0

        _uiState.update { state ->
          val nextCallSec = if (state.activeCallName != null) state.activeCallSeconds + 1 else 0
          val nextBattery = if (shouldChargeTick && state.isCharging && state.batteryLevel < 100) {
            state.batteryLevel + 1
          } else {
            state.batteryLevel
          }
          if (
            formattedTime == state.statusTime &&
            formattedDate == state.lockDate &&
            nextCallSec == state.activeCallSeconds &&
            nextBattery == state.batteryLevel &&
            state.isCharging
          ) {
            state
          } else {
            state.copy(
              statusTime = formattedTime,
              lockDate = formattedDate,
              activeCallSeconds = nextCallSec,
              batteryLevel = nextBattery,
              isCharging = true,
            )
          }
        }
        delay(stepSeconds * 1000L)
      }
    }
  }

  private fun ensureStopwatchTimerJobRunning() {
    if (stopwatchTimerJob?.isActive == true) return
    stopwatchTimerJob = viewModelScope.launch {
      var timerAccum = 0L
      while (isActive) {
        val state = _uiState.value
        if (!state.stopwatchRunning && !state.timerRunning) break
        delay(50L)
        val currState = _uiState.value
        if (!currState.stopwatchRunning && !currState.timerRunning) break
        timerAccum = if (currState.timerRunning) timerAccum + 50L else 0L
        var decTimer = false
        if (currState.timerRunning && timerAccum >= 1000L) {
          timerAccum -= 1000L
          decTimer = true
        }
        _uiState.update { curr ->
          val newSw = if (curr.stopwatchRunning) curr.stopwatchMillis + 50L else curr.stopwatchMillis
          val newTimer = if (decTimer && curr.timerRemainingSeconds > 0) {
            curr.timerRemainingSeconds - 1
          } else {
            curr.timerRemainingSeconds
          }
          val stillRunning = if (newTimer == 0 && curr.timerRunning) false else curr.timerRunning
          curr.copy(
            stopwatchMillis = newSw,
            timerRemainingSeconds = newTimer,
            timerRunning = stillRunning,
          )
        }
      }
      stopwatchTimerJob = null
    }
  }

  private fun refreshHostInternetState() {
    val hasNet = runCatching {
      val cm = connectivityManager ?: return@runCatching true
      val active = cm.activeNetwork ?: return@runCatching false
      val caps = cm.getNetworkCapabilities(active) ?: return@runCatching false
      caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(false)
    _uiState.update { it.copy(hasHostInternet = hasNet, wifiEnabled = true) }
  }

  private fun registerHostNetworkCallback() {
    val cm = connectivityManager ?: return
    val callback = object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) {
        refreshHostInternetState()
      }

      override fun onLost(network: Network) {
        refreshHostInternetState()
      }

      override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
        refreshHostInternetState()
      }
    }
    runCatching {
      cm.registerDefaultNetworkCallback(callback)
      hostNetworkCallback = callback
    }
  }

  override fun onCleared() {
    super.onCleared()
    hostNetworkCallback?.let { cb ->
      runCatching { connectivityManager?.unregisterNetworkCallback(cb) }
    }
  }

  fun unlockDevice() {
    _uiState.update {
      it.copy(
        isLocked = false,
        isQuickSettingsOpen = false,
        isQuickSettingsExpanded = false,
      )
    }
  }

  fun lockDevice() {
    _uiState.update {
      it.copy(
        isLocked = true,
        showPowerMenu = false,
        isQuickSettingsOpen = false,
        isQuickSettingsExpanded = false,
        isAppDrawerOpen = false,
        isRecentsOpen = false,
      )
    }
  }

  fun openPowerMenu() {
    _uiState.update { it.copy(showPowerMenu = true) }
  }

  fun dismissPowerMenu() {
    _uiState.update { it.copy(showPowerMenu = false) }
  }

  fun restartDevice() {
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          showPowerMenu = false,
          isQuickSettingsOpen = false,
          isRebooting = true,
          activeApp = null,
          activeCustomApp = null,
          isAppDrawerOpen = false,
          isRecentsOpen = false,
        )
      }
      delay(2200L)
      _uiState.update { it.copy(isRebooting = false, isLocked = true) }
    }
  }

  fun powerOffDevice() {
    _uiState.update {
      it.copy(
        showPowerMenu = false,
        isQuickSettingsOpen = false,
        isPoweredOff = true,
        activeApp = null,
        activeCustomApp = null,
      )
    }
  }

  fun powerOnDevice() {
    viewModelScope.launch {
      _uiState.update { it.copy(isPoweredOff = false, isRebooting = true) }
      delay(1800L)
      _uiState.update { it.copy(isRebooting = false, isLocked = true) }
    }
  }

  fun toggleQuickSettings(open: Boolean? = null) {
    _uiState.update { state ->
      val next = open ?: !state.isQuickSettingsOpen
      state.copy(
        isQuickSettingsOpen = next,
        isQuickSettingsExpanded = if (!next) false else state.isQuickSettingsExpanded,
      )
    }
  }

  fun toggleQuickSettingsExpanded() {
    _uiState.update { it.copy(isQuickSettingsExpanded = !it.isQuickSettingsExpanded) }
  }

  fun openAppDrawer(open: Boolean = true) {
    _uiState.update {
      it.copy(
        isAppDrawerOpen = open,
        isRecentsOpen = false,
        drawerSearchQuery = if (!open) "" else it.drawerSearchQuery,
      )
    }
  }

  fun updateDrawerSearch(query: String) {
    _uiState.update { it.copy(drawerSearchQuery = query) }
  }

  fun openApp(app: VirtualApp) {
    _uiState.update { state ->
      val updatedRecents = if (app == VirtualApp.EASTER_EGG) {
        state.recentApps
      } else {
        (listOf(app) + state.recentApps.filterNot { it == app }).take(6)
      }
      state.copy(
        activeApp = app,
        activeCustomApp = null,
        isAppDrawerOpen = false,
        isRecentsOpen = false,
        isQuickSettingsOpen = false,
        isQuickSettingsExpanded = false,
        drawerSearchQuery = "",
        recentApps = updatedRecents,
        settingsRoute = if (app == VirtualApp.SETTINGS) SettingsRoute.HOME else state.settingsRoute,
      )
    }
  }

  fun openCustomInstalledApp(app: CustomInstalledApp) {
    _uiState.update {
      it.copy(
        activeApp = null,
        activeCustomApp = app,
        isAppDrawerOpen = false,
        isRecentsOpen = false,
        isQuickSettingsOpen = false,
        isQuickSettingsExpanded = false,
        drawerSearchQuery = "",
      )
    }
  }

  fun navigateHome() {
    _uiState.update {
      it.copy(
        activeApp = null,
        activeCustomApp = null,
        isAppDrawerOpen = false,
        isRecentsOpen = false,
        isQuickSettingsOpen = false,
        isQuickSettingsExpanded = false,
        selectedThreadId = null,
        settingsRoute = SettingsRoute.HOME,
      )
    }
  }

  fun navigateBack(): Boolean {
    val state = _uiState.value
    return when {
      state.showPowerMenu -> {
        dismissPowerMenu(); true
      }
      state.isQuickSettingsOpen -> {
        toggleQuickSettings(false); true
      }
      state.isRecentsOpen -> {
        _uiState.update { it.copy(isRecentsOpen = false) }; true
      }
      state.isAppDrawerOpen -> {
        openAppDrawer(false); true
      }
      state.activeCustomApp != null -> {
        _uiState.update { it.copy(activeCustomApp = null) }
        true
      }
      state.activeApp == VirtualApp.CHROME && state.chromeHistory.size > 1 -> {
        chromeGoBack()
      }
      state.activeApp == VirtualApp.SETTINGS && state.settingsRoute != SettingsRoute.HOME -> {
        val parent = when (state.settingsRoute) {
          SettingsRoute.NAVIGATION_MODE -> SettingsRoute.SYSTEM
          SettingsRoute.DEVELOPER_OPTIONS -> SettingsRoute.SYSTEM
          else -> SettingsRoute.HOME
        }
        _uiState.update { it.copy(settingsRoute = parent) }
        true
      }
      state.activeApp == VirtualApp.MESSAGES && state.selectedThreadId != null -> {
        _uiState.update { it.copy(selectedThreadId = null) }
        true
      }
      state.activeApp != null -> {
        _uiState.update { it.copy(activeApp = null) }
        true
      }
      else -> false
    }
  }

  fun openRecents() {
    _uiState.update {
      it.copy(
        isRecentsOpen = !it.isRecentsOpen,
        isAppDrawerOpen = false,
        isQuickSettingsOpen = false,
      )
    }
  }

  fun removeRecentApp(app: VirtualApp) {
    _uiState.update { state ->
      val remaining = state.recentApps.filterNot { it == app }
      val nextActive = if (state.activeApp == app) null else state.activeApp
      state.copy(recentApps = remaining, activeApp = nextActive)
    }
  }

  fun clearAllRecents() {
    _uiState.update { it.copy(recentApps = emptyList(), activeApp = null, isRecentsOpen = false) }
  }

  fun showToast(message: String) {
    toastJob?.cancel()
    _uiState.update { it.copy(toastMessage = message) }
    toastJob = viewModelScope.launch {
      delay(2200L)
      _uiState.update { it.copy(toastMessage = null) }
    }
  }

  // Quick Settings & Preferences
  fun toggleDarkTheme() {
    val next = !_uiState.value.darkTheme
    viewModelScope.launch { repo.setDarkTheme(next) }
  }

  fun setNavigationMode(mode: NavigationMode) {
    viewModelScope.launch { repo.setNavigationMode(mode) }
    showToast("Switched to ${mode.label}")
  }

  fun selectWallpaper(option: WallpaperOption) {
    viewModelScope.launch { repo.setWallpaperIndex(option.id) }
    showToast("Wallpaper set to ${option.title}")
  }

  fun setBrightness(value: Float) {
    viewModelScope.launch { repo.setBrightness(value) }
  }

  fun toggleWifi() {
    viewModelScope.launch { repo.setWifiEnabled(true) }
    _uiState.update { it.copy(wifiEnabled = true) }
    showToast("Wi-Fi is Always Connected (Pixel_5G)")
  }

  fun toggleBluetooth() {
    val next = !_uiState.value.bluetoothEnabled
    viewModelScope.launch { repo.setBluetoothEnabled(next) }
  }

  fun toggleDnd() {
    val next = !_uiState.value.dndEnabled
    viewModelScope.launch { repo.setDndEnabled(next) }
  }

  fun toggleBatterySaver() {
    val next = !_uiState.value.batterySaver
    viewModelScope.launch { repo.setBatterySaver(next) }
  }

  fun toggleFlashlight() {
    val next = !_uiState.value.flashlightOn
    _uiState.update { it.copy(flashlightOn = next) }
    showToast(if (next) "Flashlight turned on" else "Flashlight turned off")
  }

  fun toggleAutoRotate() {
    val next = !_uiState.value.autoRotate
    viewModelScope.launch { repo.setAutoRotate(next) }
  }

  fun toggleAirplaneMode() {
    val next = !_uiState.value.airplaneMode
    viewModelScope.launch { repo.setAirplaneMode(next) }
  }

  fun updateDeviceName(name: String) {
    if (name.isNotBlank()) {
      viewModelScope.launch { repo.setDeviceName(name.trim()) }
    }
  }

  fun updateVolumes(media: Float? = null, ring: Float? = null, alarm: Float? = null) {
    _uiState.update {
      it.copy(
        mediaVolume = media ?: it.mediaVolume,
        ringVolume = ring ?: it.ringVolume,
        alarmVolume = alarm ?: it.alarmVolume,
      )
    }
  }

  fun toggleDevFlag(
    layoutBounds: Boolean? = null,
    showTouches: Boolean? = null,
    usbDebug: Boolean? = null,
    animationScale: String? = null,
  ) {
    _uiState.update {
      it.copy(
        showLayoutBounds = layoutBounds ?: it.showLayoutBounds,
        showTouches = showTouches ?: it.showTouches,
        usbDebugging = usbDebug ?: it.usbDebugging,
        animationScale = animationScale ?: it.animationScale,
      )
    }
  }

  fun setSmallestWidthDp(widthDp: Int) {
    val clamped = widthDp.coerceIn(300, 720)
    viewModelScope.launch { repo.setSmallestWidthDp(clamped) }
    showToast("Smallest width set to $clamped dp")
  }

  fun setForceAllowAppsOnExternal(enabled: Boolean) {
    viewModelScope.launch { repo.setForceAllowAppsOnExternal(enabled) }
    showToast(if (enabled) "Apps can now be stored on external SD" else "External app storage restricted")
  }

  fun setForceActivitiesResizable(enabled: Boolean) {
    viewModelScope.launch { repo.setForceActivitiesResizable(enabled) }
    showToast(if (enabled) "All activities forced resizable" else "Manifest resize rules restored")
  }

  fun setEnableFreeformWindows(enabled: Boolean) {
    viewModelScope.launch { repo.setEnableFreeformWindows(enabled) }
    _uiState.update { it.copy(isFreeformMaximized = false) }
    showToast(if (enabled) "Freeform windows enabled" else "Freeform windows disabled")
  }

  fun setForceDesktopMode(enabled: Boolean) {
    viewModelScope.launch { repo.setForceDesktopMode(enabled) }
    _uiState.update { it.copy(isFreeformMaximized = false) }
    showToast(if (enabled) "Desktop mode enabled (restart recommended)" else "Desktop mode disabled")
  }

  fun toggleFreeformMaximized() {
    _uiState.update { it.copy(isFreeformMaximized = !it.isFreeformMaximized) }
  }

  // Settings routes & Easter Egg triggers
  fun navigateSettings(route: SettingsRoute) {
    _uiState.update { it.copy(settingsRoute = route) }
  }

  fun updateSettingsSearch(query: String) {
    _uiState.update { it.copy(settingsSearchQuery = query) }
  }

  fun onAndroidVersionRowTapped() {
    val nextCount = _uiState.value.androidVersionTapCount + 1
    if (nextCount >= 4) {
      _uiState.update { it.copy(androidVersionTapCount = 0) }
      openApp(VirtualApp.EASTER_EGG)
    } else {
      _uiState.update { it.copy(androidVersionTapCount = nextCount) }
      if (nextCount >= 2) {
        showToast("${4 - nextCount} more taps for Android 10 Easter Egg")
      }
    }
  }

  fun onBuildNumberRowTapped() {
    if (_uiState.value.developerOptionsUnlocked) {
      showToast("No need, you are already a developer.")
      return
    }
    val nextCount = _uiState.value.buildNumberTapCount + 1
    if (nextCount >= 5) {
      _uiState.update { it.copy(buildNumberTapCount = 0, developerOptionsUnlocked = true) }
      viewModelScope.launch { repo.setDeveloperOptionsUnlocked(true) }
      showToast("You are now a developer!")
    } else {
      _uiState.update { it.copy(buildNumberTapCount = nextCount) }
      val remaining = 5 - nextCount
      if (remaining <= 3) {
        showToast("You are now $remaining steps away from being a developer.")
      }
    }
  }

  fun dismissNotification(id: String) {
    _uiState.update { state ->
      state.copy(notifications = state.notifications.filterNot { it.id == id })
    }
  }

  fun clearAllNotifications() {
    _uiState.update { it.copy(notifications = emptyList()) }
  }

  // Phone app
  fun appendDialDigit(digit: String) {
    _uiState.update { state ->
      if (state.dialInput.length < 18) state.copy(dialInput = state.dialInput + digit) else state
    }
  }

  fun deleteDialDigit() {
    _uiState.update { state ->
      if (state.dialInput.isNotEmpty()) state.copy(dialInput = state.dialInput.dropLast(1)) else state
    }
  }

  fun startCall(name: String?, number: String) {
    if (number.isBlank()) return
    if (_uiState.value.airplaneMode) {
      showToast("Turn off Airplane mode to make a call.")
      return
    }
    val displayName = name ?: number
    val record = CallRecord(
      id = UUID.randomUUID().toString(),
      name = displayName,
      phone = number,
      timeLabel = "Just now",
      type = "Outgoing",
    )
    _uiState.update {
      it.copy(
        activeCallName = displayName,
        activeCallNumber = number,
        activeCallSeconds = 0,
        isCallMuted = false,
        isSpeakerOn = false,
        callHistory = listOf(record) + it.callHistory,
      )
    }
  }

  fun endCall() {
    _uiState.update {
      it.copy(activeCallName = null, activeCallNumber = null, activeCallSeconds = 0)
    }
  }

  fun toggleCallMute() {
    _uiState.update { it.copy(isCallMuted = !it.isCallMuted) }
  }

  fun toggleCallSpeaker() {
    _uiState.update { it.copy(isSpeakerOn = !it.isSpeakerOn) }
  }

  // Messages app
  fun selectThread(threadId: String?) {
    _uiState.update { it.copy(selectedThreadId = threadId) }
  }

  fun sendMessage(threadId: String, text: String) {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return
    val newMsg = ChatMessage(
      id = UUID.randomUUID().toString(),
      text = trimmed,
      isFromMe = true,
      timeLabel = _uiState.value.statusTime,
    )
    _uiState.update { state ->
      state.copy(
        messageThreads = state.messageThreads.map { thread ->
          if (thread.id == threadId) thread.copy(messages = thread.messages + newMsg) else thread
        }
      )
    }
    viewModelScope.launch {
      delay(900L)
      val replyText = when {
        trimmed.contains("android", ignoreCase = true) -> "Running smooth on Android 10 (API 29)!"
        trimmed.contains("hello", ignoreCase = true) || trimmed.contains("hi", ignoreCase = true) ->
          "Hey! Got your message on the Pixel 4."
        trimmed.contains("?") -> "Looks great — let's catch up soon!"
        else -> "Sounds good! Sent from Android 10 Messages."
      }
      val replyMsg = ChatMessage(
        id = UUID.randomUUID().toString(),
        text = replyText,
        isFromMe = false,
        timeLabel = _uiState.value.statusTime,
      )
      _uiState.update { state ->
        state.copy(
          messageThreads = state.messageThreads.map { thread ->
            if (thread.id == threadId) thread.copy(messages = thread.messages + replyMsg) else thread
          }
        )
      }
    }
  }

  // Calculator app
  fun onCalcInput(token: String) {
    _uiState.update { state ->
      when (token) {
        "AC" -> state.copy(calcExpression = "", calcResult = "0")
        "DEL" -> {
          val nextExp = state.calcExpression.dropLast(1)
          state.copy(calcExpression = nextExp, calcResult = evaluateSafe(nextExp))
        }
        "=" -> {
          val evaluated = evaluateSafe(state.calcExpression)
          if (evaluated != "Error") {
            state.copy(calcExpression = evaluated, calcResult = evaluated)
          } else {
            state.copy(calcResult = "Error")
          }
        }
        else -> {
          val nextExp = state.calcExpression + token
          state.copy(calcExpression = nextExp, calcResult = evaluateSafe(nextExp))
        }
      }
    }
  }

  private fun evaluateSafe(expr: String): String {
    if (expr.isBlank()) return "0"
    val clean = expr.replace('×', '*').replace('÷', '/')
    return try {
      val value = SimpleMathParser(clean).parse()
      if (value.isNaN() || value.isInfinite()) "Error"
      else if (value % 1.0 == 0.0 && kotlin.math.abs(value) < 1e12) {
        value.toLong().toString()
      } else {
        String.format(Locale.US, "%.6f", value).trimEnd('0').trimEnd('.')
      }
    } catch (_: Exception) {
      _uiState.value.calcResult
    }
  }

  // Clock app
  fun toggleAlarm(id: String) {
    _uiState.update { state ->
      state.copy(
        alarms = state.alarms.map { if (it.id == id) it.copy(enabled = !it.enabled) else it }
      )
    }
  }

  fun toggleStopwatch() {
    _uiState.update { it.copy(stopwatchRunning = !it.stopwatchRunning) }
    if (_uiState.value.stopwatchRunning) ensureStopwatchTimerJobRunning()
  }

  fun lapStopwatch() {
    _uiState.update { it.copy(stopwatchLaps = listOf(it.stopwatchMillis) + it.stopwatchLaps) }
  }

  fun resetStopwatch() {
    _uiState.update { it.copy(stopwatchRunning = false, stopwatchMillis = 0L, stopwatchLaps = emptyList()) }
  }

  fun setTimerDuration(seconds: Int) {
    val clamped = seconds.coerceIn(10, 3600)
    _uiState.update {
      it.copy(timerDurationSeconds = clamped, timerRemainingSeconds = clamped, timerRunning = false)
    }
  }

  fun toggleTimer() {
    _uiState.update { state ->
      if (state.timerRemainingSeconds == 0) {
        state.copy(timerRemainingSeconds = state.timerDurationSeconds, timerRunning = true)
      } else {
        state.copy(timerRunning = !state.timerRunning)
      }
    }
    if (_uiState.value.timerRunning) ensureStopwatchTimerJobRunning()
  }

  fun resetTimer() {
    _uiState.update { it.copy(timerRunning = false, timerRemainingSeconds = it.timerDurationSeconds) }
  }

  // Notes app
  fun addNote(title: String, body: String, colorHex: Long) {
    if (title.isBlank() && body.isBlank()) return
    val note = NoteItem(
      id = UUID.randomUUID().toString(),
      title = title.ifBlank { "Untitled note" },
      body = body,
      colorHex = colorHex,
      isPinned = false,
    )
    _uiState.update { it.copy(notes = listOf(note) + it.notes) }
  }

  fun togglePinNote(id: String) {
    _uiState.update { state ->
      state.copy(
        notes = state.notes.map { if (it.id == id) it.copy(isPinned = !it.isPinned) else it }
      )
    }
  }

  fun deleteNote(id: String) {
    _uiState.update { state -> state.copy(notes = state.notes.filterNot { it.id == id }) }
  }

  // Files & Chrome & Package Installer
  fun selectFolder(folder: String) {
    _uiState.update { it.copy(selectedFolder = folder) }
  }

  fun selectChromeTab(index: Int, url: String) {
    chromeNavigateTo(url)
    _uiState.update { it.copy(chromeTabIndex = index) }
  }

  fun updateChromeUrlInput(input: String) {
    _uiState.update { it.copy(chromeUrlInput = input) }
  }

  fun navigateChromeInput(rawInput: String) {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty()) {
      chromeNavigateTo("chrome://newtab")
      return
    }
    val lower = trimmed.lowercase()
    when {
      lower == "chrome://newtab" || lower == "chrome://home" -> {
        chromeNavigateTo("chrome://newtab")
        return
      }
      lower == "chrome://apkhub" || lower == "https://apkhub.virtual/android10" -> {
        chromeNavigateTo("chrome://apkhub")
        return
      }
      lower == "chrome://downloads" -> {
        chromeNavigateTo("chrome://downloads")
        return
      }
      lower == "chrome://docs" -> {
        chromeNavigateTo("chrome://docs")
        return
      }
    }

    val pathBeforeQuery = trimmed.substringBefore('?').substringBefore('#').lowercase()
    if (pathBeforeQuery.endsWith(".apk")) {
      downloadCustomApkFromUrl(trimmed)
      return
    }

    val resolvedUrl = when {
      trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true) -> trimmed
      !trimmed.contains(' ') && trimmed.contains('.') -> "https://$trimmed"
      else -> "https://www.google.com/search?q=${Uri.encode(trimmed)}"
    }
    chromeNavigateTo(resolvedUrl)
  }

  fun chromeNavigateTo(url: String, recordHistory: Boolean = true) {
    _uiState.update { state ->
      val nextTabIdx = when (url) {
        "chrome://newtab" -> 0
        "chrome://apkhub" -> 1
        "chrome://downloads" -> 2
        "chrome://docs" -> 3
        else -> 4
      }
      val nextHistory = if (recordHistory && state.chromeHistory.lastOrNull() != url) {
        (state.chromeHistory + url).takeLast(25)
      } else {
        state.chromeHistory
      }
      state.copy(
        chromeTabIndex = nextTabIdx,
        chromeCurrentUrl = url,
        chromeUrlInput = url,
        chromeHistory = nextHistory,
        chromeForwardStack = if (recordHistory) emptyList() else state.chromeForwardStack,
      )
    }
  }

  fun chromeGoBack(): Boolean {
    val history = _uiState.value.chromeHistory
    if (history.size <= 1) return false
    val current = history.last()
    val previous = history[history.lastIndex - 1]
    _uiState.update { state ->
      val nextTabIdx = when (previous) {
        "chrome://newtab" -> 0
        "chrome://apkhub" -> 1
        "chrome://downloads" -> 2
        "chrome://docs" -> 3
        else -> 4
      }
      state.copy(
        chromeTabIndex = nextTabIdx,
        chromeCurrentUrl = previous,
        chromeUrlInput = previous,
        chromeHistory = history.dropLast(1),
        chromeForwardStack = listOf(current) + state.chromeForwardStack,
      )
    }
    return true
  }

  fun chromeGoForward() {
    val forward = _uiState.value.chromeForwardStack
    if (forward.isEmpty()) return
    val nextUrl = forward.first()
    _uiState.update { state ->
      val nextTabIdx = when (nextUrl) {
        "chrome://newtab" -> 0
        "chrome://apkhub" -> 1
        "chrome://downloads" -> 2
        "chrome://docs" -> 3
        else -> 4
      }
      state.copy(
        chromeTabIndex = nextTabIdx,
        chromeCurrentUrl = nextUrl,
        chromeUrlInput = nextUrl,
        chromeHistory = state.chromeHistory + nextUrl,
        chromeForwardStack = forward.drop(1),
      )
    }
  }

  fun downloadCustomApkFromUrl(rawUrl: String, suggestedFileName: String? = null) {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) {
      showToast("Enter a custom APK URL first")
      return
    }
    val pkg = VirtualApkCatalog.fromCustomUrl(trimmed, suggestedFileName)
    _uiState.update { state ->
      val shouldAddCustom = VirtualApkCatalog.findById(pkg.id) == null &&
        state.customApkPackages.none { it.id == pkg.id }
      state.copy(
        customApkPackages = if (shouldAddCustom) listOf(pkg) + state.customApkPackages else state.customApkPackages
      )
    }
    startApkDownloadFromChrome(pkg, autoOpenInstaller = true)
  }

  fun startApkDownloadFromChrome(pkg: VirtualApkPackage, autoOpenInstaller: Boolean = false) {
    if (_uiState.value.downloadingApkId != null) return
    if (_uiState.value.downloadedApkIds.contains(pkg.id)) {
      openApkInstaller(pkg)
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(downloadingApkId = pkg.id, downloadProgress = 0.08f) }
      for (step in 1..10) {
        delay(100L)
        _uiState.update { it.copy(downloadProgress = step / 10f) }
      }
      val newApkFile = VirtualFileItem(
        id = "file_${pkg.id}",
        name = pkg.apkFileName,
        folder = "Download",
        sizeLabel = pkg.sizeLabel,
        dateLabel = "Just now",
        type = "APK",
        previewText = "Package: ${pkg.packageName}\nVersion: ${pkg.versionName} (${pkg.versionCode})\nSource: ${pkg.sourceUrl}\nABI: arm64-v8a (64-bit)\nMin SDK: 29 (Android 10)",
        path = "/storage/emulated/0/Download",
        linkedApkId = pkg.id,
      )
      _uiState.update { state ->
        val updatedFiles = if (state.virtualFiles.any { it.id == newApkFile.id }) {
          state.virtualFiles
        } else {
          listOf(newApkFile) + state.virtualFiles
        }
        state.copy(
          downloadingApkId = null,
          downloadProgress = 0f,
          downloadedApkIds = state.downloadedApkIds + pkg.id,
          virtualFiles = updatedFiles,
        )
      }
      showToast("Downloaded ${pkg.apkFileName} to /Download")
      if (autoOpenInstaller) {
        openApkInstaller(pkg)
      }
    }
  }

  fun openApkInstaller(pkg: VirtualApkPackage) {
    _uiState.update {
      it.copy(
        pendingInstallApk = pkg,
        isInstallingApk = false,
        installCompleteApkId = null,
      )
    }
  }

  fun toggleChromeUnknownSources(allowed: Boolean) {
    _uiState.update { it.copy(chromeUnknownSourcesAllowed = allowed) }
  }

  fun confirmInstallPendingApk() {
    val pkg = _uiState.value.pendingInstallApk ?: return
    if (_uiState.value.isInstallingApk) return
    viewModelScope.launch {
      _uiState.update { it.copy(isInstallingApk = true) }
      delay(950L)
      _uiState.update { state ->
        val targetBuiltIn = pkg.targetApp
        if (targetBuiltIn != null) {
          state.copy(
            isInstallingApk = false,
            installCompleteApkId = pkg.id,
            installedApps = state.installedApps + targetBuiltIn,
          )
        } else {
          val customApp = CustomInstalledApp(
            id = pkg.id,
            appName = pkg.appName,
            packageName = pkg.packageName,
            versionName = pkg.versionName,
            apkFileName = pkg.apkFileName,
            sourceUrl = pkg.sourceUrl,
            accentColorHex = pkg.customColorHex,
            installedOnExternal = state.forceAllowAppsOnExternal,
          )
          val updatedCustom = listOf(customApp) +
            state.customInstalledApps.filterNot { it.packageName == customApp.packageName }
          state.copy(
            isInstallingApk = false,
            installCompleteApkId = pkg.id,
            customInstalledApps = updatedCustom,
          )
        }
      }
      showToast("${pkg.appName} installed on Android 10")
    }
  }

  fun dismissApkInstaller() {
    _uiState.update {
      it.copy(
        pendingInstallApk = null,
        isInstallingApk = false,
        installCompleteApkId = null,
      )
    }
  }

  // MT Manager Dual-Pane operations
  fun mtSetActivePane(pane: Int) {
    _uiState.update { it.copy(mtActivePane = pane, mtSelectedFileId = null) }
  }

  fun mtNavigate(pane: Int, path: String) {
    _uiState.update {
      if (pane == 0) it.copy(mtLeftPath = path, mtActivePane = 0, mtSelectedFileId = null)
      else it.copy(mtRightPath = path, mtActivePane = 1, mtSelectedFileId = null)
    }
  }

  fun mtSelectFile(fileId: String?) {
    _uiState.update { it.copy(mtSelectedFileId = if (it.mtSelectedFileId == fileId) null else fileId) }
  }

  fun mtCopySelectedToOtherPane() {
    val state = _uiState.value
    val selected = state.virtualFiles.find { it.id == state.mtSelectedFileId } ?: return
    val destPath = if (state.mtActivePane == 0) state.mtRightPath else state.mtLeftPath
    if (selected.path == destPath) {
      showToast("Source and target directories are the same")
      return
    }
    val destFolder = destPath.substringAfterLast('/').ifEmpty { "Root" }
    val copyItem = selected.copy(
      id = UUID.randomUUID().toString(),
      path = destPath,
      folder = destFolder,
      dateLabel = "Just now",
    )
    _uiState.update { it.copy(virtualFiles = listOf(copyItem) + it.virtualFiles, mtSelectedFileId = null) }
    showToast("Copied ${selected.name} → $destPath")
  }

  fun mtDeleteSelectedFile() {
    val state = _uiState.value
    val selected = state.virtualFiles.find { it.id == state.mtSelectedFileId } ?: return
    _uiState.update {
      it.copy(
        virtualFiles = it.virtualFiles.filterNot { f -> f.id == selected.id },
        mtSelectedFileId = null,
      )
    }
    showToast("Deleted ${selected.name}")
  }

  fun mtCreateFile(name: String, content: String) {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return
    val state = _uiState.value
    val targetPath = if (state.mtActivePane == 0) state.mtLeftPath else state.mtRightPath
    val folderName = targetPath.substringAfterLast('/').ifEmpty { "0" }
    val newFile = VirtualFileItem(
      id = UUID.randomUUID().toString(),
      name = trimmed,
      folder = folderName,
      sizeLabel = "${content.length.coerceAtLeast(1)} B",
      dateLabel = "Just now",
      type = if (trimmed.endsWith(".apk", ignoreCase = true)) "APK" else "Text",
      previewText = content.ifBlank { "# Created in MT Manager on Android 10" },
      path = targetPath,
    )
    _uiState.update { it.copy(virtualFiles = listOf(newFile) + it.virtualFiles) }
    showToast("Created $trimmed")
  }

  fun mtUpdateFileText(fileId: String, newText: String) {
    _uiState.update { state ->
      state.copy(
        virtualFiles = state.virtualFiles.map { file ->
          if (file.id == fileId) {
            file.copy(previewText = newText, sizeLabel = "${newText.length.coerceAtLeast(1)} B", dateLabel = "Edited")
          } else file
        }
      )
    }
    showToast("Saved file")
  }
}

private class SimpleMathParser(private val str: String) {
  private var pos = -1
  private var ch = 0

  private fun nextChar() {
    ch = if (++pos < str.length) str[pos].code else -1
  }

  private fun eat(charToEat: Int): Boolean {
    while (ch == ' '.code) nextChar()
    if (ch == charToEat) {
      nextChar()
      return true
    }
    return false
  }

  fun parse(): Double {
    nextChar()
    val x = parseExpression()
    if (pos < str.length) throw IllegalArgumentException("Unexpected char")
    return x
  }

  private fun parseExpression(): Double {
    var x = parseTerm()
    while (true) {
      x = when {
        eat('+'.code) -> x + parseTerm()
        eat('-'.code) -> x - parseTerm()
        else -> return x
      }
    }
  }

  private fun parseTerm(): Double {
    var x = parseFactor()
    while (true) {
      x = when {
        eat('*'.code) -> x * parseFactor()
        eat('/'.code) -> {
          val denom = parseFactor()
          if (denom == 0.0) Double.NaN else x / denom
        }
        eat('%'.code) -> x / 100.0
        else -> return x
      }
    }
  }

  private fun parseFactor(): Double {
    if (eat('+'.code)) return parseFactor()
    if (eat('-'.code)) return -parseFactor()
    val startPos = pos
    val x: Double
    if (eat('('.code)) {
      x = parseExpression()
      eat(')'.code)
    } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
      while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
      x = str.substring(startPos, pos).toDouble()
    } else {
      throw IllegalArgumentException("Unexpected char")
    }
    return x
  }
}

private fun defaultNotifications(): List<NotificationItem> = listOf(
  NotificationItem(
    id = "n1",
    appName = "Android System",
    title = "Android 10 (API 29) active",
    body = "Gesture navigation, Dark theme & Privacy controls are ready.",
    timeLabel = "now",
    targetApp = VirtualApp.SETTINGS,
  ),
  NotificationItem(
    id = "n2",
    appName = "Messages",
    title = "Maya Lin",
    body = "Have you tried the Android 10 Easter Egg in Settings yet?",
    timeLabel = "4m",
    targetApp = VirtualApp.MESSAGES,
  ),
  NotificationItem(
    id = "n3",
    appName = "Clock",
    title = "Upcoming alarm",
    body = "Weekday Morning • 7:30 AM",
    timeLabel = "18m",
    targetApp = VirtualApp.CLOCK,
  ),
)

private fun defaultContacts(): List<ContactItem> = listOf(
  ContactItem("c1", "Maya Lin", "(650) 555-0142", "Mobile", Color(0xFF1A73E8)),
  ContactItem("c2", "Alex Rivera", "(415) 555-0189", "Work", Color(0xFF00897B)),
  ContactItem("c3", "Jordan Chen", "(206) 555-0117", "Mobile", Color(0xFFE37400)),
  ContactItem("c4", "Samira Patel", "(650) 555-0194", "Home", Color(0xFFD93025)),
)

private fun defaultCallHistory(): List<CallRecord> = listOf(
  CallRecord("h1", "Maya Lin", "(650) 555-0142", "Today, 8:45 AM", "Incoming"),
  CallRecord("h2", "Alex Rivera", "(415) 555-0189", "Yesterday", "Outgoing"),
  CallRecord("h3", "Jordan Chen", "(206) 555-0117", "Dec 6", "Missed"),
)

private fun defaultMessageThreads(): List<MessageThread> = listOf(
  MessageThread(
    id = "t1",
    senderName = "Maya Lin",
    senderNumber = "(650) 555-0142",
    avatarColor = Color(0xFF1A73E8),
    messages = listOf(
      ChatMessage("m1", "Hey! Just booted up the Pixel on Android 10.", false, "8:41 AM"),
      ChatMessage("m2", "Nice! Try the new gesture navigation bar.", true, "8:43 AM"),
      ChatMessage("m3", "Have you tried the Android 10 Easter Egg in Settings yet?", false, "8:46 AM"),
    ),
  ),
  MessageThread(
    id = "t2",
    senderName = "Alex Rivera",
    senderNumber = "(415) 555-0189",
    avatarColor = Color(0xFF00897B),
    messages = listOf(
      ChatMessage("m4", "Dark theme looks super clean on OLED.", false, "Yesterday"),
      ChatMessage("m5", "Agreed! Toggling it from Quick Settings is instant.", true, "Yesterday"),
    ),
  ),
)

private fun defaultAlarms(): List<AlarmItem> = listOf(
  AlarmItem("a1", "07:30", "Weekday Morning", "Mon – Fri", true),
  AlarmItem("a2", "09:00", "Weekend Stretch", "Sat, Sun", false),
  AlarmItem("a3", "22:30", "Wind Down", "Every day", true),
)

private fun defaultNotes(): List<NoteItem> = listOf(
  NoteItem(
    id = "note1",
    title = "Android 10 Highlights",
    body = "• System-wide Dark Theme\n• Full Gesture Navigation\n• Smart Reply in Notifications\n• Scoped Storage & Granular Location",
    colorHex = 0xFFD2E3FC,
    isPinned = true,
  ),
  NoteItem(
    id = "note2",
    title = "Easter Egg Hint",
    body = "Open Settings → About emulated device → tap 'Android version 10' 4 times, then arrange the 1 & 0 into a Q!",
    colorHex = 0xFFC8F7DC,
    isPinned = false,
  ),
)

private fun defaultVirtualFiles(): List<VirtualFileItem> = listOf(
  VirtualFileItem(
    id = "f_apk_mt",
    name = "MT2.14.5-arm64-v8a.apk",
    folder = "Download",
    sizeLabel = "24.8 MB",
    dateLabel = "Dec 8, 2026",
    type = "APK",
    previewText = "Package: bin.mt.plus\nVersion: 2.14.5 (2145)\nABI: arm64-v8a (64-bit)\nMin SDK: 29 (Android 10)",
    path = "/storage/emulated/0/Download",
    linkedApkId = "apk_mt",
  ),
  VirtualFileItem(
    id = "f1",
    name = "android_10_release_notes.txt",
    folder = "Documents",
    sizeLabel = "4.2 KB",
    dateLabel = "Sep 5, 2020",
    type = "Text",
    previewText = "Android 10 (API level 29) introduces Dark Theme, Gesture Navigation, Privacy Permissions, Foldable support, and Project Mainline.",
    path = "/storage/emulated/0/Documents",
  ),
  VirtualFileItem(
    id = "f2",
    name = "build_prop_qq3a.cfg",
    folder = "Android",
    sizeLabel = "1.8 KB",
    dateLabel = "Sep 5, 2020",
    type = "Config",
    previewText = "ro.build.version.release=10\nro.build.version.sdk=29\nro.build.id=QQ3A.200805.001\nro.product.cpu.abi=arm64-v8a\nro.arch.bitness=64-bit\nro.hardware.cores=8\nro.sys.ram=16GB\nro.sys.rom=192GB",
    path = "/storage/emulated/0/Android",
  ),
  VirtualFileItem(
    id = "f3",
    name = "quince_wallpaper_4k.jpg",
    folder = "Pictures",
    sizeLabel = "2.4 MB",
    dateLabel = "Dec 8, 2026",
    type = "Image",
    previewText = "High-resolution Android 10 Quince Tart geometric wave wallpaper stored in /storage/emulated/0/Pictures/.",
    path = "/storage/emulated/0/Pictures",
  ),
  VirtualFileItem(
    id = "f4",
    name = "platform-tools-r29.zip",
    folder = "Download",
    sizeLabel = "11.6 MB",
    dateLabel = "Dec 7, 2026",
    type = "Archive",
    previewText = "Android SDK Platform-Tools revision 29.0.6 for API 29 (Android 10).",
    path = "/storage/emulated/0/Download",
  ),
)
