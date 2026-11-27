package com.ni6hant.smsforwarder.telephony

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.ni6hant.smsforwarder.data.db.DatabaseProvider
import com.ni6hant.smsforwarder.data.db.Message
import com.ni6hant.smsforwarder.data.repository.BlockListRepository
import com.ni6hant.smsforwarder.data.repository.MessageRepository
import com.ni6hant.smsforwarder.data.repository.SettingsRepository
import com.ni6hant.smsforwarder.domain.IncomingMessage
import com.ni6hant.smsforwarder.domain.MessagePolicy
import com.ni6hant.smsforwarder.domain.PhoneNormalizer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (messages.isEmpty()) return

        // Assemble multipart content.
        val sender = messages.firstOrNull()?.originatingAddress ?: return
        val body = StringBuilder()
        for (m in messages) {
            body.append(m.messageBody ?: "")
        }
        val fullBody = body.toString()
        val receivedAt = System.currentTimeMillis()

        // Duplicate guard: skip if identical recent message exists.
        scope.launch {
            val db = DatabaseProvider.get(context)
            val msgRepo = MessageRepository(db)
            val settingsRepo = SettingsRepository(db)
            val blockRepo = BlockListRepository(db)

            // Check duplicate by sender+body within 5s
            val existing = db.messageDao().getBySender(sender)
            val isDup = existing.any { it.body == fullBody && kotlin.math.abs(it.receivedAt - receivedAt) < 5000 }
            if (isDup) return@launch

            val settings = settingsRepo.get()
            val blocked = blockRepo.getAllRaw().toSet()
            val decision = MessagePolicy.decide(
                IncomingMessage(sender, fullBody, receivedAt),
                settings.destination,
                settings.forwardingEnabled,
                blocked
            )

            val record = Message(
                sender = sender,
                body = fullBody,
                receivedAt = receivedAt,
                folder = decision.folder,
                forwardingStatus = decision.forwardingStatus,
                failureReason = decision.reason
            )
            val id = msgRepo.save(record)

            if (decision.forward) {
                // Forward via SmsSender
                val dest = settings.destination ?: return@launch
                SmsSender.send(
                    context = context,
                    destination = dest,
                    body = "From $sender: $fullBody",
                    onResult = { success, reason ->
                        scope.launch {
                            msgRepo.updateStatus(
                                id,
                                if (success) Message.STATUS_SENT else Message.STATUS_FAILED,
                                reason
                            )
                        }
                    }
                )
            }
        }
    }
}