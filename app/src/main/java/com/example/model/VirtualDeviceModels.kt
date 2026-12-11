package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.AppCalcColor
import com.example.ui.theme.AppClockColor
import com.example.ui.theme.AppDeviceInfoColor
import com.example.ui.theme.AppFilesColor
import com.example.ui.theme.AppMessagesColor
import com.example.ui.theme.AppNotesColor
import com.example.ui.theme.AppPhoneColor
import com.example.ui.theme.AppPhotosColor
import com.example.ui.theme.AppSettingsColor
import com.example.ui.theme.PixelBlue

enum class VirtualApp(
  val id: String,
  val title: String,
  val icon: ImageVector,
  val accentColor: Color,
  val isDockApp: Boolean = false,
  val isPreinstalled: Boolean = true,
) {
  PHONE("phone", "Phone", Icons.Rounded.Call, AppPhoneColor, isDockApp = true),
  MESSAGES("messages", "Messages", Icons.Rounded.Chat, AppMessagesColor, isDockApp = true),
  CHROME("chrome", "Chrome", Icons.Rounded.Public, PixelBlue, isDockApp = true),
  PHOTOS("photos", "Photos", Icons.Rounded.PhotoLibrary, AppPhotosColor, isDockApp = true),
  SETTINGS("settings", "Settings", Icons.Rounded.Settings, AppSettingsColor),
  MT_MANAGER("mt_manager", "MT Manager", Icons.Rounded.Storage, Color(0xFF1565C0)),
  CALCULATOR("calculator", "Calculator", Icons.Rounded.Calculate, AppCalcColor),
  CLOCK("clock", "Clock", Icons.Rounded.Schedule, AppClockColor),
  NOTES("notes", "Notes", Icons.Rounded.Lightbulb, AppNotesColor),
  FILES("files", "Files", Icons.Rounded.Folder, AppFilesColor),
  DEVICE_INFO("device_info", "System Specs", Icons.Rounded.Memory, AppDeviceInfoColor),
  EASTER_EGG("easter_egg", "Android 10 Q", Icons.Rounded.Android, AndroidGreen),
  // Downloadable / Installable Virtual APKs from Chrome or MT Manager
  TERMUX("termux", "Termux", Icons.Rounded.Terminal, Color(0xFF1F2937), isPreinstalled = false),
  CPU_MONITOR("cpu_monitor", "CPU-Z 64", Icons.Rounded.Speed, Color(0xFF6A1B9A), isPreinstalled = false),
  PIXEL_SKETCH("pixel_sketch", "Pixel Sketch", Icons.Rounded.Brush, Color(0xFFE91E63), isPreinstalled = false),
  RETRO_SNAKE("retro_snake", "Snake 10", Icons.Rounded.SportsEsports, Color(0xFF2E7D32), isPreinstalled = false),
}

enum class NavigationMode(val label: String, val description: String) {
  GESTURE("Gesture navigation", "Swipe up for Home, hold for Recents"),
  THREE_BUTTON("3-button navigation", "Back, Home, and Overview buttons"),
}

enum class WallpaperOption(
  val id: Int,
  val title: String,
  val subtitle: String,
  @DrawableRes val drawableRes: Int,
) {
  PIXEL_DARK_WAVE(0, "Pixel Dark Wave", "Deep obsidian black with luminous sky wave", R.drawable.img_wallpaper_pixel_dark_wave_1796912673050),
  Q_ABSTRACT(1, "Quince Geometric", "Android 10 Pixel signature waves", R.drawable.img_wallpaper_q_abstract),
  AURORA_WAVE(2, "Emerald Aurora", "AMOLED Dark Theme silk ribbons", R.drawable.img_wallpaper_aurora_wave),
  SUNSET_DUNES(3, "Desert Dusk", "Warm twilight dunes gradient", R.drawable.img_wallpaper_sunset_dunes),
}

enum class SettingsRoute {
  HOME,
  NETWORK,
  CONNECTED_DEVICES,
  DISPLAY,
  SOUND,
  BATTERY,
  SYSTEM,
  NAVIGATION_MODE,
  ABOUT_DEVICE,
  DEVELOPER_OPTIONS,
}

data class CustomInstalledApp(
  val id: String,
  val appName: String,
  val packageName: String,
  val versionName: String,
  val apkFileName: String,
  val sourceUrl: String,
  val accentColorHex: Long,
  val installedOnExternal: Boolean = false,
)

data class VirtualApkPackage(
  val id: String,
  val appName: String,
  val packageName: String,
  val versionName: String,
  val versionCode: Int,
  val sizeLabel: String,
  val apkFileName: String,
  val description: String,
  val targetApp: VirtualApp? = null,
  val customColorHex: Long = 0xFF1A73E8,
  val permissions: List<String>,
  val sourceUrl: String,
)

