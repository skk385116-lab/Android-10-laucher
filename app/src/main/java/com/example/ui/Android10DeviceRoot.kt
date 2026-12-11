package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.example.model.NavigationMode
import com.example.model.SettingsRoute
import com.example.model.VirtualApp
import com.example.ui.apps.Android10EasterEggScreen
import com.example.ui.apps.Android10PackageInstallerDialog
import com.example.ui.apps.CalculatorAppScreen
import com.example.ui.apps.ChromeAppScreen
import com.example.ui.apps.ClockAppScreen
import com.example.ui.apps.CpuMonitorAppScreen
import com.example.ui.apps.CustomInstalledAppScreen
import com.example.ui.apps.DeviceSpecsAppScreen
import com.example.ui.apps.FilesAppScreen
import com.example.ui.apps.MessagesAppScreen
import com.example.ui.apps.MtManagerAppScreen
import com.example.ui.apps.NotesAppScreen
import com.example.ui.apps.PhoneAppScreen
import com.example.ui.apps.PhotosAppScreen
import com.example.ui.apps.PixelSketchAppScreen
import com.example.ui.apps.RetroSnakeAppScreen
import com.example.ui.apps.SettingsAppScreen
import com.example.ui.apps.TermuxAppScreen
import com.example.ui.shell.Android10HomeScreen
import com.example.ui.shell.Android10LockScreen
import com.example.ui.shell.Android10NavigationBar
import com.example.ui.shell.Android10StatusBar
import com.example.ui.shell.QuickSettingsShade
import com.example.ui.shell.RecentsScreen
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.Android10Theme
import com.example.ui.theme.PixelBlue

