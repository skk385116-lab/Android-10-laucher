package com.example.ui.apps

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Android10Specs
import com.example.model.VirtualApp
import com.example.model.VirtualFileItem
import com.example.model.WallpaperOption
import com.example.ui.DeviceUiState
import com.example.ui.DeviceViewModel
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotosAppScreen(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  var previewOption by remember { mutableStateOf<WallpaperOption?>(null) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("photos_app"),
  ) {
    TopAppBar(title = { Text("Photos & Wallpapers", style = MaterialTheme.typography.headlineSmall) })

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        Text(
          text = "Pixel Android 10 Collection",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      items(WallpaperOption.entries) { option ->
        val isActive = state.wallpaper == option
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { previewOption = option },
        ) {
          Column {
            Image(
              painter = painterResource(id = option.drawableRes),
              contentDescription = option.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(option.title, style = MaterialTheme.typography.titleMedium)
                Text(
                  option.subtitle,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Button(onClick = { viewModel.selectWallpaper(option) }) {
                if (isActive) {
                  Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Active")
                } else {
                  Text("Set Wallpaper")
                }
              }
            }
          }
        }
      }
    }
  }

  previewOption?.let { option ->
    AlertDialog(
      onDismissRequest = { previewOption = null },
      title = { Text(option.title) },
      text = {
        Image(
          painter = painterResource(id = option.drawableRes),
          contentDescription = option.title,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(9f / 14f)
            .clip(RoundedCornerShape(16.dp)),
        )
      },
      confirmButton = {
        Button(onClick = {
          viewModel.selectWallpaper(option)
          previewOption = null
        }) {
          Text("Apply Wallpaper")
        }
      },
      dismissButton = {
        TextButton(onClick = { previewOption = null }) { Text("Close") }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilesAppScreen(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  var previewFile by remember { mutableStateOf<VirtualFileItem?>(null) }
  val folders = listOf("All", "Documents", "Pictures", "Download", "Android")
  val filtered = state.virtualFiles.filter {
    state.selectedFolder == "All" || it.folder == state.selectedFolder
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("files_app"),
  ) {
    TopAppBar(title = { Text("Files", style = MaterialTheme.typography.headlineSmall) })

    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.Storage, contentDescription = null, tint = PixelBlue)
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text("/storage/emulated/0", fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.labelLarge)
            Text(Android10Specs.STORAGE_SPEC, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(folders) { folder ->
          FilterChip(
            selected = state.selectedFolder == folder,
            onClick = { viewModel.selectFolder(folder) },
            label = { Text(folder) },
          )
        }
      }
    }

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(filtered, key = { it.id }) { file ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { previewFile = file }
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = when (file.type) {
              "Image" -> Icons.Rounded.Image
              "Text", "Config" -> Icons.Rounded.Description
              else -> Icons.Rounded.Folder
            },
            contentDescription = file.type,
            tint = PixelBlue,
            modifier = Modifier.size(28.dp),
          )
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(file.name, style = MaterialTheme.typography.titleMedium)
            Text(
              "${file.folder} • ${file.sizeLabel} • ${file.dateLabel}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }

  previewFile?.let { file ->
    AlertDialog(
      onDismissRequest = { previewFile = null },
      title = { Text(file.name) },
      text = {
        Text(
          text = file.previewText,
          fontFamily = JetBrainsMonoFamily,
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      confirmButton = {
        TextButton(onClick = { previewFile = null }) { Text("Close") }
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceSpecsAppScreen(
  state: DeviceUiState,
  onOpenSettingsAbout: () -> Unit,
  onOpenEasterEgg: () -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("device_specs_app"),
  ) {
    TopAppBar(title = { Text("Android 10 Device Specs", style = MaterialTheme.typography.headlineSmall) })

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = Color(0xFF073042)),
          shape = RoundedCornerShape(22.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(AndroidGreen.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.Android, contentDescription = "Android 10", tint = AndroidGreen, modifier = Modifier.size(34.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
              Text(
                text = "Android ${Android10Specs.ANDROID_VERSION} (${Android10Specs.CODENAME})",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = "API Level ${Android10Specs.API_LEVEL} • Build ${Android10Specs.BUILD_NUMBER}",
                color = AndroidGreen,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          HardwareStatTile("8-Core", "CPU", Modifier.weight(1f))
          HardwareStatTile("16 GB", "RAM", Modifier.weight(1f))
          HardwareStatTile("192 GB", "ROM", Modifier.weight(1f))
          HardwareStatTile("64-Bit", "ABI", Modifier.weight(1f))
        }
      }

      item {
        SpecCard(
          title = "Virtual Device Profile",
          rows = listOf(
            "Device Model" to state.deviceName,
            "Android Version" to Android10Specs.ANDROID_VERSION,
            "API Level" to "${Android10Specs.API_LEVEL}",
            "Architecture" to Android10Specs.BITNESS,
            "Processor" to Android10Specs.CPU_CORES,
            "RAM" to Android10Specs.RAM_SPEC,
            "ROM Storage" to Android10Specs.STORAGE_SPEC,
            "Security Patch" to Android10Specs.SECURITY_PATCH,
            "Build ID" to Android10Specs.BUILD_NUMBER,
          ),
        )
      }

      item {
        SpecCard(
          title = "Host Runtime Environment",
          rows = listOf(
            "Host Hardware" to "${Build.MANUFACTURER} ${Build.MODEL}",
            "Host Android OS" to "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            "Supported ABI" to (Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"),
          ),
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          OutlinedButton(
            onClick = onOpenSettingsAbout,
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("About Phone")
          }
          Button(
            onClick = onOpenEasterEgg,
            modifier = Modifier.weight(1f),
          ) {
            Icon(Icons.Rounded.Memory, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Easter Egg")
          }
        }
      }
    }
  }
}

@Composable
private fun HardwareStatTile(
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    shape = RoundedCornerShape(16.dp),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp, horizontal = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
      )
    }
  }
}

@Composable
private fun SpecCard(title: String, rows: List<Pair<String, String>>) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    shape = RoundedCornerShape(18.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
      rows.forEach { (k, v) ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(text = k, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Spacer(modifier = Modifier.width(12.dp))
          Text(text = v, fontFamily = JetBrainsMonoFamily, style = MaterialTheme.typography.bodyMedium)
        }
      }
    }
  }
}