object VirtualApkCatalog {
  val packages: List<VirtualApkPackage> = listOf(
    VirtualApkPackage(
      id = "apk_termux",
      appName = "Termux Terminal",
      packageName = "com.termux.android10",
      versionName = "0.118.1",
      versionCode = 118,
      sizeLabel = "28.4 MB",
      apkFileName = "termux-v0.118.1-arm64-v8a.apk",
      description = "64-bit Android 10 terminal emulator & Linux shell environment.",
      targetApp = VirtualApp.TERMUX,
      permissions = listOf("android.permission.ACCESS_NETWORK_STATE", "android.permission.WAKE_LOCK"),
      sourceUrl = "https://apkhub.virtual/packages/termux-arm64.apk",
    ),
    VirtualApkPackage(
      id = "apk_cpuz",
      appName = "CPU-Z 64 Monitor",
      packageName = "com.cpuid.cpuz64",
      versionName = "1.42",
      versionCode = 142,
      sizeLabel = "8.7 MB",
      apkFileName = "cpuz-64bit-v1.42.apk",
      description = "Real-time 8-core CPU, 16GB RAM, and 192GB ROM hardware monitor.",
      targetApp = VirtualApp.CPU_MONITOR,
      permissions = listOf("android.permission.ACCESS_WIFI_STATE"),
      sourceUrl = "https://apkhub.virtual/packages/cpuz-64bit.apk",
    ),
    VirtualApkPackage(
      id = "apk_sketch",
      appName = "Pixel Sketch",
      packageName = "com.pixel.sketch10",
      versionName = "1.2.4",
      versionCode = 124,
      sizeLabel = "12.1 MB",
      apkFileName = "pixel-sketch-v1.2.4-arm64.apk",
      description = "Touch-responsive canvas drawing and quick doodle pad.",
      targetApp = VirtualApp.PIXEL_SKETCH,
      permissions = listOf("android.permission.READ_USER_DICTIONARY"),
      sourceUrl = "https://apkhub.virtual/packages/pixel-sketch.apk",
    ),
    VirtualApkPackage(
      id = "apk_snake",
      appName = "Snake 10 Arcade",
      packageName = "com.arcade.snake10",
      versionName = "2.0.0",
      versionCode = 200,
      sizeLabel = "6.3 MB",
      apkFileName = "snake10-arcade-v2.0.apk",
      description = "Classic retro arcade Snake optimized for Android 10.",
      targetApp = VirtualApp.RETRO_SNAKE,
      permissions = listOf("android.permission.VIBRATE"),
      sourceUrl = "https://apkhub.virtual/packages/snake10.apk",
    ),
    VirtualApkPackage(
      id = "apk_mt",
      appName = "MT Manager",
      packageName = "bin.mt.plus",
      versionName = "2.14.5",
      versionCode = 2145,
      sizeLabel = "24.8 MB",
      apkFileName = "MT2.14.5-arm64-v8a.apk",
      description = "Dual-pane Android file manager, text editor & APK inspector.",
      targetApp = VirtualApp.MT_MANAGER,
      permissions = listOf("android.permission.MANAGE_DOCUMENTS", "android.permission.REQUEST_INSTALL_PACKAGES"),
      sourceUrl = "https://mt-bin.virtual/download/MT2.14.5-arm64-v8a.apk",
    ),
  )

  fun findById(id: String?): VirtualApkPackage? = packages.find { it.id == id }

