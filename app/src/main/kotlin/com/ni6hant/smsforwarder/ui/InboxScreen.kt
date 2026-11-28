package com.ni6hant.smsforwarder.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ni6hant.smsforwarder.data.db.Message
import com.ni6hant.smsforwarder.telephony.SimLabel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InboxScreen(messagesVm: MessagesViewModel, settingsVm: SettingsViewModel, onOpenConversation: (String) -> Unit) {
    val messages by messagesVm.inbox.collectAsState()
    val settings by settingsVm.settings.collectAsState()
    val ctx = LocalContext.current
    val grouped = messages.groupBy { it.sender }
        .mapValues { (_, v) -> v.maxByOrNull { it.receivedAt }!! }
        .toList()
        .sortedByDescending { it.second.receivedAt }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Forwarding: ${if (settings.forwardingEnabled) "ON" else "OFF"}", style = MaterialTheme.typography.titleMedium)
            Button(onClick = { settingsVm.setForwarding(false) }) { Text("Disable") }
        }
        LazyColumn(Modifier.weight(1f)) {
            items(grouped, key = { it.first }) { (sender, latest) ->
                Card(Modifier.fillMaxWidth().padding(8.dp).clickable { onOpenConversation(sender) }) {
                    Column(Modifier.padding(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(sender, style = MaterialTheme.typography.labelLarge)
                            Text("${SimLabel.label(ctx, latest.subscriptionId)} • ${formatTime(latest.receivedAt)}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(latest.body, maxLines = 2)
                        Text("Status: ${latest.forwardingStatus}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

private fun formatTime(ts: Long): String =
    SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(ts))