package com.example.ui.apps

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwipeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Android10Specs
import com.example.model.NavigationMode
import com.example.model.SettingsRoute
import com.example.model.WallpaperOption
import com.example.ui.DeviceUiState
import com.example.ui.DeviceViewModel
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAppScreen(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  var showRenameDialog by remember { mutableStateOf(false) }

  val title = when (state.settingsRoute) {
    SettingsRoute.HOME -> "Settings"
    SettingsRoute.NETWORK -> "Network & internet"
    SettingsRoute.CONNECTED_DEVICES -> "Connected devices"
    SettingsRoute.DISPLAY -> "Display"
    SettingsRoute.SOUND -> "Sound"
    SettingsRoute.BATTERY -> "Battery"
    SettingsRoute.SYSTEM -> "System"
    SettingsRoute.NAVIGATION_MODE -> "System navigation"
    SettingsRoute.ABOUT_DEVICE -> "About emulated device"
    SettingsRoute.DEVELOPER_OPTIONS -> "Developer options"
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("settings_app")
  ) {
    TopAppBar(
      title = {
        Text(
          text = title,
          style = MaterialTheme.typography.headlineSmall,
        )
      },
      navigationIcon = {
        if (state.settingsRoute != SettingsRoute.HOME) {
          IconButton(
            onClick = { viewModel.navigateBack() },
            modifier = Modifier.testTag("settings_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
            )
          }
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.background,
      ),
    )

    when (state.settingsRoute) {
      SettingsRoute.HOME -> SettingsHomeContent(state, viewModel)
      SettingsRoute.NETWORK -> NetworkSettingsContent(state, viewModel)
      SettingsRoute.CONNECTED_DEVICES -> ConnectedDevicesContent(state, viewModel)
      SettingsRoute.DISPLAY -> DisplaySettingsContent(state, viewModel)
      SettingsRoute.SOUND -> SoundSettingsContent(state, viewModel)
      SettingsRoute.BATTERY -> BatterySettingsContent(state, viewModel)
      SettingsRoute.SYSTEM -> SystemSettingsContent(state, viewModel)
      SettingsRoute.NAVIGATION_MODE -> NavigationModeContent(state, viewModel)
      SettingsRoute.ABOUT_DEVICE -> AboutDeviceContent(
        state = state,
        viewModel = viewModel,
        onRequestRename = { showRenameDialog = true },
      )
      SettingsRoute.DEVELOPER_OPTIONS -> DeveloperOptionsContent(state, viewModel)
    }
  }

  if (showRenameDialog) {
    var nameInput by remember(state.deviceName) { mutableStateOf(state.deviceName) }
    AlertDialog(
      onDismissRequest = { showRenameDialog = false },
      title = { Text("Device name") },
      text = {
        OutlinedTextField(
          value = nameInput,
          onValueChange = { nameInput = it },
          singleLine = true,
          label = { Text("Name") },
        )
      },
      confirmButton = {
        TextButton(onClick = {
          viewModel.updateDeviceName(nameInput)
          showRenameDialog = false
        }) {
          Text("OK")
        }
      },
      dismissButton = {
        TextButton(onClick = { showRenameDialog = false }) {
          Text("Cancel")
        }
      },
    )
  }
}

@Composable
private fun SettingsHomeContent(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  val categories = listOf(
    SettingsCategory(
      route = SettingsRoute.NETWORK,
      title = "Network & internet",
      subtitle = if (state.hasHostInternet) {
        "Wi-Fi • Pixel_5G (Always connected)"
      } else {
        "Wi-Fi • Pixel_5G (Virtual Relay Active)"
      },
      icon = Icons.Rounded.Wifi,
      iconBg = Color(0xFF1A73E8),
    ),
    SettingsCategory(
      route = SettingsRoute.CONNECTED_DEVICES,
      title = "Connected devices",
      subtitle = if (state.bluetoothEnabled) "Bluetooth on" else "Bluetooth off",
      icon = Icons.Rounded.DevicesOther,
      iconBg = Color(0xFF00897B),
    ),
    SettingsCategory(
      route = SettingsRoute.DISPLAY,
      title = "Display",
      subtitle = "Wallpaper, Dark theme (${if (state.darkTheme) "On" else "Off"})",
      icon = Icons.Rounded.Brightness6,
      iconBg = Color(0xFFF9AB00),
    ),
    SettingsCategory(
      route = SettingsRoute.SOUND,
      title = "Sound",
      subtitle = if (state.dndEnabled) "Do Not Disturb is on" else "Volume, Do Not Disturb",
      icon = Icons.AutoMirrored.Rounded.VolumeUp,
      iconBg = Color(0xFF00ACC1),
    ),
    SettingsCategory(
      route = SettingsRoute.BATTERY,
      title = "Battery",
      subtitle = "${state.batteryLevel}% - ${if (state.batteryLevel >= 100) "Fully charged (Always charging)" else "Charging rapidly"}",
      icon = Icons.Rounded.BatteryChargingFull,
      iconBg = Color(0xFF1E8E3E),
    ),
    SettingsCategory(
      route = SettingsRoute.SYSTEM,
      title = "System",
      subtitle = "Gestures, navigation, developer options",
      icon = Icons.Rounded.Info,
      iconBg = Color(0xFF5F6368),
    ),
    SettingsCategory(
      route = SettingsRoute.DEVELOPER_OPTIONS,
      title = "Developer options",
      subtitle = "Smallest width (${state.smallestWidthDp} dp), debugging, restart",
      icon = Icons.Rounded.Code,
      iconBg = Color(0xFF4527A0),
    ),
    SettingsCategory(
      route = SettingsRoute.ABOUT_DEVICE,
      title = "About emulated device",
      subtitle = "Android 10 • 64-bit • 8-Core • 16GB / 192GB",
      icon = Icons.Rounded.PhoneAndroid,
      iconBg = Color(0xFF073042),
    ),
  )

  val filtered = categories.filter {
    state.settingsSearchQuery.isBlank() ||
      it.title.contains(state.settingsSearchQuery, ignoreCase = true) ||
      it.subtitle.contains(state.settingsSearchQuery, ignoreCase = true)
  }

  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    item {
      OutlinedTextField(
        value = state.settingsSearchQuery,
        onValueChange = viewModel::updateSettingsSearch,
        placeholder = { Text("Search settings") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search settings") },
        singleLine = true,
        shape = RoundedCornerShape(50),
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp)
          .testTag("settings_search_input"),
      )
    }

    item {
      // Android 10 Verified Banner
      Card(
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 8.dp)
          .clickable { viewModel.navigateSettings(SettingsRoute.ABOUT_DEVICE) },
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Android,
            contentDescription = "Android 10",
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(30.dp),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Android 10 (API 29) Active",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
              text = "Build ${Android10Specs.BUILD_NUMBER} • Tap to view & launch Easter Egg",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
            )
          }
        }
      }
    }

    items(filtered, key = { it.route.name }) { cat ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable { viewModel.navigateSettings(cat.route) }
          .padding(horizontal = 8.dp, vertical = 14.dp)
          .testTag("settings_row_${cat.route.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(cat.iconBg),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = cat.icon,
            contentDescription = cat.title,
            tint = Color.White,
            modifier = Modifier.size(22.dp),
          )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = cat.title,
            style = MaterialTheme.typography.titleMedium,
          )
          Text(
            text = cat.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun NetworkSettingsContent(state: DeviceUiState, viewModel: DeviceViewModel) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(CircleShape)
              .background(PixelBlue),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Wifi, contentDescription = "Wi-Fi Always Connected", tint = Color.White)
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Pixel_5G • Connected (866 Mbps)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = if (state.hasHostInternet) {
                "Always-On Virtual Wi-Fi • Host link online"
              } else {
                "Host device Wi-Fi lost/offline — Virtual Wi-Fi relay active"
              },
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
            )
          }
        }
      }
    }
    item {
      SettingsSwitchRow(
        title = "Wi-Fi (Always Connected)",
        subtitle = "Stays connected to Pixel_5G even when the real device loses Wi-Fi",
        checked = true,
        onCheckedChange = { viewModel.toggleWifi() },
        testTag = "settings_wifi_switch",
      )
      SettingsInfoRow(
        title = "Host device radio status",
        subtitle = if (state.hasHostInternet) "Connected to real network" else "Offline / No host Wi-Fi (Virtual bridge active)",
      )
      SettingsInfoRow(
        title = "Mobile network",
        subtitle = if (state.airplaneMode) "Disabled in Airplane mode (Wi-Fi stays on)" else "5G / LTE • Android Virtual Carrier",
      )
      SettingsSwitchRow(
        title = "Airplane mode",
        subtitle = "Disables cellular & Bluetooth while keeping Virtual Wi-Fi connected",
        checked = state.airplaneMode,
        onCheckedChange = { viewModel.toggleAirplaneMode() },
        testTag = "settings_airplane_switch",
      )
    }
  }
}

