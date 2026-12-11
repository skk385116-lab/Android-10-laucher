package com.example.ui.apps

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelBlue
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun Android10EasterEggScreen() {
  var showNonogram by remember { mutableStateOf(false) }

  if (!showNonogram) {
    Android10LogoPlayground(onLaunchNonogram = { showNonogram = true })
  } else {
    Android10NonogramGame(onBackToLogo = { showNonogram = false })
  }
}

@Composable
private fun Android10LogoPlayground(onLaunchNonogram: () -> Unit) {
  var oneOffsetX by remember { mutableFloatStateOf(-70f) }
  var oneOffsetY by remember { mutableFloatStateOf(40f) }
  var oneRotation by remember { mutableFloatStateOf(0f) }
  var zeroOffsetX by remember { mutableFloatStateOf(70f) }
  var zeroOffsetY by remember { mutableFloatStateOf(40f) }

  // Authentic Android 10 Easter Egg: placing "1" rotated ~315/45 deg inside "0" forms a Q!
  val dist = hypot(oneOffsetX - zeroOffsetX, oneOffsetY - zeroOffsetY)
  val isQFormed = dist < 48f && ((oneRotation % 180f) != 0f)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0B0E14))
      .testTag("android10_easter_egg")
  ) {
    // Signature diagonal grid background
    Canvas(modifier = Modifier.fillMaxSize()) {
      val step = 42.dp.toPx()
      val gridColor = if (isQFormed) AndroidGreen.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.06f)
      var x = -size.height
      while (x < size.width + size.height) {
        drawLine(gridColor, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = 1.5f)
        drawLine(gridColor, Offset(x, size.height), Offset(x + size.height, 0f), strokeWidth = 1.5f)
        x += step
      }
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = "ANDROID",
          color = Color.White,
          fontSize = 40.sp,
          fontWeight = FontWeight.Black,
          letterSpacing = 6.sp,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = if (isQFormed) "Q Formed! Tap Play Nonogram below" else "Drag '1' & '0' together and tap '1' to rotate into a Q",
          color = if (isQFormed) AndroidGreen else Color(0xFF9AA0A6),
          style = MaterialTheme.typography.bodyMedium,
          textAlign = TextAlign.Center,
        )
      }

      // Interactive draggable 1 and 0 stage
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        contentAlignment = Alignment.Center,
      ) {
        // The "0" piece
        Box(
          modifier = Modifier
            .offset { IntOffset(zeroOffsetX.roundToInt(), zeroOffsetY.roundToInt()) }
            .size(138.dp)
            .border(22.dp, AndroidGreen, androidx.compose.foundation.shape.CircleShape)
            .pointerInput(Unit) {
              detectDragGestures { change, dragAmount ->
                change.consume()
                zeroOffsetX += dragAmount.x
                zeroOffsetY += dragAmount.y
              }
            }
            .testTag("easter_egg_zero"),
        )

        // The "1" piece
        Box(
          modifier = Modifier
            .offset { IntOffset(oneOffsetX.roundToInt(), oneOffsetY.roundToInt()) }
            .rotate(oneRotation)
            .clickable { oneRotation = (oneRotation + 45f) % 360f }
            .pointerInput(Unit) {
              detectDragGestures { change, dragAmount ->
                change.consume()
                oneOffsetX += dragAmount.x
                oneOffsetY += dragAmount.y
              }
            }
            .padding(12.dp)
            .testTag("easter_egg_one"),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "1",
            color = Color.White,
            fontSize = 110.sp,
            fontWeight = FontWeight.Black,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedButton(
          onClick = {
            oneOffsetX = 0f
            oneOffsetY = 0f
            zeroOffsetX = 0f
            zeroOffsetY = 0f
            oneRotation = 315f
          },
          colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
          modifier = Modifier
            .weight(1f)
            .testTag("easter_egg_snap_q"),
        ) {
          Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Form Q")
        }

        Button(
          onClick = onLaunchNonogram,
          colors = ButtonDefaults.buttonColors(
            containerColor = if (isQFormed) AndroidGreen else PixelBlue,
            contentColor = if (isQFormed) Color(0xFF00391C) else Color.White,
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("easter_egg_play_puzzle"),
        ) {
          Icon(Icons.Rounded.Extension, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Nonogram")
        }
      }
    }
  }
}

