package com.ni6hant.smsforwarder.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ni6hant.smsforwarder.data.db.Message

@Composable
fun BlockedScreen(messagesVm: MessagesViewModel, settingsVm: SettingsViewModel) {
    val messages by messagesVm.blocked.collectAsState()
    val blockedSenders = messages.map { it.sender }.distinct()
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Blocked bin", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = { messagesVm.clearBlocked() }) { Text("Clear") }
        }
        if (blockedSenders.isNotEmpty()) {
            Text("Blocked senders:", modifier = Modifier.padding(horizontal = 12.dp))
            Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                blockedSenders.forEach { sender ->
                    AssistChip(onClick = { settingsVm.unblock(sender) }, label = { Text("$sender (unblock)") })
                }
            }
        }
        LazyColumn {
            items(messages, key = { it.id }) { m ->
                Card(Modifier.fillMaxWidth().padding(8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text(m.sender, style = MaterialTheme.typography.labelLarge)
                        Text(m.body)
                        Text("Status: ${m.forwardingStatus}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}