@Composable
private fun ConnectedDevicesContent(state: DeviceUiState, viewModel: DeviceViewModel) {
  LazyColumn(contentPadding = PaddingValues(16.dp)) {
    item {
      SettingsSwitchRow(
        title = "Bluetooth",
        subtitle = if (state.bluetoothEnabled) "Visible as ${state.deviceName}" else "Turned off",
        checked = state.bluetoothEnabled,
        onCheckedChange = { viewModel.toggleBluetooth() },
        testTag = "settings_bt_switch",
      )
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = "Previously connected devices",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      )
      SettingsInfoRow(title = "Pixel Buds", subtitle = "Saved • Tap to connect", icon = Icons.Rounded.Bluetooth)
      SettingsInfoRow(title = "Android Studio Host", subtitle = "Virtual Bridge • Active", icon = Icons.Rounded.DevicesOther)
    }
  }
}

@Composable
private fun DisplaySettingsContent(state: DeviceUiState, viewModel: DeviceViewModel) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text(
        text = "Brightness level",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(horizontal = 8.dp),
      )
      Slider(
        value = state.brightness,
        onValueChange = viewModel::setBrightness,
        valueRange = 0.25f..1.0f,
      )
    }
    item {
      SettingsSwitchRow(
        title = "Dark theme",
        subtitle = "Android 10 system-wide dark appearance",
        checked = state.darkTheme,
        onCheckedChange = { viewModel.toggleDarkTheme() },
        testTag = "settings_dark_theme_switch",
      )
      SettingsSwitchRow(
        title = "Auto-rotate screen",
        subtitle = "Rotate display when device orientation changes",
        checked = state.autoRotate,
        onCheckedChange = { viewModel.toggleAutoRotate() },
      )
    }
    item {
      Text(
        text = "Wallpaper",
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
      LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 4.dp),
      ) {
        items(WallpaperOption.entries) { option ->
          val selected = state.wallpaper == option
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .width(120.dp)
              .clip(RoundedCornerShape(16.dp))
              .clickable { viewModel.selectWallpaper(option) }
              .padding(4.dp)
              .testTag("wallpaper_option_${option.id}"),
          ) {
            Image(
              painter = painterResource(id = option.drawableRes),
              contentDescription = option.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 16f)
                .clip(RoundedCornerShape(14.dp))
                .then(
                  if (selected) Modifier.border(3.dp, PixelBlue, RoundedCornerShape(14.dp))
                  else Modifier
                ),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = option.title,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SoundSettingsContent(state: DeviceUiState, viewModel: DeviceViewModel) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      Text("Media volume", style = MaterialTheme.typography.titleMedium)
      Slider(value = state.mediaVolume, onValueChange = { viewModel.updateVolumes(media = it) })
      Text("Ring & notification volume", style = MaterialTheme.typography.titleMedium)
      Slider(value = state.ringVolume, onValueChange = { viewModel.updateVolumes(ring = it) })
      Text("Alarm volume", style = MaterialTheme.typography.titleMedium)
      Slider(value = state.alarmVolume, onValueChange = { viewModel.updateVolumes(alarm = it) })
      HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
      SettingsSwitchRow(
        title = "Do Not Disturb",
        subtitle = "Mute notifications and calls",
        checked = state.dndEnabled,
        onCheckedChange = { viewModel.toggleDnd() },
      )
    }
  }
}

