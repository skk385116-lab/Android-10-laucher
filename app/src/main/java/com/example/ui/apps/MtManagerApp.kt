package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.SubdirectoryArrowLeft
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VirtualApkCatalog
import com.example.model.VirtualFileItem
import com.example.ui.DeviceUiState
import com.example.ui.DeviceViewModel
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelBlue

@Composable
fun MtManagerAppScreen(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  var editingFile by remember { mutableStateOf<VirtualFileItem?>(null) }
  var inspectingApkFile by remember { mutableStateOf<VirtualFileItem?>(null) }
  var showCreateDialog by remember { mutableStateOf(false) }

  val selectedFile = state.virtualFiles.find { it.id == state.mtSelectedFileId }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(if (state.darkTheme) Color(0xFF101318) else Color(0xFFF3F6FA))
      .testTag("mt_manager_app"),
  ) {
    // Signature MT Manager Top Header
    Surface(
      color = Color(0xFF1565C0),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(
            text = "MT Manager",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Dual-Pane • 192 GB ROM • 64-bit",
            color = Color.White.copy(alpha = 0.85f),
            style = MaterialTheme.typography.labelSmall,
          )
        }
        IconButton(
          onClick = { showCreateDialog = true },
          modifier = Modifier.testTag("mt_create_file_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = "New file", tint = Color.White)
        }
      }
    }

    // Dual-pane side-by-side layout
    Row(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(6.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      MtPaneColumn(
        paneIndex = 0,
        currentPath = state.mtLeftPath,
        isActive = state.mtActivePane == 0,
        selectedFileId = state.mtSelectedFileId,
        files = state.virtualFiles,
        darkTheme = state.darkTheme,
        onActivate = { viewModel.mtSetActivePane(0) },
        onNavigate = { viewModel.mtNavigate(0, it) },
        onSelectFile = { file ->
          viewModel.mtSetActivePane(0)
          viewModel.mtSelectFile(file.id)
        },
        onOpenFile = { file ->
          if (file.type == "APK") inspectingApkFile = file else editingFile = file
        },
        modifier = Modifier.weight(1f),
      )

      MtPaneColumn(
        paneIndex = 1,
        currentPath = state.mtRightPath,
        isActive = state.mtActivePane == 1,
        selectedFileId = state.mtSelectedFileId,
        files = state.virtualFiles,
        darkTheme = state.darkTheme,
        onActivate = { viewModel.mtSetActivePane(1) },
        onNavigate = { viewModel.mtNavigate(1, it) },
        onSelectFile = { file ->
          viewModel.mtSetActivePane(1)
          viewModel.mtSelectFile(file.id)
        },
        onOpenFile = { file ->
          if (file.type == "APK") inspectingApkFile = file else editingFile = file
        },
        modifier = Modifier.weight(1f),
      )
    }

    // MT Manager Bottom Action Bar
    Surface(
      color = if (state.darkTheme) Color(0xFF1A1E26) else Color.White,
      tonalElevation = 4.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MtBottomAction(
          icon = Icons.Rounded.ContentCopy,
          label = if (state.mtActivePane == 0) "Copy →" else "← Copy",
          enabled = selectedFile != null,
          onClick = viewModel::mtCopySelectedToOtherPane,
          testTag = "mt_copy_button",
        )
        MtBottomAction(
          icon = Icons.Rounded.Edit,
          label = if (selectedFile?.type == "APK") "Inspect" else "Editor",
          enabled = selectedFile != null,
          onClick = {
            selectedFile?.let { file ->
              if (file.type == "APK") inspectingApkFile = file else editingFile = file
            }
          },
          testTag = "mt_edit_button",
        )
        MtBottomAction(
          icon = Icons.Rounded.Delete,
          label = "Delete",
          enabled = selectedFile != null,
          onClick = viewModel::mtDeleteSelectedFile,
          testTag = "mt_delete_button",
        )
      }
    }
  }

  // Built-in MT Text Editor Dialog
  editingFile?.let { file ->
    var editorText by remember(file.id) { mutableStateOf(file.previewText) }
    AlertDialog(
      onDismissRequest = { editingFile = null },
      title = { Text("MT Text Editor • ${file.name}") },
      text = {
        OutlinedTextField(
          value = editorText,
          onValueChange = { editorText = it },
          minLines = 5,
          maxLines = 9,
          textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
          modifier = Modifier.fillMaxWidth(),
        )
      },
      confirmButton = {
        Button(onClick = {
          viewModel.mtUpdateFileText(file.id, editorText)
          editingFile = null
        }) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { editingFile = null }) { Text("Close") }
      },
    )
  }

  // MT Manager APK Inspector Dialog (with Install button!)
  inspectingApkFile?.let { file ->
    val pkg = VirtualApkCatalog.findById(file.linkedApkId)
      ?: state.customApkPackages.find { it.id == file.linkedApkId }
    AlertDialog(
      onDismissRequest = { inspectingApkFile = null },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Android, contentDescription = null, tint = AndroidGreen)
          Spacer(modifier = Modifier.width(8.dp))
          Text(file.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "MT APK Structure",
            style = MaterialTheme.typography.labelLarge,
            color = PixelBlue,
          )
          Text(
            text = "├── AndroidManifest.xml\n├── classes.dex (Dalvik 039)\n├── lib/arm64-v8a/libmain.so\n└── resources.arsc",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 12.sp,
          )
          HorizontalDivider()
          Text(
            text = file.previewText,
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      },
      confirmButton = {
        if (pkg != null) {
          Button(
            onClick = {
              inspectingApkFile = null
              viewModel.openApkInstaller(pkg)
            },
            modifier = Modifier.testTag("mt_install_apk_button"),
          ) {
            Text("Install")
          }
        }
      },
      dismissButton = {
        TextButton(onClick = { inspectingApkFile = null }) { Text("Close") }
      },
    )
  }

  // Create New File Dialog
  if (showCreateDialog) {
    var fileName by remember { mutableStateOf("script.sh") }
    var fileContent by remember { mutableStateOf("#!/system/bin/sh\necho \"Android 10 64-bit\"\n") }
    AlertDialog(
      onDismissRequest = { showCreateDialog = false },
      title = { Text("Create File") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = fileName,
            onValueChange = { fileName = it },
            label = { Text("File name") },
            singleLine = true,
          )
          OutlinedTextField(
            value = fileContent,
            onValueChange = { fileContent = it },
            label = { Text("Content") },
            minLines = 3,
          )
        }
      },
      confirmButton = {
        Button(onClick = {
          viewModel.mtCreateFile(fileName, fileContent)
          showCreateDialog = false
        }) {
          Text("Create")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun MtPaneColumn(
  paneIndex: Int,
  currentPath: String,
  isActive: Boolean,
  selectedFileId: String?,
  files: List<VirtualFileItem>,
  darkTheme: Boolean,
  onActivate: () -> Unit,
  onNavigate: (String) -> Unit,
  onSelectFile: (VirtualFileItem) -> Unit,
  onOpenFile: (VirtualFileItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val rootDirs = listOf(
    "/storage/emulated/0/Download",
    "/storage/emulated/0/Documents",
    "/storage/emulated/0/Pictures",
    "/storage/emulated/0/Android",
  )
  val paneBg = if (darkTheme) Color(0xFF171B22) else Color.White
  val borderColor = if (isActive) PixelBlue else Color.Gray.copy(alpha = 0.25f)
  val paneFiles = files.filter { it.path == currentPath }

  Column(
    modifier = modifier
      .fillMaxHeight()
      .clip(RoundedCornerShape(12.dp))
      .background(paneBg)
      .border(if (isActive) 2.dp else 1.dp, borderColor, RoundedCornerShape(12.dp))
      .clickable(onClick = onActivate)
      .testTag("mt_pane_$paneIndex"),
  ) {
    Surface(
      color = if (isActive) PixelBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = currentPath,
        fontFamily = JetBrainsMonoFamily,
        fontSize = 11.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
      )
    }

    LazyColumn(
      contentPadding = PaddingValues(4.dp),
      verticalArrangement = Arrangement.spacedBy(2.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      if (currentPath != "/storage/emulated/0") {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .clickable { onNavigate("/storage/emulated/0") }
              .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.SubdirectoryArrowLeft, contentDescription = "Parent folder", modifier = Modifier.size(16.dp), tint = PixelBlue)
            Spacer(modifier = Modifier.width(6.dp))
            Text("..", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      } else {
        items(rootDirs) { dirPath ->
          val dirName = dirPath.substringAfterLast('/')
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(8.dp))
              .clickable { onNavigate(dirPath) }
              .padding(horizontal = 8.dp, vertical = 10.dp)
              .testTag("mt_dir_${paneIndex}_$dirName"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.Folder, contentDescription = dirName, modifier = Modifier.size(18.dp), tint = Color(0xFFF9AB00))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = dirName,
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      items(paneFiles, key = { "${paneIndex}_${it.id}" }) { file ->
        val selected = selectedFileId == file.id && isActive
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) PixelBlue.copy(alpha = 0.2f) else Color.Transparent)
            .clickable {
              if (selected) onOpenFile(file) else onSelectFile(file)
            }
            .padding(horizontal = 8.dp, vertical = 9.dp)
            .testTag("mt_file_${paneIndex}_${file.id}"),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = when (file.type) {
              "APK" -> Icons.Rounded.Android
              "Directory" -> Icons.Rounded.FolderOpen
              else -> Icons.Rounded.Description
            },
            contentDescription = file.type,
            tint = if (file.type == "APK") AndroidGreen else PixelBlue,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = file.name,
              fontSize = 12.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontWeight = if (file.type == "APK") FontWeight.SemiBold else FontWeight.Normal,
            )
            Text(
              text = "${file.sizeLabel} • ${if (file.type == "APK") "Tap 2x to install" else file.dateLabel}",
              fontSize = 10.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MtBottomAction(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  enabled: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier
      .clip(RoundedCornerShape(10.dp))
      .clickable(enabled = enabled, onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 6.dp)
      .testTag(testTag),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (enabled) PixelBlue else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
    )
  }
}
