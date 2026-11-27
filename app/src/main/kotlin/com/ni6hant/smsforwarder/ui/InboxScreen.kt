package com.ni6hant.smsforwarder.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ni6hant.smsforwarder.data.db.Message

@Composable
fun InboxScreen(messagesVm: MessagesViewModel, settingsVm: SettingsViewModel) {
    val messages by messagesVm.inbox.collectAsState()
    val settings by settingsVm.settings.collectAsState()
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Forwarding: ${if (settings.forwardingEnabled) "ON" else "OFF"}", style = MaterialTheme.typography.titleMedium)
            Button(onClick = { settingsVm.setForwarding(false) }) { Text("Disable") }
        }
        LazyColumn(Modifier.weight(1f)) {
            items(messages, key = { it.id }) { m ->
                MessageRow(m, onBlock = { settingsVm.block(m.sender) })
            }
        }
    }
}

@Composable
fun MessageRow(m: Message, onBlock: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(8.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(m.sender, style = MaterialTheme.typography.labelLarge)
            Text(m.body)
            Text("Status: ${m.forwardingStatus}", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onBlock) { Text("Block sender") }
        }
    }
}