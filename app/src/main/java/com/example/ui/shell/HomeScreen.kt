package com.example.ui.shell

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CustomInstalledApp
import com.example.model.VirtualApp
import com.example.ui.DeviceUiState
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.PixelBlue

@Composable
fun Android10HomeScreen(
  state: DeviceUiState,
  onOpenApp: (VirtualApp) -> Unit,
  onOpenCustomApp: (CustomInstalledApp) -> Unit,
  onOpenDrawer: (Boolean) -> Unit,
  onSearchChange: (String) -> Unit,
  onPullQuickSettings: () -> Unit,
  onRestartDevice: () -> Unit,
  onShowToast: (String) -> Unit,
) {
  val homeShortcutApps = listOf(
    VirtualApp.MT_MANAGER,
    VirtualApp.SETTINGS,
    VirtualApp.DEVICE_INFO,
    VirtualApp.CLOCK,
    VirtualApp.CALCULATOR,
    VirtualApp.FILES,
    VirtualApp.EASTER_EGG,
  )
  val dockApps = VirtualApp.entries.filter { it.isDockApp }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .pointerInput(Unit) {
        detectVerticalDragGestures { _, dragAmount ->
          if (dragAmount < -24f) onOpenDrawer(true)
          else if (dragAmount > 24f) onPullQuickSettings()
        }
      }
      .testTag("home_screen")
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // At a Glance Pixel Widget
      val atAGlanceShadow = Shadow(
        color = Color.Black.copy(alpha = 0.55f),
        offset = Offset(0f, 2f),
        blurRadius = 6f,
      )
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp),
      ) {
        Text(
          text = state.lockDate,
          color = Color.White,
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.SemiBold,
            shadow = atAGlanceShadow,
          ),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.WbSunny,
            contentDescription = "Weather",
            tint = Color(0xFFFFD54F),
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "72°F  •  Android 10 (API 29)",
            color = Color.White.copy(alpha = 0.95f),
            style = MaterialTheme.typography.bodyMedium.copy(
              fontWeight = FontWeight.Medium,
              shadow = atAGlanceShadow,
            ),
          )
        }
      }

      // Middle home screen icons grid
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Android 10 System Card Pill
        Surface(
          color = Color(0xFF0F172A).copy(alpha = 0.72f),
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenApp(VirtualApp.DEVICE_INFO) }
            .testTag("home_android10_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(AndroidGreen.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Android,
                contentDescription = "Android 10",
                tint = AndroidGreen,
                modifier = Modifier.size(24.dp),
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = state.deviceName,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
              )
              Text(
                text = "Android 10 • 64-bit • 8-Core • 16GB RAM • 192GB ROM",
                color = Color(0xFFCBD5E1),
                style = MaterialTheme.typography.bodyMedium,
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              color = Color.White.copy(alpha = 0.14f),
              shape = CircleShape,
              modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onRestartDevice)
                .testTag("home_restart_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  imageVector = Icons.Rounded.RestartAlt,
                  contentDescription = "Restart device",
                  tint = Color.White,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = "Restart",
                  color = Color.White,
                  style = MaterialTheme.typography.labelMedium,
                )
              }
            }
          }
        }

        // Home screen app shortcuts (2 rows of 4)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          homeShortcutApps.take(4).forEach { app ->
            HomeAppIcon(app = app, onClick = { onOpenApp(app) })
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.Start,
        ) {
          homeShortcutApps.drop(4).forEach { app ->
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
              HomeAppIcon(app = app, onClick = { onOpenApp(app) })
            }
          }
          Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            HomeActionIcon(
              label = "All Apps",
              icon = Icons.Rounded.Apps,
              tint = Color(0xFF5F6368),
              onClick = { onOpenDrawer(true) },
              testTag = "home_all_apps_button",
            )
          }
        }
      }

      // Bottom Dock & Pixel Search Pill
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Icon(
          imageVector = Icons.Rounded.KeyboardArrowUp,
          contentDescription = stringResource(R.string.cd_app_drawer),
          tint = Color.White.copy(alpha = 0.85f),
          modifier = Modifier
            .size(24.dp)
            .clickable { onOpenDrawer(true) },
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          dockApps.forEach { app ->
            HomeAppIcon(app = app, showLabel = false, onClick = { onOpenApp(app) })
          }
        }
        Spacer(modifier = Modifier.height(14.dp))
        // Android 10 Pixel Search Pill
        Surface(
          color = if (state.darkTheme) Color(0xFF202124).copy(alpha = 0.94f) else Color.White.copy(alpha = 0.94f),
          shape = RoundedCornerShape(50),
          shadowElevation = 4.dp,
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onOpenDrawer(true) }
            .testTag("pixel_search_pill"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.Search,
              contentDescription = "Search apps",
              tint = PixelBlue,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = "Search apps & settings",
              color = if (state.darkTheme) Color(0xFF9AA0A6) else Color(0xFF5F6368),
              style = MaterialTheme.typography.bodyLarge,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = { onShowToast("Voice Assistant ready on Android 10") },
              modifier = Modifier.size(48.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = "Voice search",
                tint = PixelBlue,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }
    }

    // App Drawer Overlay
    AnimatedVisibility(
      visible = state.isAppDrawerOpen,
      enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
      exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut(),
    ) {
      AppDrawerOverlay(
        state = state,
        onSearchChange = onSearchChange,
        onOpenApp = onOpenApp,
        onOpenCustomApp = onOpenCustomApp,
        onClose = { onOpenDrawer(false) },
      )
    }
  }
}

