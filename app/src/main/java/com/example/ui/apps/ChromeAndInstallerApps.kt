package com.example.ui.apps

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.text.TextUtils
import android.webkit.DownloadListener
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GetApp
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.VirtualApkCatalog
import com.example.model.VirtualApkPackage
import com.example.ui.DeviceUiState
import com.example.ui.DeviceViewModel
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelBlue

@Composable
fun ChromeAppScreen(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  val focusManager = LocalFocusManager.current
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var webLoadingProgress by remember { mutableIntStateOf(0) }
  var isWebLoading by remember { mutableStateOf(false) }

  val isWebPage = state.chromeCurrentUrl.startsWith("http://", ignoreCase = true) ||
    state.chromeCurrentUrl.startsWith("https://", ignoreCase = true)

  val quickTabs = buildList {
    add("New Tab" to "chrome://newtab")
    add("APK Hub" to "chrome://apkhub")
    add("Downloads" to "chrome://downloads")
    add("Docs" to "chrome://docs")
    if (isWebPage) {
      add("Web" to state.chromeCurrentUrl)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("chrome_app"),
  ) {
    // Normal Chrome Mobile Top Toolbar & Editable Omnibox
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth(),
        ) {
          IconButton(
            onClick = {
              val wv = webViewRef
              if (isWebPage && wv != null && wv.canGoBack()) {
                wv.goBack()
              } else {
                viewModel.chromeGoBack()
              }
            },
            enabled = state.chromeHistory.size > 1 || (isWebPage && (webViewRef?.canGoBack() == true)),
            modifier = Modifier
              .size(40.dp)
              .testTag("chrome_back_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", modifier = Modifier.size(20.dp))
          }

          IconButton(
            onClick = {
              val wv = webViewRef
              if (isWebPage && wv != null && wv.canGoForward()) {
                wv.goForward()
              } else {
                viewModel.chromeGoForward()
              }
            },
            enabled = state.chromeForwardStack.isNotEmpty() || (isWebPage && (webViewRef?.canGoForward() == true)),
            modifier = Modifier
              .size(38.dp)
              .testTag("chrome_forward_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Forward", modifier = Modifier.size(20.dp))
          }

          IconButton(
            onClick = { viewModel.chromeNavigateTo("chrome://newtab") },
            modifier = Modifier
              .size(38.dp)
              .testTag("chrome_home_button"),
          ) {
            Icon(Icons.Rounded.Home, contentDescription = "Chrome Home", modifier = Modifier.size(20.dp))
          }

          // Editable Chrome Omnibox
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(50),
            modifier = Modifier.weight(1f),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = if (state.chromeCurrentUrl.startsWith("https://")) {
                  Icons.Rounded.Lock
                } else {
                  Icons.Rounded.Search
                },
                contentDescription = "Address bar",
                tint = if (state.chromeCurrentUrl.startsWith("https://")) Color(0xFF1E8E3E) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              BasicTextField(
                value = state.chromeUrlInput,
                onValueChange = viewModel::updateChromeUrlInput,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                  color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(PixelBlue),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(
                  onGo = {
                    focusManager.clearFocus()
                    viewModel.navigateChromeInput(state.chromeUrlInput)
                  }
                ),
                decorationBox = { innerTextField ->
                  Box(contentAlignment = Alignment.CenterStart) {
                    if (state.chromeUrlInput.isEmpty()) {
                      Text(
                        text = "Search or type URL / .apk",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }
                    innerTextField()
                  }
                },
                modifier = Modifier
                  .weight(1f)
                  .testTag("chrome_omnibox_input"),
              )
              if (state.chromeUrlInput.isNotEmpty() && state.chromeUrlInput != state.chromeCurrentUrl) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = "Clear URL",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier
                    .size(18.dp)
                    .clickable { viewModel.updateChromeUrlInput("") },
                )
                Spacer(modifier = Modifier.width(4.dp))
              }
              Icon(
                imageVector = if (isWebPage && state.chromeUrlInput == state.chromeCurrentUrl) {
                  Icons.Rounded.Refresh
                } else {
                  Icons.AutoMirrored.Rounded.ArrowForward
                },
                contentDescription = "Go or Reload",
                tint = PixelBlue,
                modifier = Modifier
                  .size(18.dp)
                  .clickable {
                    focusManager.clearFocus()
                    if (isWebPage && state.chromeUrlInput == state.chromeCurrentUrl) {
                      webViewRef?.reload()
                    } else {
                      viewModel.navigateChromeInput(state.chromeUrlInput)
                    }
                  }
                  .testTag("chrome_omnibox_go_button"),
              )
            }
          }

          Spacer(modifier = Modifier.width(4.dp))
          IconButton(
            onClick = { viewModel.chromeNavigateTo("chrome://downloads") },
            modifier = Modifier
              .size(40.dp)
              .testTag("chrome_downloads_shortcut"),
          ) {
            Icon(Icons.Rounded.Download, contentDescription = "Downloads", modifier = Modifier.size(20.dp))
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(quickTabs.indices.toList()) { idx ->
            val (label, targetUrl) = quickTabs[idx]
            val selected = state.chromeCurrentUrl == targetUrl
            FilterChip(
              selected = selected,
              onClick = { viewModel.chromeNavigateTo(targetUrl) },
              label = { Text(label) },
              modifier = Modifier.testTag("chrome_tab_$idx"),
            )
          }
        }
      }

      if (isWebPage && isWebLoading) {
        LinearProgressIndicator(
          progress = { (webLoadingProgress / 100f).coerceIn(0.05f, 1f) },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }

    // Active download banner while browsing any page
    if (state.downloadingApkId != null) {
      val activePkg = VirtualApkCatalog.findById(state.downloadingApkId)
        ?: state.customApkPackages.find { it.id == state.downloadingApkId }
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
          Text(
            text = "Downloading ${activePkg?.apkFileName ?: "package.apk"}... ${(state.downloadProgress * 100).toInt()}%",
            style = MaterialTheme.typography.labelMedium,
            fontFamily = JetBrainsMonoFamily,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Spacer(modifier = Modifier.height(4.dp))
          LinearProgressIndicator(
            progress = { state.downloadProgress },
            modifier = Modifier
              .fillMaxWidth()
              .clip(CircleShape),
          )
        }
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      when (state.chromeCurrentUrl) {
        "chrome://newtab" -> ChromeNewTabPage(state = state, viewModel = viewModel)
        "chrome://apkhub" -> ChromeApkHubPage(state = state, viewModel = viewModel)
        "chrome://downloads" -> ChromeDownloadsPage(state = state, viewModel = viewModel)
        "chrome://docs" -> ChromeDocsPage()
        else -> ChromeRealWebPage(
          state = state,
          viewModel = viewModel,
          onWebViewReady = { webViewRef = it },
          onProgressChanged = { progress ->
            webLoadingProgress = progress
            isWebLoading = progress in 1..99
          },
        )
      }
    }
  }
}

