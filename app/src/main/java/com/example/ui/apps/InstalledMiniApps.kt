package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Android10Specs
import com.example.model.CustomInstalledApp
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelBlue
import kotlin.random.Random
import kotlinx.coroutines.delay

@Composable
fun TermuxAppScreen() {
  val lines = remember {
    mutableStateListOf(
      "Welcome to Termux (Android 10 • API 29 • arm64-v8a)",
      "CPU: 8-Core 64-bit | RAM: 16 GB | ROM: 192 GB",
      "Type 'help', 'neofetch', 'lscpu', 'free -h', or 'df -h'",
    )
  }
  var cmd by remember { mutableStateOf("") }

  fun runCommand(raw: String) {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return
    lines.add("$ $trimmed")
    when (trimmed.lowercase()) {
      "clear" -> lines.clear()
      "help" -> lines.add("Commands: neofetch, uname -a, lscpu, free -h, df -h, getprop, ls, clear")
      "uname -a" -> lines.add("Linux localhost 4.14.170-g8a19c53 #1 SMP PREEMPT aarch64 Android")
      "lscpu" -> lines.add("Architecture: aarch64 (64-bit)\nCPU(s): 8\nModel: Octa-Core Kryo 485 @ 2.84 GHz")
      "free -h" -> lines.add("              total        used        free\nMem:           16Gi       2.4Gi      13.6Gi")
      "df -h" -> lines.add("Filesystem      Size  Used Avail Use%\n/data           192G   24G  168G  13%")
      "getprop" -> lines.add("[ro.build.version.release]: [10]\n[ro.build.version.sdk]: [29]\n[ro.product.cpu.abi]: [arm64-v8a]")
      "ls" -> lines.add("Android  Documents  Download  Pictures  MT2.14.5-arm64-v8a.apk")
      "neofetch" -> lines.add("OS: Android 10 (Quince Tart) aarch64\nKernel: 4.14.170\nCPU: 8-Core 64-bit\nMemory: 2.4GB / 16GB\nStorage: 24GB / 192GB")
      else -> lines.add("sh: $trimmed: command executed (exit 0)")
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0B0E14))
      .padding(12.dp)
      .testTag("termux_app"),
  ) {
    Text(
      text = "Termux • aarch64 (64-bit)",
      color = AndroidGreen,
      fontFamily = JetBrainsMonoFamily,
      style = MaterialTheme.typography.titleMedium,
      modifier = Modifier.padding(bottom = 8.dp),
    )

    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      items(lines) { line ->
        Text(
          text = line,
          color = Color(0xFFE5E7EB),
          fontFamily = JetBrainsMonoFamily,
          fontSize = 13.sp,
        )
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      OutlinedTextField(
        value = cmd,
        onValueChange = { cmd = it },
        placeholder = { Text("Enter command (e.g. neofetch)", color = Color(0xFF9CA3AF)) },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
          color = Color.White,
          fontFamily = JetBrainsMonoFamily,
        ),
        colors = OutlinedTextFieldDefaults.colors(
          focusedBorderColor = AndroidGreen,
          unfocusedBorderColor = Color(0xFF374151),
        ),
        modifier = Modifier.weight(1f),
      )
      Spacer(modifier = Modifier.width(8.dp))
      IconButton(
        onClick = {
          runCommand(cmd)
          cmd = ""
        },
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .background(AndroidGreen),
      ) {
        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Run", tint = Color(0xFF00391C))
      }
    }
  }
}

