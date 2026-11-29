package com.ni6hant.smsforwarder.ui

import android.content.ContentValues
import android.provider.Telephony
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ni6hant.smsforwarder.data.db.DatabaseProvider
import com.ni6hant.smsforwarder.data.db.Message
import com.ni6hant.smsforwarder.data.repository.MessageRepository
import kotlinx.coroutines.launch

@Composable
fun ComposeScreen(messagesVm: MessagesViewModel, onDone: () -> Unit) {
    val ctx = LocalContext.current
    var recipient by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("New message", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = recipient, onValueChange = { recipient = it }, label = { Text("To") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
        Button(onClick = {
            if (recipient.isBlank() || body.isBlank()) return@Button
            try {
                val sm = ctx.getSystemService(android.telephony.SmsManager::class.java)
                sm.sendTextMessage(recipient, null, body, null, null)
                // store in phone SMS store
                val values = ContentValues().apply {
                    put(Telephony.Sms.ADDRESS, recipient)
                    put(Telephony.Sms.BODY, body)
                    put(Telephony.Sms.DATE, System.currentTimeMillis())
                    put(Telephony.Sms.TYPE, Telephony.Sms.MESSAGE_TYPE_SENT)
                    put(Telephony.Sms.READ, 1)
                }
                ctx.contentResolver.insert(Telephony.Sms.Sent.CONTENT_URI, values)
                // store in app DB
                scope.launch {
                    val db = DatabaseProvider.get(ctx)
                    MessageRepository(db).save(
                        Message(
                            sender = recipient,
                            body = body,
                            receivedAt = System.currentTimeMillis(),
                            folder = Message.FOLDER_SENT,
                            forwardingStatus = Message.STATUS_SENT,
                            failureReason = null
                        )
                    )
                }
            } catch (e: Exception) {
                // ignore
            }
            onDone()
        }, enabled = recipient.isNotBlank() && body.isNotBlank()) {
            Text("Send")
        }
    }
}