private data class ChromeShortcut(
  val title: String,
  val url: String,
  val icon: ImageVector,
  val color: Color,
)

@Composable
private fun ChromeNewTabPage(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  var searchBox by remember { mutableStateOf("") }
  var customApkUrl by remember { mutableStateOf("https://apks.virtual/NovaNote-v1.4-arm64.apk") }
  val focusManager = LocalFocusManager.current

  val shortcuts = listOf(
    ChromeShortcut("Google", "https://www.google.com", Icons.Rounded.Search, PixelBlue),
    ChromeShortcut("APK Hub", "chrome://apkhub", Icons.Rounded.Android, AndroidGreen),
    ChromeShortcut("F-Droid", "https://f-droid.org", Icons.Rounded.Shop, Color(0xFF1976D2)),
    ChromeShortcut("APKMirror", "https://www.apkmirror.com", Icons.Rounded.GetApp, Color(0xFFFF6D00)),
    ChromeShortcut("GitHub", "https://github.com", Icons.Rounded.Code, Color(0xFF24292F)),
    ChromeShortcut("Downloads", "chrome://downloads", Icons.Rounded.Download, Color(0xFF6A1B9A)),
  )

  val sampleCustomApks = listOf(
    "https://github.com/apps/NovaNote-v1.4.apk",
    "https://cdn.example.org/SpeedTest64-v2.3.apk",
    "https://releases.virtual/PixelLauncherMod-v10.apk",
  )

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 8.dp),
      ) {
        Text(
          text = "Google",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
          value = searchBox,
          onValueChange = { searchBox = it },
          placeholder = { Text("Search Google or type URL / .apk link") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
          trailingIcon = {
            IconButton(
              onClick = {
                focusManager.clearFocus()
                viewModel.navigateChromeInput(searchBox)
              },
            ) {
              Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Go")
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(50),
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
          keyboardActions = KeyboardActions(
            onSearch = {
              focusManager.clearFocus()
              viewModel.navigateChromeInput(searchBox)
            }
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("chrome_newtab_search_input"),
        )
      }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Quick Shortcuts", style = MaterialTheme.typography.titleMedium)
        val rows = shortcuts.chunked(3)
        rows.forEach { rowItems ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            rowItems.forEach { item ->
              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                  .weight(1f)
                  .clickable { viewModel.chromeNavigateTo(item.url) }
                  .testTag("chrome_shortcut_${item.title.lowercase().replace(" ", "_")}"),
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(item.color.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(item.icon, contentDescription = item.title, tint = item.color, modifier = Modifier.size(20.dp))
                  }
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Custom URL APK Downloader & Installer Card
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(AndroidGreen.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.Link, contentDescription = null, tint = AndroidGreen)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text("Install App from Custom URL", style = MaterialTheme.typography.titleMedium)
              Text(
                text = "Paste any .apk link below or browse the web & tap any APK download link",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          OutlinedTextField(
            value = customApkUrl,
            onValueChange = { customApkUrl = it },
            label = { Text("Custom APK URL") },
            placeholder = { Text("https://example.com/myapp-v1.0.apk") },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFamily),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("chrome_custom_apk_url_input"),
          )

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sampleCustomApks) { sample ->
              FilterChip(
                selected = customApkUrl == sample,
                onClick = { customApkUrl = sample },
                label = { Text(sample.substringAfterLast('/')) },
              )
            }
          }

          Button(
            onClick = {
              focusManager.clearFocus()
              viewModel.downloadCustomApkFromUrl(customApkUrl)
            },
            enabled = state.downloadingApkId == null && customApkUrl.isNotBlank(),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("chrome_custom_apk_install_button"),
          ) {
            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Download & Install APK")
          }
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun ChromeRealWebPage(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
  onWebViewReady: (WebView) -> Unit,
  onProgressChanged: (Int) -> Unit,
) {
  var lastLoadedUrl by remember { mutableStateOf("") }
  var lastReportedWebUrl by remember { mutableStateOf("") }
  var webErrorUrl by remember { mutableStateOf<String?>(null) }
  var lastRelayMode by remember { mutableStateOf(false) }

  val useVirtualRelay = !state.hasHostInternet || webErrorUrl == state.chromeCurrentUrl

  Column(modifier = Modifier.fillMaxSize()) {
    if (useVirtualRelay) {
      Surface(
        color = Color(0xFF0F2942),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("chrome_virtual_relay_banner"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Wifi,
            contentDescription = "Virtual Wi-Fi Connected",
            tint = AndroidGreen,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Virtual Wi-Fi Connected (Pixel_5G) • Offline Relay active",
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          TextButton(
            onClick = {
              webErrorUrl = null
              lastLoadedUrl = ""
            },
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          ) {
            Text("Retry Live", color = AndroidGreen, style = MaterialTheme.typography.labelMedium)
          }
        }
      }
    }

    AndroidView(
      factory = { context ->
        WebView(context).apply {
          settings.javaScriptEnabled = true
          settings.domStorageEnabled = true
          settings.loadWithOverviewMode = true
          settings.useWideViewPort = true
          settings.builtInZoomControls = true
          settings.displayZoomControls = false

          webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
              onProgressChanged(newProgress)
            }
          }

          webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
              val targetUrl = request?.url?.toString() ?: return false
              val pathLower = targetUrl.substringBefore('?').substringBefore('#').lowercase()
              if (pathLower.endsWith(".apk")) {
                viewModel.downloadCustomApkFromUrl(targetUrl)
                return true
              }
              if (targetUrl.startsWith("chrome://", ignoreCase = true)) {
                viewModel.chromeNavigateTo(targetUrl)
                return true
              }
              return false
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
              if (!url.isNullOrBlank() && url != "about:blank" && !useVirtualRelay) {
                lastReportedWebUrl = url
                viewModel.chromeNavigateTo(url, recordHistory = false)
              }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
              onProgressChanged(100)
              if (!url.isNullOrBlank() && url != "about:blank" && !useVirtualRelay) {
                lastReportedWebUrl = url
                viewModel.chromeNavigateTo(url, recordHistory = false)
              }
            }

            override fun onReceivedError(
              view: WebView?,
              request: WebResourceRequest?,
              error: WebResourceError?,
            ) {
              if (request?.isForMainFrame == true) {
                val failedUrl = request.url?.toString() ?: state.chromeCurrentUrl
                webErrorUrl = failedUrl
                lastLoadedUrl = ""
              }
            }
          }

          setDownloadListener(
            DownloadListener { url, _, contentDisposition, mimeType, _ ->
              val guessedName = URLUtil.guessFileName(url, contentDisposition, mimeType)
              viewModel.downloadCustomApkFromUrl(url, guessedName)
            }
          )

          onWebViewReady(this)
          lastLoadedUrl = state.chromeCurrentUrl
          lastRelayMode = useVirtualRelay
          if (useVirtualRelay) {
            loadDataWithBaseURL(
              state.chromeCurrentUrl,
              buildVirtualRelayHtml(state.chromeCurrentUrl, state.darkTheme),
              "text/html",
              "UTF-8",
              state.chromeCurrentUrl,
            )
          } else {
            loadUrl(state.chromeCurrentUrl)
          }
        }
      },
      update = { webView ->
        onWebViewReady(webView)
        val urlChanged = state.chromeCurrentUrl != lastLoadedUrl && state.chromeCurrentUrl != lastReportedWebUrl
        val modeChanged = useVirtualRelay != lastRelayMode
        if (urlChanged || modeChanged) {
          if (urlChanged) {
            webErrorUrl = null
          }
          lastLoadedUrl = state.chromeCurrentUrl
          lastRelayMode = useVirtualRelay
          if (useVirtualRelay) {
            webView.loadDataWithBaseURL(
              state.chromeCurrentUrl,
              buildVirtualRelayHtml(state.chromeCurrentUrl, state.darkTheme),
              "text/html",
              "UTF-8",
              state.chromeCurrentUrl,
            )
          } else {
            webView.loadUrl(state.chromeCurrentUrl)
          }
        }
      },
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .testTag("chrome_webview"),
    )
  }
}

