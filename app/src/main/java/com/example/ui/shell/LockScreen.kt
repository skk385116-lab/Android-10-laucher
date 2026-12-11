package com.example.ui.shell

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.DeviceUiState
import com.example.ui.theme.AndroidGreen

@Composable
fun Android10LockScreen(
  state: DeviceUiState,
  onUnlock: () -> Unit,
  onPullQuickSettings: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .pointerInput(Unit) {
        detectVerticalDragGestures { _, dragAmount ->
          if (dragAmount < -24f) onUnlock()
          else if (dragAmount > 24f) onPullQuickSettings()
        }
      }
  ) {
    Image(
      painter = painterResource(id = state.wallpaper.drawableRes),
      contentDescription = "Android 10 Lock Screen Wallpaper",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )

    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              Color.Black.copy(alpha = 0.45f),
              Color.Black.copy(alpha = 0.25f),
              Color.Black.copy(alpha = 0.65f),
            )
          )
        )
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 24.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 36.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Lock,
          contentDescription = "Device locked",
          tint = Color.White.copy(alpha = 0.9f),
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
          text = state.statusTime,
          color = Color.White,
          fontSize = 72.sp,
          fontWeight = FontWeight.Light,
          style = MaterialTheme.typography.displayLarge,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = state.lockDate,
            color = Color.White.copy(alpha = 0.92f),
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(modifier = Modifier.width(10.dp))
          Icon(
            imageVector = Icons.Rounded.WbSunny,
            contentDescription = "Sunny",
            tint = Color(0xFFFFD54F),
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "72°F",
            color = Color.White.copy(alpha = 0.92f),
            style = MaterialTheme.typography.titleMedium,
          )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
          color = Color.Black.copy(alpha = 0.38f),
          shape = RoundedCornerShape(50),
        ) {
          Text(
            text = "Android 10 • API Level 29 • Quince Tart",
            color = AndroidGreen,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
          )
        }
      }

      // Lock screen notifications preview
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        state.notifications.take(2).forEach { notif ->
          Card(
            colors = CardDefaults.cardColors(
              containerColor = Color(0xFF1D222B).copy(alpha = 0.85f)
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .fillMaxWidth()
              .clickable(onClick = onUnlock),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = notif.targetApp.icon,
                contentDescription = notif.appName,
                tint = notif.targetApp.accentColor,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = notif.title,
                  color = Color.White,
                  style = MaterialTheme.typography.labelLarge,
                )
                Text(
                  text = notif.body,
                  color = Color(0xFFBDC1C6),
                  style = MaterialTheme.typography.bodyMedium,
                  maxLines = 1,
                )
              }
            }
          }
        }
      }

      // Unlock action
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(bottom = 12.dp),
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onUnlock)
            .testTag("unlock_button"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Fingerprint,
            contentDescription = stringResource(R.string.cd_unlock_device),
            tint = Color.White,
            modifier = Modifier.size(34.dp),
          )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Tap or swipe up to unlock",
          color = Color.White.copy(alpha = 0.85f),
          style = MaterialTheme.typography.labelMedium,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.testTag("lockscreen_charging_status"),
        ) {
          Icon(
            imageVector = Icons.Rounded.BatteryChargingFull,
            contentDescription = "Charging",
            tint = AndroidGreen,
            modifier = Modifier.size(15.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (state.batteryLevel >= 100) {
              "Charged • 100% • AC Power"
            } else {
              "Charging rapidly • ${state.batteryLevel}%"
            },
            color = AndroidGreen,
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }
  }
}