@Composable
private fun BatterySettingsContent(state: DeviceUiState, viewModel: DeviceViewModel) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "${state.batteryLevel}%",
              style = MaterialTheme.typography.displayMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
              imageVector = Icons.Rounded.BatteryChargingFull,
              contentDescription = "Charging",
              tint = AndroidGreen,
              modifier = Modifier.size(32.dp),
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = if (state.batteryLevel >= 100) {
              "Charged • Always connected to AC power"
            } else {
              "Charging rapidly • Always charging (${100 - state.batteryLevel}% to full)"
            },
            style = MaterialTheme.typography.bodyLarge,
          )
        }
      }
    }
    item {
      SettingsInfoRow(
        title = "Power source",
        subtitle = "AC Charger (Always Charging enabled)",
        icon = Icons.Rounded.BatteryChargingFull,
      )
      SettingsSwitchRow(
        title = "Battery Saver",
        subtitle = "Limits background activity and enables Dark theme optimizations",
        checked = state.batterySaver,
        onCheckedChange = { viewModel.toggleBatterySaver() },
      )
    }
  }
}

@Composable
private fun SystemSettingsContent(state: DeviceUiState, viewModel: DeviceViewModel) {
  LazyColumn(contentPadding = PaddingValues(16.dp)) {
    item {
      SettingsNavRow(
        title = "System navigation",
        subtitle = state.navigationMode.label,
        icon = Icons.Rounded.SwipeUp,
        onClick = { viewModel.navigateSettings(SettingsRoute.NAVIGATION_MODE) },
        testTag = "settings_system_navigation_row",
      )
      SettingsInfoRow(
        title = "Languages & input",
        subtitle = "English (United States)",
      )
      SettingsInfoRow(
        title = "Date & time",
        subtitle = "Automatic network-provided time",
      )
      SettingsNavRow(
        title = "Developer options",
        subtitle = "Smallest width: ${state.smallestWidthDp} dp • Debugging",
        icon = Icons.Rounded.Code,
        onClick = { viewModel.navigateSettings(SettingsRoute.DEVELOPER_OPTIONS) },
        testTag = "settings_developer_options_row",
      )
      SettingsNavRow(
        title = "Restart device",
        subtitle = "Reboot Android 10 virtual system",
        icon = Icons.Rounded.RestartAlt,
        onClick = { viewModel.restartDevice() },
        testTag = "settings_system_restart_row",
      )
    }
  }
}