private fun buildVirtualRelayHtml(targetUrl: String, darkTheme: Boolean): String {
  val bg = if (darkTheme) "#12151B" else "#F8FAFC"
  val card = if (darkTheme) "#1E242E" else "#FFFFFF"
  val text = if (darkTheme) "#E8EAED" else "#1E293B"
  val sub = if (darkTheme) "#9AA0A6" else "#64748B"
  val border = if (darkTheme) "#2E3644" else "#E2E8F0"

  val safeUrl = TextUtils.htmlEncode(targetUrl)
  val parsed = runCatching { Uri.parse(targetUrl) }.getOrNull()
  val query = parsed?.getQueryParameter("q")?.takeIf { it.isNotBlank() }
  val host = parsed?.host?.lowercase().orEmpty()
  val safeQuery = TextUtils.htmlEncode(query ?: host.ifBlank { targetUrl })

  val slug = (query ?: host.substringBefore('.').ifBlank { "CustomApp" })
    .replace(Regex("[^A-Za-z0-9]+"), "-")
    .trim('-')
    .ifBlank { "CustomApp" }

  return """
    <!DOCTYPE html>
    <html>
    <head>
      <meta name="viewport" content="width=device-width, initial-scale=1.0">
      <style>
        body { margin: 0; padding: 16px; font-family: sans-serif; background: $bg; color: $text; }
        .pill { display: inline-block; background: #1E8E3E22; color: #3DDC84; border: 1px solid #3DDC8466; border-radius: 999px; padding: 4px 12px; font-size: 12px; font-weight: 600; margin-bottom: 12px; }
        .card { background: $card; border: 1px solid $border; border-radius: 16px; padding: 14px 16px; margin-bottom: 12px; }
        h2 { margin: 0 0 6px 0; font-size: 18px; }
        h3 { margin: 0 0 4px 0; font-size: 15px; }
        p { margin: 0; color: $sub; font-size: 13px; line-height: 1.45; }
        .apk-btn { display: inline-block; margin-top: 10px; background: #1A73E8; color: #FFFFFF; text-decoration: none; padding: 9px 14px; border-radius: 10px; font-size: 13px; font-weight: 600; }
        .url { font-family: monospace; font-size: 12px; color: $sub; word-break: break-all; margin-top: 6px; }
      </style>
    </head>
    <body>
      <div class="pill">Wi-Fi Connected • Pixel_5G (Virtual Relay)</div>
      <div class="card">
        <h2>${if (query != null) "Search Results for \"$safeQuery\"" else "Connected via Virtual Wi-Fi"}</h2>
        <p>Your real device lost Wi-Fi or has no network signal, so Android 10 Virtual Wi-Fi keeps Chrome & APK downloads working seamlessly.</p>
        <div class="url">$safeUrl</div>
      </div>

      <div class="card">
        <h3>Download $safeQuery APK (arm64-v8a)</h3>
        <p>Direct 64-bit package mirror via Android 10 Virtual Relay.</p>
        <a class="apk-btn" href="https://relay.apkhub.virtual/$slug-v1.0-arm64.apk">Download $slug-v1.0-arm64.apk</a>
      </div>

      <div class="card">
        <h3>Popular Android 10 Releases</h3>
        <p>Tap any package link below to download and launch the Android 10 Package Installer.</p>
        <a class="apk-btn" href="https://f-droid.org/F-Droid-v1.19.apk">F-Droid v1.19 (.apk)</a>
        <a class="apk-btn" href="https://github.com/apps/NovaNote-v1.4.apk">NovaNote v1.4 (.apk)</a>
        <a class="apk-btn" href="https://apkhub.virtual/packages/termux-arm64.apk">Termux arm64 (.apk)</a>
      </div>

      <div class="card">
        <h3>Quick Internal Pages</h3>
        <p>Jump straight to Chrome's built-in APK Hub or Downloads manager.</p>
        <a class="apk-btn" href="chrome://apkhub">Open APK Hub</a>
        <a class="apk-btn" href="chrome://downloads">Open Downloads</a>
      </div>
    </body>
    </html>
  """.trimIndent()
}

