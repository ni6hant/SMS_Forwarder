package com.ni6hant.smsforwarder.ui

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ni6hant.smsforwarder.data.db.Message
import com.ni6hant.smsforwarder.telephony.ContactNameResolver
import com.ni6hant.smsforwarder.telephony.SimLabel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InboxScreen(messagesVm: MessagesViewModel, settingsVm: SettingsViewModel, onOpenConversation: (String) -> Unit, onCompose: () -> Unit = {}) {
    val messages by messagesVm.inbox.collectAsState()
    val settings by settingsVm.settings.collectAsState()
    val ctx = LocalContext.current
    var selectionMode by remember { mutableStateOf(false) }
    val selected = remember { mutableStateListOf<String>() }
    var searchQuery by remember { mutableStateOf("") }
    var hideOtp by remember { mutableStateOf(false) }

    val grouped = messages.groupBy { it.sender }
        .mapValues { (_, v) -> v.maxByOrNull { it.receivedAt }!! }
        .toList()
        .filter { (sender, latest) ->
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() || sender.lowercase().contains(q) || latest.body.lowercase().contains(q)
            val notOtp = !hideOtp || !latest.body.lowercase().contains("otp")
            matchesQuery && notOtp
        }
        .sortedByDescending { it.second.receivedAt }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Forwarding: ${if (settings?.forwardingEnabled == true) "ON" else "OFF"}", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (selectionMode) {
                    Button(onClick = {
                        selected.forEach { settingsVm.block(it) }
                        selected.clear()
                        selectionMode = false
                    }, enabled = selected.isNotEmpty()) { Text("Block selected") }
                    TextButton(onClick = { selectionMode = false; selected.clear() }) { Text("Cancel") }
                } else {
                    TextButton(onClick = { selectionMode = true }) { Text("Select") }
                    TextButton(onClick = onCompose) { Text("Compose") }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search") },
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Hide OTP", style = MaterialTheme.typography.bodySmall)
                Switch(checked = hideOtp, onCheckedChange = { hideOtp = it })
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(grouped, key = { it.first }) { (sender, latest) ->
                Card(Modifier.fillMaxWidth().padding(8.dp).combinedClickable(
                    onClick = { if (!selectionMode) onOpenConversation(sender) },
                    onLongClick = { selectionMode = true; if (!selected.contains(sender)) selected.add(sender) }
                )) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (selectionMode) {
                            Checkbox(
                                checked = selected.contains(sender),
                                onCheckedChange = { checked ->
                                    if (checked) selected.add(sender) else selected.remove(sender)
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            val displayName = ContactNameResolver.nameFor(ctx, sender) ?: sender
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(displayName, style = MaterialTheme.typography.labelLarge)
                                    if (latest.forwardingStatus == Message.STATUS_SENT) {
                                        Text(" >>", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Text("${SimLabel.label(ctx, latest.subscriptionId)} • ${formatTime(latest.receivedAt)}", style = MaterialTheme.typography.bodySmall)
                            }
                            Text(latest.body, maxLines = 2)
                            Text("Status: ${if (latest.forwardingStatus == Message.STATUS_BLOCKED) "NOT FORWARDED" else latest.forwardingStatus}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(ts: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(ts))