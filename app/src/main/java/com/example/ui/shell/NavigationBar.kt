package com.example.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.NavigationMode

@Composable
fun Android10NavigationBar(
  navigationMode: NavigationMode,
  isOverWallpaper: Boolean,
  darkTheme: Boolean,
  hasBackTarget: Boolean,
  onBack: () -> Unit,
  onHome: () -> Unit,
  onRecents: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val iconTint = when {
    isOverWallpaper -> Color.White
    darkTheme -> Color(0xFFE8EAED)
    else -> Color(0xFF3C4043)
  }
  val bgColor = when {
    isOverWallpaper -> Color.Black.copy(alpha = 0.25f)
    darkTheme -> Color(0xFF0E0F12)
    else -> MaterialTheme.colorScheme.surface
  }

  if (navigationMode == NavigationMode.GESTURE) {
    Box(
      modifier = modifier
        .fillMaxWidth()
        .height(48.dp)
        .background(bgColor)
        .pointerInput(Unit) {
          detectVerticalDragGestures { _, dragAmount ->
            if (dragAmount < -18f) onHome()
          }
        }
        .padding(horizontal = 20.dp),
      contentAlignment = Alignment.Center,
    ) {
      if (hasBackTarget) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .align(Alignment.CenterStart)
            .size(48.dp)
            .testTag("gesture_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.cd_back_button),
            tint = iconTint.copy(alpha = 0.85f),
            modifier = Modifier.size(20.dp),
          )
        }
      }

      // Signature Android 10 Gesture Pill
      Box(
        modifier = Modifier
          .width(148.dp)
          .height(48.dp)
          .clip(RoundedCornerShape(24.dp))
          .clickable(onClick = onHome)
          .testTag("gesture_home_pill"),
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .width(108.dp)
            .height(4.dp)
            .clip(CircleShape)
            .background(iconTint.copy(alpha = 0.9f))
        )
      }

      IconButton(
        onClick = onRecents,
        modifier = Modifier
          .align(Alignment.CenterEnd)
          .size(48.dp)
          .testTag("gesture_recents_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.ViewCarousel,
          contentDescription = stringResource(R.string.cd_recents_button),
          tint = iconTint.copy(alpha = 0.78f),
          modifier = Modifier.size(20.dp),
        )
      }
    }
  } else {
    Row(
      modifier = modifier
        .fillMaxWidth()
        .height(52.dp)
        .background(bgColor)
        .padding(horizontal = 24.dp),
      horizontalArrangement = Arrangement.SpaceAround,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(
        onClick = onBack,
        modifier = Modifier
          .size(48.dp)
          .testTag("nav_back_button"),
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
          contentDescription = stringResource(R.string.cd_back_button),
          tint = iconTint,
        )
      }
      IconButton(
        onClick = onHome,
        modifier = Modifier
          .size(48.dp)
          .testTag("nav_home_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.RadioButtonChecked,
          contentDescription = stringResource(R.string.cd_home_button),
          tint = iconTint,
        )
      }
      IconButton(
        onClick = onRecents,
        modifier = Modifier
          .size(48.dp)
          .testTag("nav_recents_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.CropSquare,
          contentDescription = stringResource(R.string.cd_recents_button),
          tint = iconTint,
        )
      }
    }
  }
}
