package com.example.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DeviceUiState
import com.example.ui.theme.AndroidGreen

@Composable
fun Android10StatusBar(
  state: DeviceUiState,
  onPullDownQuickSettings: () -> Unit,
  modifier: Modifier = Modifier,
  forceLightContent: Boolean = false,
) {
  val contentColor = if (forceLightContent || state.darkTheme) Color.White else MaterialTheme.colorScheme.onSurface
  val barBg = if (forceLightContent) {
    Color.Black.copy(alpha = 0.22f)
  } else {
    Color.Transparent
  }

  Row(
    modifier = modifier
      .fillMaxWidth()
      .height(36.dp)
      .background(barBg)
      .pointerInput(Unit) {
        detectVerticalDragGestures { _, dragAmount ->
          if (dragAmount > 12f) onPullDownQuickSettings()
        }
      }
      .clickable(onClick = onPullDownQuickSettings)
      .padding(horizontal = 16.dp)
      .testTag("status_bar"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = state.statusTime,
        color = contentColor,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = "Android 10",
        color = if (forceLightContent) AndroidGreen else MaterialTheme.colorScheme.primary,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .background(contentColor.copy(alpha = 0.14f))
          .padding(horizontal = 6.dp, vertical = 1.dp),
      )
    }

    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (state.dndEnabled) {
        Icon(
          imageVector = Icons.Rounded.DoNotDisturbOn,
          contentDescription = "Do Not Disturb active",
          tint = contentColor,
          modifier = Modifier.size(14.dp),
        )
      }
      if (state.bluetoothEnabled && !state.airplaneMode) {
        Icon(
          imageVector = Icons.Rounded.Bluetooth,
          contentDescription = "Bluetooth on",
          tint = contentColor,
          modifier = Modifier.size(14.dp),
        )
      }
      Icon(
        imageVector = Icons.Rounded.Wifi,
        contentDescription = "Wi-Fi always connected",
        tint = contentColor,
        modifier = Modifier.size(15.dp),
      )
      if (state.airplaneMode) {
        Icon(
          imageVector = Icons.Rounded.AirplanemodeActive,
          contentDescription = "Airplane mode on",
          tint = contentColor,
          modifier = Modifier.size(14.dp),
        )
      } else {
        Icon(
          imageVector = Icons.Rounded.SignalCellularAlt,
          contentDescription = "LTE signal full",
          tint = contentColor,
          modifier = Modifier.size(15.dp),
        )
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.BatteryChargingFull,
          contentDescription = "Charging ${state.batteryLevel} percent",
          tint = when {
            state.batterySaver -> Color(0xFFFFB300)
            forceLightContent || state.darkTheme -> AndroidGreen
            else -> Color(0xFF1E8E3E)
          },
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = "${state.batteryLevel}%",
          color = contentColor,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        )
      }
    }
  }
}
