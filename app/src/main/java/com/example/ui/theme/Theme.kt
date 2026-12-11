package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Android10DarkColorScheme = darkColorScheme(
  primary = PixelBlueLight,
  onPrimary = Color(0xFF041E49),
  primaryContainer = Color(0xFF1B3A6B),
  onPrimaryContainer = Color(0xFFD2E3FC),
  secondary = AndroidGreen,
  onSecondary = Color(0xFF00391C),
  secondaryContainer = Color(0xFF0F3B27),
  onSecondaryContainer = Color(0xFFB7F5D1),
  tertiary = TealAccentLight,
  background = DarkBackground,
  onBackground = DarkOnSurface,
  surface = DarkSurface,
  onSurface = DarkOnSurface,
  surfaceVariant = DarkSurfaceElevated,
  onSurfaceVariant = DarkOnSurfaceVariant,
  outline = DarkOutline,
)

private val Android10LightColorScheme = lightColorScheme(
  primary = PixelBlue,
  onPrimary = Color.White,
  primaryContainer = Color(0xFFD2E3FC),
  onPrimaryContainer = Color(0xFF041E49),
  secondary = TealAccent,
  onSecondary = Color.White,
  secondaryContainer = Color(0xFFC8F7DC),
  onSecondaryContainer = Color(0xFF002114),
  tertiary = CoralOrange,
  background = LightBackground,
  onBackground = LightOnSurface,
  surface = LightSurface,
  onSurface = LightOnSurface,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightOnSurfaceVariant,
  outline = LightOutline,
)

@Composable
fun Android10Theme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) Android10DarkColorScheme else Android10LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Android10Typography,
    content = content,
  )
}