@Composable
private fun HomeAppIcon(
  app: VirtualApp,
  showLabel: Boolean = true,
  onClick: () -> Unit,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(74.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp)
      .testTag("app_icon_${app.id}"),
  ) {
    Box(
      modifier = Modifier
        .size(54.dp)
        .shadow(4.dp, CircleShape)
        .clip(CircleShape)
        .background(Color.White),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(CircleShape)
          .background(app.accentColor),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = app.icon,
          contentDescription = app.title,
          tint = Color.White,
          modifier = Modifier.size(26.dp),
        )
      }
    }
    if (showLabel) {
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = app.title,
        color = Color.White,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
      )
    }
  }
}

@Composable
private fun HomeActionIcon(
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .width(74.dp)
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .padding(vertical = 4.dp)
      .testTag(testTag),
  ) {
    Box(
      modifier = Modifier
        .size(54.dp)
        .shadow(4.dp, CircleShape)
        .clip(CircleShape)
        .background(Color.White.copy(alpha = 0.92f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = tint,
        modifier = Modifier.size(28.dp),
      )
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = label,
      color = Color.White,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun AppDrawerOverlay(
  state: DeviceUiState,
  onSearchChange: (String) -> Unit,
  onOpenApp: (VirtualApp) -> Unit,
  onOpenCustomApp: (CustomInstalledApp) -> Unit,
  onClose: () -> Unit,
) {
  val bg = if (state.darkTheme) Color(0xFF121316).copy(alpha = 0.96f) else Color(0xFFF8F9FA).copy(alpha = 0.96f)
  val textColor = if (state.darkTheme) Color.White else Color(0xFF202124)
  val filtered = state.installedApps
    .filter { it.title.contains(state.drawerSearchQuery, ignoreCase = true) }
    .sortedBy { it.title }
  val filteredCustom = state.customInstalledApps
    .filter { it.appName.contains(state.drawerSearchQuery, ignoreCase = true) }
    .sortedBy { it.appName }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(bg)
      .padding(top = 12.dp, start = 16.dp, end = 16.dp)
      .testTag("app_drawer"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.fillMaxWidth(),
    ) {
      OutlinedTextField(
        value = state.drawerSearchQuery,
        onValueChange = onSearchChange,
        placeholder = { Text("Search apps") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search",
          )
        },
        trailingIcon = {
          if (state.drawerSearchQuery.isNotEmpty()) {
            IconButton(onClick = { onSearchChange("") }) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = if (state.darkTheme) Color(0xFF222429) else Color.White,
          unfocusedContainerColor = if (state.darkTheme) Color(0xFF222429) else Color.White,
        ),
        modifier = Modifier
          .weight(1f)
          .testTag("drawer_search_input"),
      )
      Spacer(modifier = Modifier.width(8.dp))
      IconButton(
        onClick = onClose,
        modifier = Modifier.size(48.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Close app drawer",
          tint = textColor,
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 84.dp),
      contentPadding = PaddingValues(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(filtered, key = { it.id }) { app ->
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onOpenApp(app) }
            .padding(vertical = 8.dp)
            .testTag("drawer_app_${app.id}"),
        ) {
          Box(
            modifier = Modifier
              .size(54.dp)
              .clip(CircleShape)
              .background(app.accentColor),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = app.icon,
              contentDescription = app.title,
              tint = Color.White,
              modifier = Modifier.size(28.dp),
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = app.title,
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
        }
      }

      items(filteredCustom, key = { "custom_${it.id}" }) { customApp ->
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onOpenCustomApp(customApp) }
            .padding(vertical = 8.dp)
            .testTag("drawer_custom_app_${customApp.id}"),
        ) {
          Box(
            modifier = Modifier
              .size(54.dp)
              .clip(CircleShape)
              .background(Color(customApp.accentColorHex)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Android,
              contentDescription = customApp.appName,
              tint = Color.White,
              modifier = Modifier.size(28.dp),
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = customApp.appName,
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}