@Composable
fun Android10DeviceRoot(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  BackHandler(
    enabled = !state.isLocked && (
      state.activeApp != null ||
        state.activeCustomApp != null ||
        state.isQuickSettingsOpen ||
        state.isAppDrawerOpen ||
        state.isRecentsOpen ||
        state.showPowerMenu
      )
  ) {
    viewModel.navigateBack()
  }

  Android10Theme(darkTheme = state.darkTheme) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFF0A0D12))
        .windowInsetsPadding(WindowInsets.safeDrawing),
      contentAlignment = Alignment.Center,
    ) {
      val isLargeScreen = maxWidth > 540.dp
      val frameMaxWidth = if (isLargeScreen) state.smallestWidthDp.dp.coerceIn(320.dp, 680.dp) else 420.dp
      val deviceModifier = if (isLargeScreen) {
        Modifier
          .widthIn(max = frameMaxWidth)
          .fillMaxHeight(0.95f)
          .clip(RoundedCornerShape(34.dp))
          .border(4.dp, if (state.showLayoutBounds) Color.Cyan else Color(0xFF2B313C), RoundedCornerShape(34.dp))
      } else {
        Modifier
          .fillMaxSize()
          .then(if (state.showLayoutBounds) Modifier.border(2.dp, Color.Cyan) else Modifier)
      }

      val baseDensity = LocalDensity.current
      val effectiveScale = (411f / state.smallestWidthDp.toFloat()).coerceIn(0.62f, 1.32f)
      val scaledDensity = Density(
        density = baseDensity.density * effectiveScale,
        fontScale = baseDensity.fontScale,
      )

      CompositionLocalProvider(LocalDensity provides scaledDensity) {
        Box(modifier = deviceModifier) {
        when {
          state.isPoweredOff -> PoweredOffOverlay(onPowerOn = viewModel::powerOnDevice)
          state.isRebooting -> RebootingOverlay()
          state.isLocked -> {
            Box(modifier = Modifier.fillMaxSize()) {
              Android10LockScreen(
                state = state,
                onUnlock = viewModel::unlockDevice,
                onPullQuickSettings = { viewModel.toggleQuickSettings(true) },
              )
              Android10StatusBar(
                state = state,
                onPullDownQuickSettings = { viewModel.toggleQuickSettings(true) },
                forceLightContent = true,
                modifier = Modifier.align(Alignment.TopCenter),
              )
            }
          }
          else -> {
            val isOverWallpaper = state.activeApp == null &&
              state.activeCustomApp == null &&
              !state.isAppDrawerOpen &&
              !state.isRecentsOpen
            Box(modifier = Modifier.fillMaxSize()) {
              // Wallpaper always sits underneath
              Image(
                painter = painterResource(id = state.wallpaper.drawableRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )

              Column(modifier = Modifier.fillMaxSize()) {
                Android10StatusBar(
                  state = state,
                  onPullDownQuickSettings = { viewModel.toggleQuickSettings(true) },
                  forceLightContent = isOverWallpaper,
                  modifier = if (isOverWallpaper) Modifier else Modifier.background(
                    if (state.darkTheme) Color(0xFF121212) else MaterialTheme.colorScheme.background
                  ),
                )

                val activeKey = state.activeApp?.id ?: state.activeCustomApp?.id
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                  AnimatedContent(
                    targetState = activeKey,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "app_switch",
                  ) { targetId ->
                    val currentApp = state.activeApp?.takeIf { it.id == targetId }
                    val currentCustom = state.activeCustomApp?.takeIf { it.id == targetId }
                    when {
                      currentApp == null && currentCustom == null -> {
                        Android10HomeScreen(
                          state = state,
                          onOpenApp = viewModel::openApp,
                          onOpenCustomApp = viewModel::openCustomInstalledApp,
                          onOpenDrawer = viewModel::openAppDrawer,
                          onSearchChange = viewModel::updateDrawerSearch,
                          onPullQuickSettings = { viewModel.toggleQuickSettings(true) },
                          onRestartDevice = viewModel::restartDevice,
                          onShowToast = viewModel::showToast,
                        )
                      }
                      state.enableFreeformWindows || state.forceDesktopMode -> {
                        val winTitle = currentApp?.title ?: currentCustom?.appName ?: "App"
                        val winIcon = currentApp?.icon ?: Icons.Rounded.Android
                        FreeformWindowContainer(
                          windowKey = targetId ?: "app",
                          windowTitle = winTitle,
                          windowIcon = winIcon,
                          isMaximized = state.isFreeformMaximized,
                          isResizable = state.forceActivitiesResizable || state.enableFreeformWindows || state.forceDesktopMode,
                          onToggleMaximize = viewModel::toggleFreeformMaximized,
                          onClose = viewModel::navigateHome,
                        ) {
                          if (currentApp != null) {
                            VirtualAppHost(app = currentApp, state = state, viewModel = viewModel)
                          } else if (currentCustom != null) {
                            CustomInstalledAppScreen(
                              app = currentCustom,
                              onOpenSourceUrlInChrome = { url ->
                                viewModel.openApp(VirtualApp.CHROME)
                                viewModel.chromeNavigateTo(url)
                              },
                            )
                          }
                        }
                      }
                      currentApp != null -> {
                        VirtualAppHost(app = currentApp, state = state, viewModel = viewModel)
                      }
                      currentCustom != null -> {
                        CustomInstalledAppScreen(
                          app = currentCustom,
                          onOpenSourceUrlInChrome = { url ->
                            viewModel.openApp(VirtualApp.CHROME)
                            viewModel.chromeNavigateTo(url)
                          },
                        )
                      }
                    }
                  }

                  if (state.isRecentsOpen) {
                    RecentsScreen(
                      state = state,
                      onSelectApp = viewModel::openApp,
                      onDismissApp = viewModel::removeRecentApp,
                      onClearAll = viewModel::clearAllRecents,
                      onCloseRecents = { viewModel.openRecents() },
                    )
                  }
                }

                if (state.forceDesktopMode) {
                  DesktopModeTaskbar(
                    state = state,
                    onOpenDrawer = { viewModel.openAppDrawer(!state.isAppDrawerOpen) },
                    onOpenApp = viewModel::openApp,
                    onHome = viewModel::navigateHome,
                    onRecents = viewModel::openRecents,
                  )
                } else {
                  Android10NavigationBar(
                    navigationMode = state.navigationMode,
                    isOverWallpaper = isOverWallpaper,
                    darkTheme = state.darkTheme,
                    hasBackTarget = state.activeApp != null ||
                      state.activeCustomApp != null ||
                      state.isAppDrawerOpen ||
                      state.isRecentsOpen,
                    onBack = { viewModel.navigateBack() },
                    onHome = { viewModel.navigateHome() },
                    onRecents = { viewModel.openRecents() },
                  )
                }
              }
            }
          }
        }

        // Quick Settings Shade Overlay (available from Lock Screen or Unlocked OS)
        AnimatedVisibility(
          visible = state.isQuickSettingsOpen && !state.isRebooting && !state.isPoweredOff,
          enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
          exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        ) {
          QuickSettingsShade(
            state = state,
            onDismiss = { viewModel.toggleQuickSettings(false) },
            onToggleExpanded = viewModel::toggleQuickSettingsExpanded,
            onToggleWifi = viewModel::toggleWifi,
            onToggleBluetooth = viewModel::toggleBluetooth,
            onToggleDnd = viewModel::toggleDnd,
            onToggleFlashlight = viewModel::toggleFlashlight,
            onToggleAutoRotate = viewModel::toggleAutoRotate,
            onToggleBatterySaver = viewModel::toggleBatterySaver,
            onToggleDarkTheme = viewModel::toggleDarkTheme,
            onToggleAirplane = viewModel::toggleAirplaneMode,
            onToggleNavMode = {
              val next = if (state.navigationMode == NavigationMode.GESTURE) {
                NavigationMode.THREE_BUTTON
              } else {
                NavigationMode.GESTURE
              }
              viewModel.setNavigationMode(next)
            },
            onBrightnessChange = viewModel::setBrightness,
            onOpenSettings = {
              if (state.isLocked) viewModel.unlockDevice()
              viewModel.openApp(VirtualApp.SETTINGS)
            },
            onOpenPowerMenu = viewModel::openPowerMenu,
            onRestartDevice = viewModel::restartDevice,
            onNotificationClick = { targetApp ->
              if (state.isLocked) viewModel.unlockDevice()
              viewModel.openApp(targetApp)
            },
            onDismissNotification = viewModel::dismissNotification,
            onClearAllNotifications = viewModel::clearAllNotifications,
          )
        }

        // Power Menu Overlay
        if (state.showPowerMenu) {
          PowerMenuOverlay(
            onDismiss = viewModel::dismissPowerMenu,
            onPowerOff = viewModel::powerOffDevice,
            onRestart = viewModel::restartDevice,
            onLock = viewModel::lockDevice,
            onScreenshot = {
              viewModel.dismissPowerMenu()
              viewModel.showToast("Screenshot saved to /Pictures/Screenshots")
            },
          )
        }

        // Android 10 Flashlight visual indicator banner
        if (state.flashlightOn && !state.isPoweredOff) {
          Surface(
            color = Color.White.copy(alpha = 0.92f),
            shape = RoundedCornerShape(50),
            shadowElevation = 4.dp,
            modifier = Modifier
              .align(Alignment.TopCenter)
              .padding(top = 42.dp)
              .clickable { viewModel.toggleFlashlight() },
          ) {
            Text(
              text = "Flashlight ON • Tap to turn off",
              color = Color.Black,
              style = MaterialTheme.typography.labelMedium,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            )
          }
        }

        // Simulated Screen Brightness Overlay
        val dimAlpha = (1f - state.brightness).coerceIn(0f, 0.72f) * 0.78f
        if (dimAlpha > 0.01f && !state.isPoweredOff) {
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Color.Black.copy(alpha = dimAlpha))
          )
        }

        // Android 10 Pill Toast
        AnimatedVisibility(
          visible = state.toastMessage != null,
          enter = fadeIn(),
          exit = fadeOut(),
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 74.dp, start = 24.dp, end = 24.dp),
        ) {
          Surface(
            color = Color(0xFF282C34).copy(alpha = 0.95f),
            shape = RoundedCornerShape(50),
            shadowElevation = 6.dp,
          ) {
            Text(
              text = state.toastMessage.orEmpty(),
              color = Color.White,
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            )
          }
        }

        // Android 10 Package Installer Overlay (triggered by Chrome or MT Manager)
        state.pendingInstallApk?.let { pkg ->
          Android10PackageInstallerDialog(
            pkg = pkg,
            fromChrome = state.activeApp == VirtualApp.CHROME,
            unknownSourcesAllowed = state.chromeUnknownSourcesAllowed,
            forceAllowExternal = state.forceAllowAppsOnExternal,
            isInstalling = state.isInstallingApk,
            isInstalledComplete = state.installCompleteApkId == pkg.id,
            onAllowUnknownSources = viewModel::toggleChromeUnknownSources,
            onConfirmInstall = viewModel::confirmInstallPendingApk,
            onOpenInstalledApp = {
              viewModel.dismissApkInstaller()
              val builtInTarget = pkg.targetApp
              if (builtInTarget != null) {
                viewModel.openApp(builtInTarget)
              } else {
                state.customInstalledApps.find { it.packageName == pkg.packageName }?.let { custom ->
                  viewModel.openCustomInstalledApp(custom)
                }
              }
            },
            onDismiss = viewModel::dismissApkInstaller,
          )
        }
      }
      }
    }
  }
}

