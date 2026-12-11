package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.Android10Specs
import com.example.model.NavigationMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.deviceDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "android10_device_prefs"
)

data class PersistedDevicePrefs(
  val darkTheme: Boolean = false,
  val navigationMode: NavigationMode = NavigationMode.GESTURE,
  val wallpaperIndex: Int = 0,
  val brightness: Float = 0.95f,
  val wifiEnabled: Boolean = true,
  val bluetoothEnabled: Boolean = true,
  val dndEnabled: Boolean = false,
  val batterySaver: Boolean = false,
  val autoRotate: Boolean = true,
  val airplaneMode: Boolean = false,
  val deviceName: String = Android10Specs.HARDWARE_MODEL,
  val developerOptionsUnlocked: Boolean = true,
  val smallestWidthDp: Int = 411,
  val forceAllowAppsOnExternal: Boolean = false,
  val forceActivitiesResizable: Boolean = false,
  val enableFreeformWindows: Boolean = false,
  val forceDesktopMode: Boolean = false,
)

class DevicePreferencesRepository(private val context: Context) {
  private object Keys {
    val DARK_THEME = booleanPreferencesKey("dark_theme")
    val NAV_MODE = stringPreferencesKey("nav_mode")
    val WALLPAPER_INDEX = intPreferencesKey("wallpaper_index")
    val BRIGHTNESS = floatPreferencesKey("brightness")
    val WIFI = booleanPreferencesKey("wifi")
    val BLUETOOTH = booleanPreferencesKey("bluetooth")
    val DND = booleanPreferencesKey("dnd")
    val BATTERY_SAVER = booleanPreferencesKey("battery_saver")
    val AUTO_ROTATE = booleanPreferencesKey("auto_rotate")
    val AIRPLANE_MODE = booleanPreferencesKey("airplane_mode")
    val DEVICE_NAME = stringPreferencesKey("device_name")
    val DEV_OPTIONS = booleanPreferencesKey("dev_options")
    val SMALLEST_WIDTH_DP = intPreferencesKey("smallest_width_dp")
    val FORCE_ALLOW_EXTERNAL = booleanPreferencesKey("force_allow_external")
    val FORCE_RESIZABLE = booleanPreferencesKey("force_resizable")
    val ENABLE_FREEFORM = booleanPreferencesKey("enable_freeform")
    val FORCE_DESKTOP_MODE = booleanPreferencesKey("force_desktop_mode")
  }

  val prefsFlow: Flow<PersistedDevicePrefs> = context.deviceDataStore.data.map { prefs ->
    val navModeName = prefs[Keys.NAV_MODE] ?: NavigationMode.GESTURE.name
    val navMode = runCatching { NavigationMode.valueOf(navModeName) }.getOrDefault(NavigationMode.GESTURE)
    PersistedDevicePrefs(
      darkTheme = prefs[Keys.DARK_THEME] ?: false,
      navigationMode = navMode,
      wallpaperIndex = prefs[Keys.WALLPAPER_INDEX] ?: 0,
      brightness = prefs[Keys.BRIGHTNESS] ?: 0.95f,
      wifiEnabled = true,
      bluetoothEnabled = prefs[Keys.BLUETOOTH] ?: true,
      dndEnabled = prefs[Keys.DND] ?: false,
      batterySaver = prefs[Keys.BATTERY_SAVER] ?: false,
      autoRotate = prefs[Keys.AUTO_ROTATE] ?: true,
      airplaneMode = prefs[Keys.AIRPLANE_MODE] ?: false,
      deviceName = prefs[Keys.DEVICE_NAME] ?: Android10Specs.HARDWARE_MODEL,
      developerOptionsUnlocked = prefs[Keys.DEV_OPTIONS] ?: true,
      smallestWidthDp = prefs[Keys.SMALLEST_WIDTH_DP] ?: 411,
      forceAllowAppsOnExternal = prefs[Keys.FORCE_ALLOW_EXTERNAL] ?: false,
      forceActivitiesResizable = prefs[Keys.FORCE_RESIZABLE] ?: false,
      enableFreeformWindows = prefs[Keys.ENABLE_FREEFORM] ?: false,
      forceDesktopMode = prefs[Keys.FORCE_DESKTOP_MODE] ?: false,
    )
  }

  suspend fun setDarkTheme(enabled: Boolean) {
    context.deviceDataStore.edit { it[Keys.DARK_THEME] = enabled }
  }

  suspend fun setNavigationMode(mode: NavigationMode) {
    context.deviceDataStore.edit { it[Keys.NAV_MODE] = mode.name }
  }

  suspend fun setWallpaperIndex(index: Int) {
    context.deviceDataStore.edit { it[Keys.WALLPAPER_INDEX] = index }
  }

  suspend fun setBrightness(value: Float) {
    context.deviceDataStore.edit { it[Keys.BRIGHTNESS] = value.coerceIn(0.2f, 1.0f) }
  }

  suspend fun setWifiEnabled(enabled: Boolean) {
    context.deviceDataStore.edit { it[Keys.WIFI] = enabled }
  }

  suspend fun setBluetoothEnabled(enabled: Boolean) {
    context.deviceDataStore.edit { it[Keys.BLUETOOTH] = enabled }
  }

  suspend fun setDndEnabled(enabled: Boolean) {
    context.deviceDataStore.edit { it[Keys.DND] = enabled }
  }

  suspend fun setBatterySaver(enabled: Boolean) {
    context.deviceDataStore.edit { it[Keys.BATTERY_SAVER] = enabled }
  }

  suspend fun setAutoRotate(enabled: Boolean) {
    context.deviceDataStore.edit { it[Keys.AUTO_ROTATE] = enabled }
  }

  suspend fun setAirplaneMode(enabled: Boolean) {
    context.deviceDataStore.edit {
      it[Keys.AIRPLANE_MODE] = enabled
      it[Keys.WIFI] = true
      if (enabled) {
        it[Keys.BLUETOOTH] = false
      }
    }
  }

  suspend fun setDeviceName(name: String) {
    context.deviceDataStore.edit { it[Keys.DEVICE_NAME] = name }
  }

  suspend fun setDeveloperOptionsUnlocked(unlocked: Boolean) {
    context.deviceDataStore.edit { it[Keys.DEV_OPTIONS] = unlocked }
  }

  suspend fun setSmallestWidthDp(widthDp: Int) {
    context.deviceDataStore.edit { it[Keys.SMALLEST_WIDTH_DP] = widthDp.coerceIn(300, 720) }
  }

  suspend fun setForceAllowAppsOnExternal(enabled: Boolean) {
    context.deviceDataStore.edit { it[Keys.FORCE_ALLOW_EXTERNAL] = enabled }
  }

  suspend fun setForceActivitiesResizable(enabled: Boolean) {
    context.deviceDataStore.edit { it[Keys.FORCE_RESIZABLE] = enabled }
  }

  suspend fun setEnableFreeformWindows(enabled: Boolean) {
    context.deviceDataStore.edit { it[Keys.ENABLE_FREEFORM] = enabled }
  }

  suspend fun setForceDesktopMode(enabled: Boolean) {
    context.deviceDataStore.edit { it[Keys.FORCE_DESKTOP_MODE] = enabled }
  }
}
