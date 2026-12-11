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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DeviceUiState
import com.example.ui.DeviceViewModel
import com.example.ui.theme.AndroidGreen
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PixelBlue
import java.util.Locale

@Composable
fun PhoneAppScreen(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  if (state.activeCallName != null) {
    ActiveCallOverlay(state = state, viewModel = viewModel)
    return
  }

  var tabIndex by remember { mutableIntStateOf(0) }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("phone_app"),
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
    ) {
      Spacer(modifier = Modifier.height(10.dp))
      when (tabIndex) {
        0 -> {
          // Keypad
          Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Center,
            ) {
              Text(
                text = state.dialInput.ifEmpty { "Enter number" },
                color = if (state.dialInput.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 28.sp,
                maxLines = 1,
              )
              if (state.dialInput.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = viewModel::deleteDialDigit) {
                  Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Delete digit")
                }
              }
            }

            val keys = listOf(
              listOf("1" to "", "2" to "ABC", "3" to "DEF"),
              listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
              listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
              listOf("*" to "", "0" to "+", "#" to ""),
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
              keys.forEach { row ->
                Row(
                  horizontalArrangement = Arrangement.spacedBy(20.dp),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  row.forEach { (digit, letters) ->
                    Surface(
                      shape = CircleShape,
                      color = MaterialTheme.colorScheme.surfaceVariant,
                      modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable { viewModel.appendDialDigit(digit) }
                        .testTag("dial_key_$digit"),
                    ) {
                      Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                      ) {
                        Text(
                          text = digit,
                          fontSize = 24.sp,
                          fontWeight = FontWeight.SemiBold,
                        )
                        if (letters.isNotEmpty()) {
                          Text(
                            text = letters,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }

            FloatingActionButton(
              onClick = {
                val target = state.dialInput.ifEmpty { "(650) 555-0142" }
                viewModel.startCall(null, target)
              },
              containerColor = Color(0xFF1E8E3E),
              contentColor = Color.White,
              shape = CircleShape,
              modifier = Modifier
                .padding(bottom = 14.dp)
                .size(64.dp)
                .testTag("dial_call_button"),
            ) {
              Icon(Icons.Rounded.Call, contentDescription = "Place call", modifier = Modifier.size(28.dp))
            }
          }
        }
        1 -> {
          Text(
            text = "Recent calls",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(vertical = 8.dp),
          )
          LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.callHistory, key = { it.id }) { item ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { viewModel.startCall(item.name, item.phone) }
                  .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(PixelBlue.copy(alpha = 0.14f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(Icons.Rounded.Person, contentDescription = null, tint = PixelBlue)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = item.name, style = MaterialTheme.typography.titleMedium)
                  Text(
                    text = "${item.type} • ${item.timeLabel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Icon(Icons.Rounded.Call, contentDescription = "Call ${item.name}", tint = Color(0xFF1E8E3E))
              }
            }
          }
        }
        else -> {
          Text(
            text = "Contacts",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(vertical = 8.dp),
          )
          LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.contacts, key = { it.id }) { contact ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .clickable { viewModel.startCall(contact.name, contact.phone) }
                  .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(contact.avatarColor),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    text = contact.name.first().toString(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(text = contact.name, style = MaterialTheme.typography.titleMedium)
                  Text(
                    text = "${contact.label} • ${contact.phone}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Icon(Icons.Rounded.Call, contentDescription = "Call ${contact.name}", tint = PixelBlue)
              }
            }
          }
        }
      }
    }

    NavigationBar {
      NavigationBarItem(
        selected = tabIndex == 0,
        onClick = { tabIndex = 0 },
        icon = { Icon(Icons.Rounded.Dialpad, contentDescription = "Keypad") },
        label = { Text("Keypad") },
      )
      NavigationBarItem(
        selected = tabIndex == 1,
        onClick = { tabIndex = 1 },
        icon = { Icon(Icons.Rounded.History, contentDescription = "Recents") },
        label = { Text("Recents") },
      )
      NavigationBarItem(
        selected = tabIndex == 2,
        onClick = { tabIndex = 2 },
        icon = { Icon(Icons.Rounded.Contacts, contentDescription = "Contacts") },
        label = { Text("Contacts") },
      )
    }
  }
}

