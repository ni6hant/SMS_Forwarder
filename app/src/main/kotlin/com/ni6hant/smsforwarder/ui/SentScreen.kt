package com.ni6hant.smsforwarder.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ni6hant.smsforwarder.data.db.Message
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SentScreen(messagesVm: MessagesViewModel) {
    val msgs by messagesVm.sent.collectAsState()
    Column(Modifier.fillMaxSize()) {
        Text("Sent", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(12.dp))
        LazyColumn {
            items(msgs.sortedByDescending { it.receivedAt }, key = { it.id }) { m ->
                Card(Modifier.fillMaxWidth().padding(8.dp)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("To: ${m.sender}", style = MaterialTheme.typography.labelLarge)
                        Text(m.body)
                        Text(SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(m.receivedAt)), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}