@Composable
private fun VirtualAppHost(
  app: VirtualApp,
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  when (app) {
    VirtualApp.PHONE -> PhoneAppScreen(state, viewModel)
    VirtualApp.MESSAGES -> MessagesAppScreen(state, viewModel)
    VirtualApp.CHROME -> ChromeAppScreen(state, viewModel)
    VirtualApp.PHOTOS -> PhotosAppScreen(state, viewModel)
    VirtualApp.SETTINGS -> SettingsAppScreen(state, viewModel)
    VirtualApp.MT_MANAGER -> MtManagerAppScreen(state, viewModel)
    VirtualApp.CALCULATOR -> CalculatorAppScreen(state, viewModel)
    VirtualApp.CLOCK -> ClockAppScreen(state, viewModel)
    VirtualApp.NOTES -> NotesAppScreen(state, viewModel)
    VirtualApp.FILES -> FilesAppScreen(state, viewModel)
    VirtualApp.DEVICE_INFO -> DeviceSpecsAppScreen(
      state = state,
      onOpenSettingsAbout = {
        viewModel.openApp(VirtualApp.SETTINGS)
        viewModel.navigateSettings(SettingsRoute.ABOUT_DEVICE)
      },
      onOpenEasterEgg = { viewModel.openApp(VirtualApp.EASTER_EGG) },
    )
    VirtualApp.EASTER_EGG -> Android10EasterEggScreen()
    VirtualApp.TERMUX -> TermuxAppScreen()
    VirtualApp.CPU_MONITOR -> CpuMonitorAppScreen()
    VirtualApp.PIXEL_SKETCH -> PixelSketchAppScreen()
    VirtualApp.RETRO_SNAKE -> RetroSnakeAppScreen()
  }
}

