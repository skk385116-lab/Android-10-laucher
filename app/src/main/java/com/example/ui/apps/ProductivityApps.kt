package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DeviceUiState
import com.example.ui.DeviceViewModel
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelBlue
import com.example.ui.theme.TealAccent
import java.util.Locale

@Composable
fun CalculatorAppScreen(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  val rows = listOf(
    listOf("AC", "(", ")", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "-"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "DEL", "="),
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(16.dp)
      .testTag("calculator_app"),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Display
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant,
      shape = RoundedCornerShape(24.dp),
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(22.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End,
      ) {
        Text(
          text = state.calcExpression.ifEmpty { " " },
          fontFamily = JetBrainsMonoFamily,
          fontSize = 26.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.End,
          maxLines = 2,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = state.calcResult,
          fontFamily = JetBrainsMonoFamily,
          fontSize = 48.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.End,
          maxLines = 1,
          modifier = Modifier.testTag("calc_result_text"),
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      rows.forEach { row ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          row.forEach { key ->
            val isOperator = key in setOf("÷", "×", "-", "+", "(", ")")
            val isEquals = key == "="
            val isClear = key == "AC"
            val bgColor = when {
              isEquals -> TealAccent
              isClear -> MaterialTheme.colorScheme.errorContainer
              isOperator -> MaterialTheme.colorScheme.primaryContainer
              else -> MaterialTheme.colorScheme.surfaceVariant
            }
            val fgColor = when {
              isEquals -> Color.White
              isClear -> MaterialTheme.colorScheme.onErrorContainer
              isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
              else -> MaterialTheme.colorScheme.onSurface
            }

            Surface(
              color = bgColor,
              shape = RoundedCornerShape(22.dp),
              modifier = Modifier
                .weight(1f)
                .height(64.dp)
                .clip(RoundedCornerShape(22.dp))
                .clickable { viewModel.onCalcInput(key) }
                .testTag("calc_key_$key"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = key,
                  fontSize = if (key == "DEL" || key == "AC") 18.sp else 24.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = fgColor,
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
fun ClockAppScreen(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  var tab by remember { mutableIntStateOf(0) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("clock_app"),
  ) {
    Box(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(18.dp),
    ) {
      when (tab) {
        0 -> {
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
              Text("Clock", style = MaterialTheme.typography.headlineSmall)
              Spacer(modifier = Modifier.height(22.dp))
              Text(
                text = state.statusTime,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 60.sp,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "${state.lockDate} • Local Time",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
              shape = RoundedCornerShape(20.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Text("World Clock", style = MaterialTheme.typography.labelLarge, color = PixelBlue)
                WorldCityRow("Mountain View", "PST • UTC-8")
                WorldCityRow("London", "GMT • +8 hrs")
                WorldCityRow("Tokyo", "JST • +17 hrs")
              }
            }
          }
        }
        1 -> {
          Column(modifier = Modifier.fillMaxSize()) {
            Text("Alarm", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(14.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              items(state.alarms, key = { it.id }) { alarm ->
                Card(
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                  shape = RoundedCornerShape(18.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = alarm.timeLabel,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Medium,
                      )
                      Text(
                        text = "${alarm.label} • ${alarm.daysLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Switch(
                      checked = alarm.enabled,
                      onCheckedChange = { viewModel.toggleAlarm(alarm.id) },
                    )
                  }
                }
              }
            }
          }
        }
        2 -> {
          val totalSec = state.stopwatchMillis / 1000
          val mins = totalSec / 60
          val secs = totalSec % 60
          val centis = (state.stopwatchMillis % 1000) / 10
          val formatted = String.format(Locale.US, "%02d:%02d.%02d", mins, secs, centis)

          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              "Stopwatch",
              style = MaterialTheme.typography.headlineSmall,
              modifier = Modifier.align(Alignment.Start),
            )
            Text(
              text = formatted,
              fontFamily = JetBrainsMonoFamily,
              fontSize = 48.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.testTag("stopwatch_readout"),
            )
            LazyColumn(
              modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              items(state.stopwatchLaps.indices.toList()) { idx ->
                val ms = state.stopwatchLaps[idx]
                val s = ms / 1000
                val lapText = String.format(Locale.US, "Lap %d   %02d:%02d.%02d", state.stopwatchLaps.size - idx, s / 60, s % 60, (ms % 1000) / 10)
                Text(
                  text = lapText,
                  fontFamily = JetBrainsMonoFamily,
                  style = MaterialTheme.typography.bodyLarge,
                )
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              OutlinedButton(onClick = viewModel::resetStopwatch) { Text("Reset") }
              Button(
                onClick = viewModel::toggleStopwatch,
                modifier = Modifier.testTag("stopwatch_toggle"),
              ) {
                Text(if (state.stopwatchRunning) "Pause" else "Start")
              }
              FilledTonalButton(
                onClick = viewModel::lapStopwatch,
                enabled = state.stopwatchRunning,
              ) {
                Text("Lap")
              }
            }
          }
        }
        else -> {
          val mins = state.timerRemainingSeconds / 60
          val secs = state.timerRemainingSeconds % 60
          val formatted = String.format(Locale.US, "%02d:%02d", mins, secs)

          Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              "Timer",
              style = MaterialTheme.typography.headlineSmall,
              modifier = Modifier.align(Alignment.Start),
            )
            Text(
              text = formatted,
              fontFamily = JetBrainsMonoFamily,
              fontSize = 56.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              listOf(60 to "1 min", 300 to "5 min", 600 to "10 min").forEach { (sec, label) ->
                FilledTonalButton(onClick = { viewModel.setTimerDuration(sec) }) {
                  Text(label)
                }
              }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              OutlinedButton(onClick = viewModel::resetTimer) { Text("Reset") }
              Button(onClick = viewModel::toggleTimer) {
                Text(if (state.timerRunning) "Pause" else "Start")
              }
            }
          }
        }
      }
    }

    NavigationBar {
      NavigationBarItem(
        selected = tab == 0,
        onClick = { tab = 0 },
        icon = { Icon(Icons.Rounded.Schedule, contentDescription = "Clock") },
        label = { Text("Clock") },
      )
      NavigationBarItem(
        selected = tab == 1,
        onClick = { tab = 1 },
        icon = { Icon(Icons.Rounded.Alarm, contentDescription = "Alarm") },
        label = { Text("Alarm") },
      )
      NavigationBarItem(
        selected = tab == 2,
        onClick = { tab = 2 },
        icon = { Icon(Icons.Rounded.Timer, contentDescription = "Stopwatch") },
        label = { Text("Stopwatch") },
      )
      NavigationBarItem(
        selected = tab == 3,
        onClick = { tab = 3 },
        icon = { Icon(Icons.Rounded.HourglassBottom, contentDescription = "Timer") },
        label = { Text("Timer") },
      )
    }
  }
}

@Composable
private fun WorldCityRow(city: String, offset: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(city, style = MaterialTheme.typography.titleMedium)
    Text(offset, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesAppScreen(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  var showAddDialog by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(title = { Text("Notes", style = MaterialTheme.typography.headlineSmall) })
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddDialog = true },
        modifier = Modifier.testTag("add_note_fab"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = "New note")
      }
    },
  ) { innerPadding ->
    val sorted = state.notes.sortedByDescending { it.isPinned }
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .testTag("notes_app"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(sorted, key = { it.id }) { note ->
        val cardColor = if (state.darkTheme) {
          Color(note.colorHex).copy(alpha = 0.22f)
        } else {
          Color(note.colorHex)
        }
        Card(
          colors = CardDefaults.cardColors(containerColor = cardColor),
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
              )
              Row {
                IconButton(onClick = { viewModel.togglePinNote(note.id) }) {
                  Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = "Pin note",
                    tint = if (note.isPinned) PixelBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                IconButton(onClick = { viewModel.deleteNote(note.id) }) {
                  Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "Delete note",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
            if (note.body.isNotBlank()) {
              Spacer(modifier = Modifier.height(4.dp))
              Text(text = note.body, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      }
    }
  }

  if (showAddDialog) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var selectedColor by remember { mutableLongStateOf(0xFFD2E3FC) }
    val swatches = listOf(0xFFD2E3FC, 0xFFC8F7DC, 0xFFFEF3C7, 0xFFFCE7F3)

    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = { Text("New Note") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            singleLine = true,
          )
          OutlinedTextField(
            value = body,
            onValueChange = { body = it },
            label = { Text("Note") },
            minLines = 3,
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            swatches.forEach { hex ->
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(Color(hex))
                  .clickable { selectedColor = hex }
                  .then(
                    if (selectedColor == hex) Modifier.background(Color.Black.copy(alpha = 0.15f))
                    else Modifier
                  )
              )
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = {
          viewModel.addNote(title, body, selectedColor)
          showAddDialog = false
        }) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
      },
    )
  }
}
