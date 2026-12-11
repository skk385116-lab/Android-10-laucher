package com.example.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.VirtualApp
import com.example.ui.DeviceUiState

@Composable
fun RecentsScreen(
  state: DeviceUiState,
  onSelectApp: (VirtualApp) -> Unit,
  onDismissApp: (VirtualApp) -> Unit,
  onClearAll: () -> Unit,
  onCloseRecents: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.72f))
      .clickable(onClick = onCloseRecents)
      .testTag("recents_screen"),
    contentAlignment = Alignment.Center,
  ) {
    if (state.recentApps.isEmpty()) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
          imageVector = Icons.Rounded.LayersClear,
          contentDescription = "No recent apps",
          tint = Color.White.copy(alpha = 0.8f),
          modifier = Modifier.size(48.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "No recent items",
          color = Color.White,
          style = MaterialTheme.typography.titleMedium,
        )
      }
    } else {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(vertical = 28.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = "Recent apps",
          color = Color.White.copy(alpha = 0.9f),
          style = MaterialTheme.typography.titleMedium,
        )

        LazyRow(
          contentPadding = PaddingValues(horizontal = 36.dp),
          horizontalArrangement = Arrangement.spacedBy(20.dp),
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(vertical = 24.dp),
        ) {
          items(state.recentApps, key = { it.id }) { app ->
            Column(
              modifier = Modifier
                .width(240.dp)
                .fillMaxHeight(),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(bottom = 8.dp),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(28.dp)
                      .clip(CircleShape)
                      .background(app.accentColor),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = app.icon,
                      contentDescription = app.title,
                      tint = Color.White,
                      modifier = Modifier.size(16.dp),
                    )
                  }
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = app.title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                  )
                }
                IconButton(
                  onClick = { onDismissApp(app) },
                  modifier = Modifier.size(48.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close ${app.title}",
                    tint = Color.White,
                  )
                }
              }

              Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                  containerColor = if (state.darkTheme) Color(0xFF1E1F22) else Color.White
                ),
                modifier = Modifier
                  .fillMaxSize()
                  .clickable { onSelectApp(app) }
                  .testTag("recent_card_${app.id}"),
              ) {
                Box(
                  modifier = Modifier.fillMaxSize(),
                  contentAlignment = Alignment.Center,
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                      modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(app.accentColor.copy(alpha = 0.16f)),
                      contentAlignment = Alignment.Center,
                    ) {
                      Icon(
                        imageVector = app.icon,
                        contentDescription = app.title,
                        tint = app.accentColor,
                        modifier = Modifier.size(38.dp),
                      )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                      text = app.title,
                      style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "Tap to resume",
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      style = MaterialTheme.typography.bodyMedium,
                    )
                  }
                }
              }
            }
          }
        }

        Button(
          onClick = onClearAll,
          colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.18f),
            contentColor = Color.White,
          ),
          shape = RoundedCornerShape(50),
          modifier = Modifier.testTag("clear_recents_button"),
        ) {
          Text("Clear all")
        }
      }
    }
  }
}