@Composable
private fun ActiveCallOverlay(state: DeviceUiState, viewModel: DeviceViewModel) {
  val mins = state.activeCallSeconds / 60
  val secs = state.activeCallSeconds % 60
  val durationText = String.format(Locale.US, "%02d:%02d", mins, secs)

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF0E1B2B))
      .padding(28.dp)
      .testTag("active_call_screen"),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.padding(top = 36.dp),
    ) {
      Box(
        modifier = Modifier
          .size(86.dp)
          .clip(CircleShape)
          .background(PixelBlue.copy(alpha = 0.25f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(46.dp))
      }
      Spacer(modifier = Modifier.height(18.dp))
      Text(
        text = state.activeCallName ?: "",
        color = Color.White,
        style = MaterialTheme.typography.headlineMedium,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "HD Voice • $durationText",
        color = AndroidGreen,
        fontFamily = JetBrainsMonoFamily,
        style = MaterialTheme.typography.titleMedium,
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(32.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
          shape = CircleShape,
          color = if (state.isCallMuted) Color.White else Color.White.copy(alpha = 0.16f),
          modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .clickable { viewModel.toggleCallMute() },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              Icons.Rounded.MicOff,
              contentDescription = "Mute",
              tint = if (state.isCallMuted) Color.Black else Color.White,
            )
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Mute", color = Color.White, style = MaterialTheme.typography.labelMedium)
      }

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
          shape = CircleShape,
          color = if (state.isSpeakerOn) Color.White else Color.White.copy(alpha = 0.16f),
          modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .clickable { viewModel.toggleCallSpeaker() },
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = "Speaker",
              tint = if (state.isSpeakerOn) Color.Black else Color.White,
            )
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text("Speaker", color = Color.White, style = MaterialTheme.typography.labelMedium)
      }
    }

    FloatingActionButton(
      onClick = viewModel::endCall,
      containerColor = Color(0xFFD93025),
      contentColor = Color.White,
      shape = CircleShape,
      modifier = Modifier
        .padding(bottom = 18.dp)
        .size(68.dp)
        .testTag("end_call_button"),
    ) {
      Icon(Icons.Rounded.CallEnd, contentDescription = "End call", modifier = Modifier.size(30.dp))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesAppScreen(
  state: DeviceUiState,
  viewModel: DeviceViewModel,
) {
  val activeThread = state.messageThreads.find { it.id == state.selectedThreadId }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .testTag("messages_app"),
  ) {
    if (activeThread == null) {
      TopAppBar(title = { Text("Messages", style = MaterialTheme.typography.headlineSmall) })
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(state.messageThreads, key = { it.id }) { thread ->
          val lastMsg = thread.messages.lastOrNull()
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .clickable { viewModel.selectThread(thread.id) }
              .padding(12.dp)
              .testTag("thread_${thread.id}"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(thread.avatarColor),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = thread.senderName.first().toString(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(text = thread.senderName, style = MaterialTheme.typography.titleMedium)
                Text(
                  text = lastMsg?.timeLabel ?: "",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                text = lastMsg?.text ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    } else {
      var draft by remember { mutableStateOf("") }
      TopAppBar(
        title = {
          Column {
            Text(activeThread.senderName, style = MaterialTheme.typography.titleMedium)
            Text(
              activeThread.senderNumber,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        },
        navigationIcon = {
          IconButton(onClick = { viewModel.selectThread(null) }) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to threads")
          }
        },
      )

      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth()
          .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
      ) {
        items(activeThread.messages, key = { it.id }) { msg ->
          Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = if (msg.isFromMe) Alignment.CenterEnd else Alignment.CenterStart,
          ) {
            Surface(
              color = if (msg.isFromMe) PixelBlue else MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.widthIn(max = 280.dp),
            ) {
              Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                  text = msg.text,
                  color = if (msg.isFromMe) Color.White else MaterialTheme.colorScheme.onSurface,
                  style = MaterialTheme.typography.bodyLarge,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = msg.timeLabel,
                  color = if (msg.isFromMe) Color.White.copy(alpha = 0.75f)
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                  style = MaterialTheme.typography.labelSmall,
                )
              }
            }
          }
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          placeholder = { Text("Text message") },
          shape = RoundedCornerShape(50),
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("message_compose_input"),
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
          onClick = {
            if (draft.isNotBlank()) {
              viewModel.sendMessage(activeThread.id, draft)
              draft = ""
            }
          },
          modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(PixelBlue)
            .testTag("message_send_button"),
        ) {
          Icon(
            Icons.AutoMirrored.Rounded.Send,
            contentDescription = "Send message",
            tint = Color.White,
          )
        }
      }
    }
  }
}