@Composable
private fun Android10NonogramGame(onBackToLogo: () -> Unit) {
  // 5x5 Picross Puzzle representing an Android Bugdroid head!
  // Row 0: . X . X .  (antennas)
  // Row 1: . X X X .  (top dome)
  // Row 2: X . X . X  (eyes)
  // Row 3: X X X X X  (head base)
  // Row 4: . X X X .  (chin)
  val puzzles = remember {
    listOf(
      listOf(
        listOf(false, true, false, true, false),
        listOf(false, true, true, true, false),
        listOf(true, false, true, false, true),
        listOf(true, true, true, true, true),
        listOf(false, true, true, true, false),
      ),
      // Classic "Q" 5x5 pattern
      listOf(
        listOf(false, true, true, true, false),
        listOf(true, false, false, false, true),
        listOf(true, false, true, false, true),
        listOf(true, false, false, true, false),
        listOf(false, true, true, false, true),
      ),
    )
  }
  var puzzleIndex by remember { mutableIntStateOf(0) }
  val solution = puzzles[puzzleIndex]

  val grid = remember(puzzleIndex) {
    mutableStateListOf(*Array(25) { false })
  }

  val isSolved = (0 until 5).all { r ->
    (0 until 5).all { c -> grid[r * 5 + c] == solution[r][c] }
  }

  fun cluesFor(line: List<Boolean>): String {
    val groups = mutableListOf<Int>()
    var run = 0
    for (cell in line) {
      if (cell) run++ else if (run > 0) {
        groups.add(run); run = 0
      }
    }
    if (run > 0) groups.add(run)
    return if (groups.isEmpty()) "0" else groups.joinToString(" ")
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0F141C))
      .padding(20.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text = "Android 10 Nonogram",
          color = Color.White,
          style = MaterialTheme.typography.titleLarge,
        )
        Text(
          text = if (isSolved) "Solved! Android 10 Q Unlocked" else "Tap cells to match row & column clues",
          color = if (isSolved) AndroidGreen else Color(0xFF9AA0A6),
          style = MaterialTheme.typography.bodyMedium,
        )
      }
      OutlinedButton(onClick = onBackToLogo) {
        Icon(Icons.Rounded.RotateRight, contentDescription = "Back to Q logo", modifier = Modifier.size(18.dp))
      }
    }

    Surface(
      color = Color(0xFF18202B),
      shape = RoundedCornerShape(20.dp),
      modifier = Modifier.padding(vertical = 8.dp),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // Column clues header
        Row(
          modifier = Modifier.padding(start = 52.dp, bottom = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          for (c in 0 until 5) {
            val col = (0 until 5).map { r -> solution[r][c] }
            Text(
              text = cluesFor(col).replace(" ", "\n"),
              color = AndroidGreen,
              fontFamily = JetBrainsMonoFamily,
              fontSize = 12.sp,
              lineHeight = 14.sp,
              textAlign = TextAlign.Center,
              modifier = Modifier.width(44.dp),
            )
          }
        }

        // Grid rows
        for (r in 0 until 5) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(vertical = 3.dp),
          ) {
            Text(
              text = cluesFor(solution[r]),
              color = AndroidGreen,
              fontFamily = JetBrainsMonoFamily,
              fontSize = 13.sp,
              textAlign = TextAlign.End,
              modifier = Modifier
                .width(46.dp)
                .padding(end = 4.dp),
            )
            for (c in 0 until 5) {
              val idx = r * 5 + c
              val filled = grid[idx]
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (filled) AndroidGreen else Color(0xFF283342))
                  .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                  .clickable { grid[idx] = !grid[idx] }
                  .testTag("nonogram_cell_${r}_$c"),
              )
            }
          }
        }
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      OutlinedButton(
        onClick = {
          for (i in 0 until 25) grid[i] = false
        },
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
        modifier = Modifier.weight(1f),
      ) {
        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Reset")
      }
      Button(
        onClick = { puzzleIndex = (puzzleIndex + 1) % puzzles.size },
        colors = ButtonDefaults.buttonColors(containerColor = PixelBlue),
        modifier = Modifier.weight(1f),
      ) {
        Text("Next Puzzle")
      }
    }
  }
}
