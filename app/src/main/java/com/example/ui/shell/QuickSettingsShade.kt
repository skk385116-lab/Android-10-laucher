package com.example.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwipeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.NavigationMode
import com.example.model.VirtualApp
import com.example.ui.DeviceUiState
import com.example.ui.theme.PixelBlue
import com.example.ui.theme.PixelBlueLight

@Composable
fun QuickSettingsShade(
  state: DeviceUiState,
  onDismiss: () -> Unit,
  onToggleExpanded: () -> Unit,
  onToggleWifi: () -> Unit,
  onToggleBluetooth: () -> Unit,
  onToggleDnd: () -> Unit,
  onToggleFlashlight: () -> Unit,
  onToggleAutoRotate: () -> Unit,
  onToggleBatterySaver: () -> Unit,
  onToggleDarkTheme: () -> Unit,
  onToggleAirplane: () -> Unit,
  onToggleNavMode: () -> Unit,
  onBrightnessChange: (Float) -> Unit,
  onOpenSettings: () -> Unit,
  onOpenPowerMenu: () -> Unit,
  onRestartDevice: () -> Unit,
  onNotificationClick: (VirtualApp) -> Unit,
  onDismissNotification: (String) -> Unit,
  onClearAllNotifications: () -> Unit,
) {
  val shadeSurface = if (state.darkTheme) Color(0xFF14161A) else Color(0xFF1D222B)
  val cardSurface = if (state.darkTheme) Color(0xFF22252A) else Color(0xFFFFFFFF)
  val cardText = if (state.darkTheme) Color(0xFFE8EAED) else Color(0xFF202124)
  val cardSubText = if (state.darkTheme) Color(0xFF9AA0A6) else Color(0xFF5F6368)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.55f))
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onDismiss,
      )
      .testTag("quick_settings_shade")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = {},
        )
    ) {
      Surface(
        color = shadeSurface,
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
          // Top header
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column {
              Text(
                text = "${state.statusTime} • ${state.lockDate}",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = "Android 10 • API 29 • Charging ${state.batteryLevel}%",
                color = Color(0xFF9AA0A6),
                style = MaterialTheme.typography.labelSmall,
              )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = onRestartDevice,
                modifier = Modifier.testTag("qs_restart_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.RestartAlt,
                  contentDescription = "Restart device",
                  tint = Color.White,
                )
              }
              IconButton(
                onClick = onOpenPowerMenu,
                modifier = Modifier.testTag("qs_power_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PowerSettingsNew,
                  contentDescription = "Power menu",
                  tint = Color.White,
                )
              }
              IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("qs_settings_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Settings,
                  contentDescription = "Open Settings",
                  tint = Color.White,
                )
              }
              IconButton(
                onClick = onToggleExpanded,
                modifier = Modifier.testTag("qs_expand_button"),
              ) {
                Icon(
                  imageVector = if (state.isQuickSettingsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                  contentDescription = "Expand Quick Settings",
                  tint = Color.White,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Brightness slider
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.BrightnessMedium,
              contentDescription = "Screen brightness",
              tint = PixelBlueLight,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Slider(
              value = state.brightness,
              onValueChange = onBrightnessChange,
              valueRange = 0.25f..1.0f,
              colors = SliderDefaults.colors(
                thumbColor = PixelBlueLight,
                activeTrackColor = PixelBlueLight,
                inactiveTrackColor = Color.White.copy(alpha = 0.2f),
              ),
              modifier = Modifier
                .weight(1f)
                .testTag("qs_brightness_slider"),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Row 1 tiles (always visible)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            QsTile(
              icon = Icons.Rounded.Wifi,
              label = "Pixel_5G\nAlways On",
              active = true,
              onClick = onToggleWifi,
              testTag = "qs_tile_wifi",
            )
            QsTile(
              icon = Icons.Rounded.Bluetooth,
              label = "Bluetooth",
              active = state.bluetoothEnabled,
              onClick = onToggleBluetooth,
              testTag = "qs_tile_bluetooth",
            )
            QsTile(
              icon = Icons.Rounded.DoNotDisturbOn,
              label = "Do Not\nDisturb",
              active = state.dndEnabled,
              onClick = onToggleDnd,
              testTag = "qs_tile_dnd",
            )
          }

          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
          ) {
            QsTile(
              icon = Icons.Rounded.FlashlightOn,
              label = "Flashlight",
              active = state.flashlightOn,
              onClick = onToggleFlashlight,
              testTag = "qs_tile_flashlight",
            )
            QsTile(
              icon = Icons.Rounded.DarkMode,
              label = "Dark theme",
              active = state.darkTheme,
              onClick = onToggleDarkTheme,
              testTag = "qs_tile_dark_theme",
            )
            QsTile(
              icon = Icons.Rounded.BatterySaver,
              label = "Battery\nSaver",
              active = state.batterySaver,
              onClick = onToggleBatterySaver,
              testTag = "qs_tile_battery_saver",
            )
          }

          AnimatedVisibility(
            visible = state.isQuickSettingsExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
          ) {
            Column {
              Spacer(modifier = Modifier.height(12.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
              ) {
                QsTile(
                  icon = Icons.Rounded.ScreenRotation,
                  label = "Auto-rotate",
                  active = state.autoRotate,
                  onClick = onToggleAutoRotate,
                  testTag = "qs_tile_rotate",
                )
                QsTile(
                  icon = Icons.Rounded.AirplanemodeActive,
                  label = "Airplane\nmode",
                  active = state.airplaneMode,
                  onClick = onToggleAirplane,
                  testTag = "qs_tile_airplane",
                )
                QsTile(
                  icon = Icons.Rounded.SwipeUp,
                  label = if (state.navigationMode == NavigationMode.GESTURE) "Gesture\nnav" else "3-button\nnav",
                  active = state.navigationMode == NavigationMode.GESTURE,
                  onClick = onToggleNavMode,
                  testTag = "qs_tile_nav_mode",
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))
          Box(
            modifier = Modifier
              .align(Alignment.CenterHorizontally)
              .width(38.dp)
              .height(4.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.35f))
              .clickable(onClick = onDismiss)
          )
        }
      }

      // Notifications area
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f, fill = false)
          .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(state.notifications, key = { it.id }) { notif ->
          Card(
            colors = CardDefaults.cardColors(containerColor = cardSurface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onNotificationClick(notif.targetApp) }
              .testTag("notification_card_${notif.id}"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(notif.targetApp.accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = notif.targetApp.icon,
                  contentDescription = notif.appName,
                  tint = notif.targetApp.accentColor,
                  modifier = Modifier.size(20.dp),
                )
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = "${notif.appName} • ${notif.timeLabel}",
                    color = cardSubText,
                    style = MaterialTheme.typography.labelSmall,
                  )
                }
                Text(
                  text = notif.title,
                  color = cardText,
                  style = MaterialTheme.typography.titleMedium,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Text(
                  text = notif.body,
                  color = cardSubText,
                  style = MaterialTheme.typography.bodyMedium,
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              IconButton(
                onClick = { onDismissNotification(notif.id) },
                modifier = Modifier.size(48.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Dismiss notification",
                  tint = cardSubText,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
        if (state.notifications.isNotEmpty()) {
          item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
              TextButton(
                onClick = onClearAllNotifications,
                modifier = Modifier.testTag("clear_all_notifications_button"),
              ) {
                Text(
                  text = "Clear all",
                  color = Color.White,
                  fontWeight = FontWeight.Medium,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun QsTile(
  icon: ImageVector,
  label: String,
  active: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(92.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 6.dp)
      .testTag(testTag),
  ) {
    Box(
      modifier = Modifier
        .size(48.dp)
        .clip(CircleShape)
        .background(if (active) PixelBlue else Color(0xFF313640)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label.replace("\n", " "),
        tint = if (active) Color.White else Color(0xFFBDC1C6),
        modifier = Modifier.size(22.dp),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = label,
      color = if (active) Color.White else Color(0xFF9AA0A6),
      style = MaterialTheme.typography.labelSmall,
      textAlign = TextAlign.Center,
      maxLines = 2,
      lineHeight = MaterialTheme.typography.labelSmall.lineHeight,
    )
  }
}