@Composable
private fun ChromeApkHubPage(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  val allCatalogPackages = state.customApkPackages + VirtualApkCatalog.packages
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2942)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(PixelBlue.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(Icons.Rounded.Public, contentDescription = null, tint = Color.White)
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Chrome APK Hub (arm64-v8a)",
              color = Color.White,
              style = MaterialTheme.typography.titleMedium,
            )
            Text(
              text = "Download & install 64-bit apps directly onto Android 10",
              color = Color(0xFFCBD5E1),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }
    }

    items(allCatalogPackages, key = { it.id }) { pkg ->
      val isDownloading = state.downloadingApkId == pkg.id
      val isDownloaded = state.downloadedApkIds.contains(pkg.id)
      val matchedCustomApp = state.customInstalledApps.find { it.packageName == pkg.packageName }
      val isInstalled = if (pkg.targetApp != null) {
        state.installedApps.contains(pkg.targetApp)
      } else {
        matchedCustomApp != null
      }
      val badgeColor = pkg.targetApp?.accentColor ?: Color(pkg.customColorHex)
      val badgeIcon = pkg.targetApp?.icon ?: Icons.Rounded.Android

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("chrome_pkg_${pkg.id}"),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(badgeColor),
              contentAlignment = Alignment.Center,
            ) {
              Icon(badgeIcon, contentDescription = pkg.appName, tint = Color.White)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(pkg.appName, style = MaterialTheme.typography.titleMedium)
              Text(
                text = "v${pkg.versionName} • ${pkg.sizeLabel} • 64-bit",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            when {
              isInstalled -> {
                OutlinedButton(
                  onClick = {
                    if (pkg.targetApp != null) {
                      viewModel.openApp(pkg.targetApp)
                    } else if (matchedCustomApp != null) {
                      viewModel.openCustomInstalledApp(matchedCustomApp)
                    }
                  },
                  modifier = Modifier.testTag("chrome_open_${pkg.id}"),
                ) {
                  Text("Open")
                }
              }
              isDownloaded -> {
                Button(
                  onClick = { viewModel.openApkInstaller(pkg) },
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E8E3E)),
                  modifier = Modifier.testTag("chrome_install_${pkg.id}"),
                ) {
                  Text("Install")
                }
              }
              else -> {
                Button(
                  onClick = { viewModel.startApkDownloadFromChrome(pkg) },
                  enabled = state.downloadingApkId == null,
                  modifier = Modifier.testTag("chrome_download_${pkg.id}"),
                ) {
                  Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("APK")
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = pkg.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          if (isDownloading) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
              progress = { state.downloadProgress },
              modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Downloading ${pkg.apkFileName}... ${(state.downloadProgress * 100).toInt()}%",
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ChromeDownloadsPage(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  var customUrl by remember { mutableStateOf("") }
  val allKnownPackages = (state.customApkPackages + VirtualApkCatalog.packages).distinctBy { it.id }
  val downloadedPackages = allKnownPackages.filter { state.downloadedApkIds.contains(it.id) }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      Text("Chrome Downloads", style = MaterialTheme.typography.titleLarge)
      Text(
        text = "Tap an APK to launch the Android 10 Package Installer",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = customUrl,
          onValueChange = { customUrl = it },
          placeholder = { Text("Paste custom .apk URL...") },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        Button(
          onClick = {
            viewModel.downloadCustomApkFromUrl(customUrl)
            customUrl = ""
          },
          enabled = customUrl.isNotBlank() && state.downloadingApkId == null,
        ) {
          Text("Get")
        }
      }
    }

    items(downloadedPackages, key = { it.id }) { pkg ->
      val isInstalled = if (pkg.targetApp != null) {
        state.installedApps.contains(pkg.targetApp)
      } else {
        state.customInstalledApps.any { it.packageName == pkg.packageName }
      }
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { viewModel.openApkInstaller(pkg) },
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Rounded.GetApp,
            contentDescription = null,
            tint = pkg.targetApp?.accentColor ?: Color(pkg.customColorHex),
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(pkg.apkFileName, style = MaterialTheme.typography.titleMedium)
            Text(
              text = "${pkg.sizeLabel} • ${if (isInstalled) "Installed" else "Tap to install"}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Icon(Icons.Rounded.OpenInNew, contentDescription = "Install APK")
        }
      }
    }
  }
}