  fun fromCustomUrl(rawUrl: String, suggestedFileName: String? = null): VirtualApkPackage {
    val trimmed = rawUrl.trim()
    val normalizedUrl = if (trimmed.startsWith("http://", ignoreCase = true) ||
      trimmed.startsWith("https://", ignoreCase = true)
    ) {
      trimmed
    } else {
      "https://$trimmed"
    }

    val existingMatch = packages.find {
      it.sourceUrl.equals(normalizedUrl, ignoreCase = true) ||
        normalizedUrl.endsWith(it.apkFileName, ignoreCase = true)
    }
    if (existingMatch != null) return existingMatch

    val pathWithoutQuery = normalizedUrl.substringBefore('?').substringBefore('#')
    val rawSegment = (suggestedFileName?.takeIf { it.isNotBlank() }
      ?: pathWithoutQuery.substringAfterLast('/').takeIf { it.isNotBlank() && !it.contains(':') }
      ?: pathWithoutQuery.removePrefix("https://").removePrefix("http://").substringBefore('/'))
      .ifBlank { "custom-app" }

    val apkFileName = if (rawSegment.endsWith(".apk", ignoreCase = true)) {
      rawSegment
    } else {
      "${rawSegment.replace(Regex("[^A-Za-z0-9._-]"), "-")}.apk"
    }

    val baseSlug = apkFileName
      .removeSuffix(".apk")
      .removeSuffix(".APK")
      .replace(Regex("[-_]?(arm64|v8a|universal|release|debug)", RegexOption.IGNORE_CASE), "")
      .trim('-', '_', '.')
      .ifBlank { "CustomApp" }

    val versionMatch = Regex("v?(\\d+\\.\\d+(?:\\.\\d+)?)").find(baseSlug)
    val versionName = versionMatch?.groupValues?.getOrNull(1) ?: "1.0.0"

    val cleanWords = baseSlug
      .replace(Regex("v?\\d+\\.\\d+(?:\\.\\d+)?"), "")
      .split('-', '_', '.', ' ')
      .filter { it.isNotBlank() }
    val appName = if (cleanWords.isEmpty()) {
      "Custom App"
    } else {
      cleanWords.joinToString(" ") { word ->
        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
      }
    }

    val pkgSlug = cleanWords.joinToString("") { it.lowercase().replace(Regex("[^a-z0-9]"), "") }
      .ifBlank { "app" }
    val packageName = "com.custom.$pkgSlug"

    val palette = listOf(0xFF1A73E8, 0xFF00897B, 0xFFE91E63, 0xFF6A1B9A, 0xFFEF6C00, 0xFF2E7D32)
    val colorIndex = (normalizedUrl.hashCode() and 0x7FFFFFFF) % palette.size
    val sizeMb = 6 + ((normalizedUrl.hashCode() and 0x7FFFFFFF) % 34)
    val sizeTenths = (normalizedUrl.length % 9) + 1
    val idHex = (normalizedUrl.hashCode().toUInt()).toString(16)

    return VirtualApkPackage(
      id = "apk_custom_$idHex",
      appName = appName,
      packageName = packageName,
      versionName = versionName,
      versionCode = 100 + (normalizedUrl.length % 900),
      sizeLabel = "$sizeMb.$sizeTenths MB",
      apkFileName = apkFileName,
      description = "Downloaded via Chrome from $normalizedUrl",
      targetApp = null,
      customColorHex = palette[colorIndex],
      permissions = listOf("android.permission.INTERNET", "android.permission.ACCESS_NETWORK_STATE"),
      sourceUrl = normalizedUrl,
    )
  }
}

data class NotificationItem(
  val id: String,
  val appName: String,
  val title: String,
  val body: String,
  val timeLabel: String,
  val targetApp: VirtualApp,
)

data class ContactItem(
  val id: String,
  val name: String,
  val phone: String,
  val label: String,
  val avatarColor: Color,
)

data class CallRecord(
  val id: String,
  val name: String,
  val phone: String,
  val timeLabel: String,
  val type: String,
)

data class ChatMessage(
  val id: String,
  val text: String,
  val isFromMe: Boolean,
  val timeLabel: String,
)

data class MessageThread(
  val id: String,
  val senderName: String,
  val senderNumber: String,
  val avatarColor: Color,
  val messages: List<ChatMessage>,
)

data class AlarmItem(
  val id: String,
  val timeLabel: String,
  val label: String,
  val daysLabel: String,
  val enabled: Boolean,
)

data class NoteItem(
  val id: String,
  val title: String,
  val body: String,
  val colorHex: Long,
  val isPinned: Boolean = false,
)

data class VirtualFileItem(
  val id: String,
  val name: String,
  val folder: String,
  val sizeLabel: String,
  val dateLabel: String,
  val type: String,
  val previewText: String,
  val path: String = "/storage/emulated/0/$folder",
  val isDirectory: Boolean = false,
  val linkedApkId: String? = null,
)

object Android10Specs {
  const val ANDROID_VERSION = "10"
  const val CODENAME = "Quince Tart (Q)"
  const val API_LEVEL = 29
  const val SECURITY_PATCH = "September 5, 2020"
  const val BUILD_NUMBER = "QQ3A.200805.001"
  const val KERNEL_VERSION = "4.14.170-g8a19c5319422\n#1 SMP PREEMPT Thu Jul 9 14:11:20 UTC 2020"
  const val BASEBAND = "g8150-00062-200605-B-6567821"
  const val HARDWARE_MODEL = "Pixel 4 (Virtual Android 10)"
  const val CPU_ARCH = "8-Core 64-bit (arm64-v8a)"
  const val CPU_CORES = "8 Cores (4×2.84 GHz + 4×1.80 GHz)"
  const val BITNESS = "64-bit ARMv8-A"
  const val RAM_SPEC = "16 GB LPDDR5 (13.6 GB free)"
  const val STORAGE_SPEC = "192 GB UFS 3.0 (168.4 GB free)"
}