@Composable
private fun NavigationModeContent(state: DeviceUiState, viewModel: DeviceViewModel) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    items(NavigationMode.entries) { mode ->
      val selected = state.navigationMode == mode
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { viewModel.setNavigationMode(mode) }
          .testTag("nav_mode_${mode.name.lowercase()}"),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          RadioButton(
            selected = selected,
            onClick = { viewModel.setNavigationMode(mode) },
          )
          Spacer(modifier = Modifier.width(8.dp))
          Column {
            Text(text = mode.label, style = MaterialTheme.typography.titleMedium)
            Text(
              text = mode.description,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AboutDeviceContent(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
  onRequestRename: () -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    item {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 12.dp),
      ) {
        Row(
          modifier = Modifier.padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Android,
            contentDescription = "Android 10",
            tint = AndroidGreen,
            modifier = Modifier.size(44.dp),
          )
          Spacer(modifier = Modifier.width(14.dp))
          Column {
            Text(
              text = "Android ${Android10Specs.ANDROID_VERSION}",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "API Level ${Android10Specs.API_LEVEL} • ${Android10Specs.CODENAME}",
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }
    }

    item {
      SettingsInfoRow(
        title = "Device name",
        subtitle = state.deviceName,
        onClick = onRequestRename,
      )
      SettingsInfoRow(
        title = "Android version",
        subtitle = "${Android10Specs.ANDROID_VERSION} (Tap 4x for Easter Egg)",
        onClick = { viewModel.onAndroidVersionRowTapped() },
        testTag = "about_android_version_row",
      )
      SettingsInfoRow(
        title = "API level",
        subtitle = "${Android10Specs.API_LEVEL} (${Android10Specs.CODENAME})",
      )
      SettingsInfoRow(
        title = "System architecture",
        subtitle = Android10Specs.BITNESS,
      )
      SettingsInfoRow(
        title = "Processor (CPU)",
        subtitle = Android10Specs.CPU_CORES,
      )
      SettingsInfoRow(
        title = "Memory (RAM)",
        subtitle = Android10Specs.RAM_SPEC,
      )
      SettingsInfoRow(
        title = "Internal storage (ROM)",
        subtitle = Android10Specs.STORAGE_SPEC,
      )
      SettingsInfoRow(
        title = "Android security patch level",
        subtitle = Android10Specs.SECURITY_PATCH,
      )
      SettingsInfoRow(
        title = "Baseband version",
        subtitle = Android10Specs.BASEBAND,
      )
      SettingsInfoRow(
        title = "Kernel version",
        subtitle = Android10Specs.KERNEL_VERSION,
      )
      SettingsInfoRow(
        title = "Build number",
        subtitle = Android10Specs.BUILD_NUMBER,
        onClick = { viewModel.onBuildNumberRowTapped() },
        testTag = "about_build_number_row",
      )

      HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

      Text(
        text = "Host Hardware Runtime",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
      Text(
        text = "Host Model: ${Build.MANUFACTURER} ${Build.MODEL}\nHost OS: Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})\nABI: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"}",
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      )
    }
  }
}

@Composable
private fun DeveloperOptionsContent(state: DeviceUiState, viewModel: DeviceViewModel) {
  var showWidthDialog by remember { mutableStateOf(false) }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 8.dp),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Developer options enabled",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Current Smallest width: ${state.smallestWidthDp} dp • Scale ${String.format(java.util.Locale.US, "%.2fx", 411f / state.smallestWidthDp)}",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
    }

    item {
      Text(
        text = "Drawing & Display Width",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
      SettingsInfoRow(
        title = "Smallest width",
        subtitle = "${state.smallestWidthDp} dp (Tap to enter width or pick preset)",
        onClick = { showWidthDialog = true },
        testTag = "dev_smallest_width_row",
      )
      Slider(
        value = state.smallestWidthDp.toFloat(),
        onValueChange = { viewModel.setSmallestWidthDp(it.toInt()) },
        valueRange = 300f..720f,
        modifier = Modifier
          .padding(horizontal = 8.dp)
          .testTag("dev_smallest_width_slider"),
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(320, 411, 520, 600).forEach { dp ->
          FilterChip(
            selected = state.smallestWidthDp == dp,
            onClick = { viewModel.setSmallestWidthDp(dp) },
            label = { Text("${dp}dp") },
            modifier = Modifier.testTag("dev_width_preset_$dp"),
          )
        }
      }
    }

    item {
      HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
      Text(
        text = "Debugging & Input",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
      SettingsSwitchRow(
        title = "USB debugging",
        subtitle = "Debug mode when USB is connected (ADB API 29)",
        checked = state.usbDebugging,
        onCheckedChange = { viewModel.toggleDevFlag(usbDebug = !state.usbDebugging) },
      )
      SettingsSwitchRow(
        title = "Show taps",
        subtitle = "Show visual feedback for taps",
        checked = state.showTouches,
        onCheckedChange = { viewModel.toggleDevFlag(showTouches = !state.showTouches) },
      )
      SettingsSwitchRow(
        title = "Show layout bounds",
        subtitle = "Show debug border outlines around system shell",
        checked = state.showLayoutBounds,
        onCheckedChange = { viewModel.toggleDevFlag(layoutBounds = !state.showLayoutBounds) },
      )
      SettingsInfoRow(
        title = "Window animation scale",
        subtitle = "Animation scale ${state.animationScale} (Tap to cycle)",
        onClick = {
          val scales = listOf("0.5x", "1x", "1.5x", "Off")
          val next = scales[(scales.indexOf(state.animationScale) + 1) % scales.size]
          viewModel.toggleDevFlag(animationScale = next)
        },
      )
    }

    item {
      HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
      Text(
        text = "Apps",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      )
      SettingsSwitchRow(
        title = "Force allow apps on external",
        subtitle = "Makes any app eligible to be written to external storage, regardless of manifest values",
        checked = state.forceAllowAppsOnExternal,
        onCheckedChange = { viewModel.setForceAllowAppsOnExternal(it) },
        testTag = "dev_force_external_switch",
      )
      SettingsSwitchRow(
        title = "Force activities to be resizable",
        subtitle = "Make all activities resizable for multi-window, regardless of manifest values",
        checked = state.forceActivitiesResizable,
        onCheckedChange = { viewModel.setForceActivitiesResizable(it) },
        testTag = "dev_force_resizable_switch",
      )
      SettingsSwitchRow(
        title = "Enable freeform windows",
        subtitle = "Allow apps to open in movable, resizable freeform windows",
        checked = state.enableFreeformWindows,
        onCheckedChange = { viewModel.setEnableFreeformWindows(it) },
        testTag = "dev_enable_freeform_switch",
      )
      SettingsSwitchRow(
        title = "Force desktop mode",
        subtitle = "Force experimental Android 10 desktop mode with taskbar",
        checked = state.forceDesktopMode,
        onCheckedChange = { viewModel.setForceDesktopMode(it) },
        testTag = "dev_force_desktop_switch",
      )
    }

    item {
      HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
      Button(
        onClick = { viewModel.restartDevice() },
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp)
          .testTag("dev_restart_device_button"),
      ) {
        Icon(Icons.Rounded.RestartAlt, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Restart Android 10 Device")
      }
    }
  }

  if (showWidthDialog) {
    var widthText by remember(state.smallestWidthDp) { mutableStateOf(state.smallestWidthDp.toString()) }
    AlertDialog(
      onDismissRequest = { showWidthDialog = false },
      title = { Text("Smallest width") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Set virtual display width in dp (300 – 720). Higher values fit more content; lower values enlarge UI.",
            style = MaterialTheme.typography.bodyMedium,
          )
          OutlinedTextField(
            value = widthText,
            onValueChange = { input -> widthText = input.filter { it.isDigit() } },
            label = { Text("Width (dp)") },
            singleLine = true,
            modifier = Modifier.testTag("dev_width_input"),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            val parsed = widthText.toIntOrNull()
            if (parsed != null) {
              viewModel.setSmallestWidthDp(parsed)
            }
            showWidthDialog = false
          },
          modifier = Modifier.testTag("dev_width_ok_button"),
        ) {
          Text("OK")
        }
      },
      dismissButton = {
        TextButton(onClick = { showWidthDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun SettingsSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String? = null,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable { onCheckedChange(!checked) }
      .padding(horizontal = 8.dp, vertical = 12.dp)
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}

@Composable
private fun SettingsInfoRow(
  title: String,
  subtitle: String,
  icon: ImageVector? = null,
  onClick: (() -> Unit)? = null,
  testTag: String? = null,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
      .padding(horizontal = 8.dp, vertical = 12.dp)
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (icon != null) {
      Icon(
        imageVector = icon,
        contentDescription = title,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(22.dp),
      )
      Spacer(modifier = Modifier.width(14.dp))
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(text = title, style = MaterialTheme.typography.titleMedium)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SettingsNavRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
) {
  SettingsInfoRow(
    title = title,
    subtitle = subtitle,
    icon = icon,
    onClick = onClick,
    testTag = testTag,
  )
}

private data class SettingsCategory(
  val route: SettingsRoute,
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val iconBg: Color,
)