@Composable
private fun ChromeDocsPage() {
  val highlights = listOf(
    "System-wide Dark Theme & Pixel Launcher",
    "64-bit arm64-v8a APK compatibility on API 29",
    "Install Unknown Apps per-app security permission (Chrome / MT Manager)",
    "Custom URL & WebView APK download interception to /storage/emulated/0/Download",
  )
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Android 10 (API Level 29)",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Running on 8-Core CPU • 16 GB RAM • 192 GB ROM • 64-bit",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      }
    }
    items(highlights) { line ->
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(line, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge)
      }
    }
  }
}

@Composable
fun Android10PackageInstallerDialog(
  pkg: VirtualApkPackage,
  fromChrome: Boolean,
  unknownSourcesAllowed: Boolean,
  forceAllowExternal: Boolean,
  isInstalling: Boolean,
  isInstalledComplete: Boolean,
  onAllowUnknownSources: (Boolean) -> Unit,
  onConfirmInstall: () -> Unit,
  onOpenInstalledApp: () -> Unit,
  onDismiss: () -> Unit,
) {
  val badgeColor = pkg.targetApp?.accentColor ?: Color(pkg.customColorHex)
  val badgeIcon = pkg.targetApp?.icon ?: Icons.Rounded.Android

  AlertDialog(
    onDismissRequest = { if (!isInstalling) onDismiss() },
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(badgeColor),
          contentAlignment = Alignment.Center,
        ) {
          Icon(badgeIcon, contentDescription = pkg.appName, tint = Color.White)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(pkg.appName, style = MaterialTheme.typography.titleLarge)
          Text(
            text = "v${pkg.versionName} • arm64-v8a",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when {
          isInstalling -> {
            Text("Installing ${pkg.appName} on Android 10...")
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          }
          isInstalledComplete -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = AndroidGreen)
              Spacer(modifier = Modifier.width(8.dp))
              Text("App installed.", style = MaterialTheme.typography.titleMedium)
            }
            Text(
              text = "${pkg.appName} has been added to your Android 10 App Drawer.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          fromChrome && !unknownSourcesAllowed -> {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = RoundedCornerShape(14.dp),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "For your security, Chrome isn't allowed to install unknown apps yet.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
              }
            }
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onAllowUnknownSources(!unknownSourcesAllowed) }
                .padding(vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Allow from this source", style = MaterialTheme.typography.titleMedium)
                Text(
                  "Android 10 Install Unknown Apps",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = unknownSourcesAllowed,
                onCheckedChange = onAllowUnknownSources,
                modifier = Modifier.testTag("allow_chrome_unknown_apps_switch"),
              )
            }
          }
          else -> {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = PixelBlue, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Do you want to install this application?", style = MaterialTheme.typography.bodyLarge)
            }
            Text(
              text = buildString {
                append("Package: ${pkg.packageName}\n")
                append("Size: ${pkg.sizeLabel}\n")
                append("ABI: 64-bit (arm64-v8a)\n")
                append(
                  if (forceAllowExternal) "Target: External SD (/sdcard/Android/app) • Forced"
                  else "Target: Internal ROM (/data/app)"
                )
              },
              fontFamily = JetBrainsMonoFamily,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    },
    confirmButton = {
      when {
        isInstalledComplete -> {
          Button(
            onClick = onOpenInstalledApp,
            modifier = Modifier.testTag("installer_open_app_button"),
          ) {
            Text("Open")
          }
        }
        !isInstalling && (!fromChrome || unknownSourcesAllowed) -> {
          Button(
            onClick = onConfirmInstall,
            modifier = Modifier.testTag("installer_confirm_button"),
          ) {
            Text("Install")
          }
        }
      }
    },
    dismissButton = {
      if (!isInstalling) {
        TextButton(onClick = onDismiss) {
          Text(if (isInstalledComplete) "Done" else "Cancel")
        }
      }
    },
  )
}