@Composable
fun CpuMonitorAppScreen() {
  val coreLoads = remember { mutableStateListOf(0.42f, 0.55f, 0.31f, 0.64f, 0.24f, 0.19f, 0.28f, 0.21f) }

  LaunchedEffect(Unit) {
    while (true) {
      delay(900L)
      for (i in 0 until 8) {
        val base = if (i < 4) 0.35f else 0.18f
        coreLoads[i] = (base + Random.nextFloat() * 0.45f).coerceIn(0.08f, 0.96f)
      }
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("cpu_monitor_app"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Text("CPU-Z 64 Monitor", style = MaterialTheme.typography.headlineSmall)
      Text(
        text = "Android ${Android10Specs.ANDROID_VERSION} • ${Android10Specs.BITNESS}",
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.bodyMedium,
      )
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("8-Core CPU Utilization", style = MaterialTheme.typography.titleMedium)
          for (i in 0 until 8) {
            val pct = (coreLoads[i] * 100).toInt()
            val freq = if (i < 4) "2.84 GHz" else "1.80 GHz"
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = "Core $i ($freq)",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                modifier = Modifier.width(126.dp),
              )
              LinearProgressIndicator(
                progress = { coreLoads[i] },
                modifier = Modifier
                  .weight(1f)
                  .height(8.dp)
                  .clip(CircleShape),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("$pct%", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp)
            }
          }
        }
      }
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Memory & Storage", style = MaterialTheme.typography.titleMedium)
          Text("RAM: ${Android10Specs.RAM_SPEC}", fontFamily = JetBrainsMonoFamily, fontSize = 13.sp)
          LinearProgressIndicator(progress = { 2.4f / 16f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape))
          Spacer(modifier = Modifier.height(6.dp))
          Text("ROM: ${Android10Specs.STORAGE_SPEC}", fontFamily = JetBrainsMonoFamily, fontSize = 13.sp)
          LinearProgressIndicator(progress = { 23.6f / 192f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape))
        }
      }
    }
  }
}

private data class StrokeLine(val points: List<Offset>, val color: Color)

@Composable
fun PixelSketchAppScreen() {
  val strokes = remember { mutableStateListOf<StrokeLine>() }
  val activePoints = remember { mutableStateListOf<Offset>() }
  var selectedColor by remember { mutableStateOf(PixelBlue) }
  val palette = listOf(PixelBlue, AndroidGreen, Color(0xFFE91E63), Color(0xFFF9AB00), Color.White, Color.Black)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("pixel_sketch_app"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Pixel Sketch", style = MaterialTheme.typography.titleLarge)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        palette.forEach { color ->
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(color)
              .border(
                width = if (selectedColor == color) 3.dp else 1.dp,
                color = if (selectedColor == color) MaterialTheme.colorScheme.primary else Color.Gray,
                shape = CircleShape,
              )
              .clickable { selectedColor = color },
          )
        }
        IconButton(onClick = { strokes.clear() }) {
          Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear canvas")
        }
      }
    }

    Canvas(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFFAFAFA))
        .pointerInput(selectedColor) {
          detectDragGestures(
            onDragStart = { start ->
              activePoints.clear()
              activePoints.add(start)
            },
            onDrag = { change, _ ->
              change.consume()
              activePoints.add(change.position)
            },
            onDragEnd = {
              if (activePoints.isNotEmpty()) {
                strokes.add(StrokeLine(activePoints.toList(), selectedColor))
                activePoints.clear()
              }
            },
          )
        },
    ) {
      fun drawStroke(pts: List<Offset>, color: Color) {
        if (pts.size < 2) return
        val path = Path().apply {
          moveTo(pts.first().x, pts.first().y)
          for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
        }
        drawPath(
          path = path,
          color = color,
          style = Stroke(width = 10f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
      }
      strokes.forEach { drawStroke(it.points, it.color) }
      drawStroke(activePoints, selectedColor)
    }
  }
}