@Composable
private fun PowerMenuOverlay(
  onDismiss: () -> Unit,
  onPowerOff: () -> Unit,
  onRestart: () -> Unit,
  onLock: () -> Unit,
  onScreenshot: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.65f))
      .clickable(onClick = onDismiss)
      .testTag("power_menu_overlay"),
    contentAlignment = Alignment.Center,
  ) {
    Card(
      colors = CardDefaults.cardColors(containerColor = Color(0xFF1F2329)),
      shape = RoundedCornerShape(24.dp),
      modifier = Modifier
        .padding(32.dp)
        .clickable(enabled = false) {},
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        PowerMenuRow(Icons.Rounded.PowerSettingsNew, "Power off", Color(0xFFEF5350), onPowerOff)
        PowerMenuRow(Icons.Rounded.RestartAlt, "Restart", PixelBlue, onRestart)
        PowerMenuRow(Icons.Rounded.Lock, "Lockdown", Color(0xFFFFB300), onLock)
        PowerMenuRow(Icons.Rounded.Screenshot, "Screenshot", AndroidGreen, onScreenshot)
      }
    }
  }
}

@Composable
private fun PowerMenuRow(
  icon: ImageVector,
  label: String,
  tint: Color,
  onClick: () -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(CircleShape)
        .background(tint.copy(alpha = 0.16f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = label, tint = tint)
    }
    Spacer(modifier = Modifier.width(14.dp))
    Text(text = label, color = Color.White, style = MaterialTheme.typography.titleMedium)
  }
}

@Composable
private fun RebootingOverlay() {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(
        imageVector = Icons.Rounded.Android,
        contentDescription = "Android 10 Booting",
        tint = AndroidGreen,
        modifier = Modifier.size(72.dp),
      )
      Spacer(modifier = Modifier.height(16.dp))
      Text(
        text = "android 10",
        color = Color.White,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "Powered by API Level 29",
        color = Color(0xFF9AA0A6),
        style = MaterialTheme.typography.bodyMedium,
      )
      Spacer(modifier = Modifier.height(24.dp))
      CircularProgressIndicator(color = AndroidGreen, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
    }
  }
}

@Composable
private fun PoweredOffOverlay(onPowerOn: () -> Unit) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black),
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = "Device powered off",
        color = Color(0xFF9AA0A6),
        style = MaterialTheme.typography.titleMedium,
      )
      Spacer(modifier = Modifier.height(18.dp))
      Button(
        onClick = onPowerOn,
        colors = ButtonDefaults.buttonColors(containerColor = AndroidGreen, contentColor = Color(0xFF00391C)),
      ) {
        Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Power On Android 10")
      }
    }
  }
}

