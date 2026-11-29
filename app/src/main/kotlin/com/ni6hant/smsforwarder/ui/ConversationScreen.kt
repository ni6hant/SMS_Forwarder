package com.ni6hant.smsforwarder.ui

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
fun ConversationScreen(messagesVm: MessagesViewModel, sender: String) {
    val all by messagesVm.inbox.collectAsState()
    val blocked by messagesVm.blocked.collectAsState()
    val ctx = LocalContext.current
    val displayName = ContactNameResolver.nameFor(ctx, sender) ?: sender
    val msgs = (all + blocked).filter { it.sender == sender }.sortedBy { it.receivedAt }
    Column(Modifier.fillMaxSize()) {
        Text("Conversation with $displayName", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(12.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(msgs, key = { it.id }) { m ->
                Card(Modifier.fillMaxWidth().padding(8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(m.body)
                            if (m.forwardingStatus == Message.STATUS_SENT) {
                                Text(" >>", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Text("${SimLabel.label(ctx, m.subscriptionId)} • ${formatTime(m.receivedAt)}", style = MaterialTheme.typography.bodySmall)
                        Text("Status: ${if (m.forwardingStatus == Message.STATUS_BLOCKED) "NOT FORWARDED" else m.forwardingStatus}", style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { messagesVm.deleteEverywhere(ctx, m) }) { Text("Delete") }
                    }
                }
            }
        }
    }
}

private fun formatTime(ts: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(ts))