@Composable
fun RetroSnakeAppScreen() {
  val gridSize = 12
  var snake by remember { mutableStateOf(listOf(6 to 6, 5 to 6, 4 to 6)) }
  var dir by remember { mutableStateOf(1 to 0) }
  var food by remember { mutableStateOf(9 to 6) }
  var score by remember { mutableIntStateOf(0) }
  var gameOver by remember { mutableStateOf(false) }

  fun resetGame() {
    snake = listOf(6 to 6, 5 to 6, 4 to 6)
    dir = 1 to 0
    food = 9 to 6
    score = 0
    gameOver = false
  }

  LaunchedEffect(gameOver) {
    while (!gameOver) {
      delay(240L)
      val head = snake.first()
      val next = ((head.first + dir.first + gridSize) % gridSize) to ((head.second + dir.second + gridSize) % gridSize)
      if (snake.contains(next)) {
        gameOver = true
      } else {
        val ate = next == food
        snake = if (ate) listOf(next) + snake else listOf(next) + snake.dropLast(1)
        if (ate) {
          score += 10
          food = Random.nextInt(gridSize) to Random.nextInt(gridSize)
        }
      }
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0E1712))
      .padding(16.dp)
      .testTag("retro_snake_app"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text("Snake 10 Arcade", color = Color.White, style = MaterialTheme.typography.titleLarge)
      Text(
        text = "Score: $score",
        color = AndroidGreen,
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.titleMedium,
      )
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(1f)
        .clip(RoundedCornerShape(16.dp))
        .background(Color(0xFF17261E))
        .padding(8.dp),
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val cellW = size.width / gridSize
        val cellH = size.height / gridSize
        drawRect(
          color = Color(0xFFFF5252),
          topLeft = Offset(food.first * cellW + 3f, food.second * cellH + 3f),
          size = androidx.compose.ui.geometry.Size(cellW - 6f, cellH - 6f),
        )
        snake.forEachIndexed { idx, (x, y) ->
          drawRect(
            color = if (idx == 0) AndroidGreen else Color(0xFF2E7D32),
            topLeft = Offset(x * cellW + 2f, y * cellH + 2f),
            size = androidx.compose.ui.geometry.Size(cellW - 4f, cellH - 4f),
          )
        }
      }
      if (gameOver) {
        Surface(
          color = Color.Black.copy(alpha = 0.78f),
          modifier = Modifier.fillMaxSize(),
        ) {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text("Game Over", color = Color.White, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(10.dp))
            Button(onClick = ::resetGame) {
              Icon(Icons.Rounded.Refresh, contentDescription = null)
              Spacer(modifier = Modifier.width(6.dp))
              Text("Play Again")
            }
          }
        }
      }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      IconButton(
        onClick = { if (dir != (0 to 1)) dir = 0 to -1 },
        modifier = Modifier
          .size(52.dp)
          .clip(CircleShape)
          .background(Color(0xFF22362B)),
      ) {
        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up", tint = Color.White)
      }
      Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
        IconButton(
          onClick = { if (dir != (1 to 0)) dir = -1 to 0 },
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(Color(0xFF22362B)),
        ) {
          Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Left", tint = Color.White)
        }
        IconButton(
          onClick = { if (dir != (-1 to 0)) dir = 1 to 0 },
          modifier = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(Color(0xFF22362B)),
        ) {
          Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Right", tint = Color.White)
        }
      }
      IconButton(
        onClick = { if (dir != (0 to -1)) dir = 0 to 1 },
        modifier = Modifier
          .size(52.dp)
          .clip(CircleShape)
          .background(Color(0xFF22362B)),
      ) {
        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down", tint = Color.White)
      }
    }
  }
}

@Composable
fun CustomInstalledAppScreen(
  app: CustomInstalledApp,
  onOpenSourceUrlInChrome: (String) -> Unit,
) {
  val accent = Color(app.accentColorHex)
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("custom_app_${app.id}"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.14f)),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(18.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .background(accent),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Android, contentDescription = app.appName, tint = Color.White, modifier = Modifier.size(30.dp))
          }
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(app.appName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
              text = "v${app.versionName} • arm64-v8a • Android 10",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Installed Package Details", style = MaterialTheme.typography.titleMedium)
          Text(
            text = buildString {
              append("Package: ${app.packageName}\n")
              append("APK: ${app.apkFileName}\n")
              append("Runtime: ART 64-bit (API 29)\n")
              append("Storage: ${if (app.installedOnExternal) "External SD (/sdcard/Android/app)" else "Internal 192 GB ROM (/data/app)"}\n")
              append("Origin: ${app.sourceUrl}")
            },
            fontFamily = JetBrainsMonoFamily,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    item {
      OutlinedButton(
        onClick = { onOpenSourceUrlInChrome(app.sourceUrl) },
        modifier = Modifier.fillMaxWidth(),
      ) {
        Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("View Source URL in Chrome")
      }
    }
  }
}