@Composable
private fun FreeformWindowContainer(
  windowKey: String,
  windowTitle: String,
  windowIcon: ImageVector,
  isMaximized: Boolean,
  isResizable: Boolean,
  onToggleMaximize: () -> Unit,
  onClose: () -> Unit,
  content: @Composable () -> Unit,
) {
  var offsetX by remember(windowKey) { mutableFloatStateOf(0f) }
  var offsetY by remember(windowKey) { mutableFloatStateOf(0f) }
  var extraWidthDp by remember(windowKey) { mutableFloatStateOf(0f) }
  var extraHeightDp by remember(windowKey) { mutableFloatStateOf(0f) }

  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center,
  ) {
    val windowModifier = if (isMaximized) {
      Modifier.fillMaxSize()
    } else {
      Modifier
        .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
        .fillMaxWidth((0.88f + extraWidthDp / 400f).coerceIn(0.68f, 0.98f))
        .fillMaxHeight((0.82f + extraHeightDp / 600f).coerceIn(0.56f, 0.96f))
        .clip(RoundedCornerShape(18.dp))
        .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
    }

    Card(
      shape = if (isMaximized) RoundedCornerShape(0.dp) else RoundedCornerShape(18.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
      modifier = windowModifier.testTag("freeform_window"),
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Freeform Window Title Bar (Drag to move)
        Surface(
          color = Color(0xFF1F242D),
          modifier = Modifier
            .fillMaxWidth()
            .pointerInput(isMaximized) {
              if (!isMaximized) {
                detectDragGestures { change, dragAmount ->
                  change.consume()
                  offsetX += dragAmount.x
                  offsetY += dragAmount.y
                }
              }
            },
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = windowIcon,
              contentDescription = null,
              tint = AndroidGreen,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "$windowTitle (Freeform)",
              color = Color.White,
              style = MaterialTheme.typography.labelLarge,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = onToggleMaximize,
              modifier = Modifier
                .size(34.dp)
                .testTag("freeform_maximize_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.CropSquare,
                contentDescription = "Maximize or restore window",
                tint = Color.White,
                modifier = Modifier.size(16.dp),
              )
            }
            IconButton(
              onClick = onClose,
              modifier = Modifier
                .size(34.dp)
                .testTag("freeform_close_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close window",
                tint = Color(0xFFFF8A80),
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          content()

          if (isResizable && !isMaximized) {
            Box(
              modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .size(26.dp)
                .clip(CircleShape)
                .background(Color(0xFF1F242D).copy(alpha = 0.72f))
                .pointerInput(Unit) {
                  detectDragGestures { change, dragAmount ->
                    change.consume()
                    extraWidthDp = (extraWidthDp + dragAmount.x).coerceIn(-90f, 60f)
                    extraHeightDp = (extraHeightDp + dragAmount.y).coerceIn(-120f, 100f)
                  }
                }
                .testTag("freeform_resize_handle"),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.OpenInFull,
                contentDescription = "Resize window",
                tint = Color.White,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DesktopModeTaskbar(
  state: DeviceUiState,
  onOpenDrawer: () -> Unit,
  onOpenApp: (VirtualApp) -> Unit,
  onHome: () -> Unit,
  onRecents: () -> Unit,
) {
  Surface(
    color = Color(0xFF141820).copy(alpha = 0.96f),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("desktop_mode_taskbar"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IconButton(
          onClick = onOpenDrawer,
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(PixelBlue.copy(alpha = 0.28f))
            .testTag("desktop_launcher_button"),
        ) {
          Icon(Icons.Rounded.Apps, contentDescription = "Desktop Apps", tint = Color.White)
        }

        listOf(VirtualApp.CHROME, VirtualApp.MT_MANAGER, VirtualApp.SETTINGS).forEach { app ->
          val active = state.activeApp == app
          IconButton(
            onClick = { onOpenApp(app) },
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(if (active) app.accentColor else Color.White.copy(alpha = 0.08f)),
          ) {
            Icon(app.icon, contentDescription = app.title, tint = Color.White, modifier = Modifier.size(20.dp))
          }
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Surface(
          color = AndroidGreen.copy(alpha = 0.16f),
          shape = RoundedCornerShape(50),
          modifier = Modifier.clickable(onClick = onHome),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.DesktopWindows, contentDescription = null, tint = AndroidGreen, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Desktop", color = AndroidGreen, style = MaterialTheme.typography.labelSmall)
          }
        }
        IconButton(onClick = onRecents, modifier = Modifier.size(38.dp)) {
          Icon(Icons.Rounded.CropSquare, contentDescription = "Recents", tint = Color.White, modifier = Modifier.size(18.dp))
        }
      }
    }
  }
}
