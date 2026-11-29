package com.ni6hant.smsforwarder.telephony

import android.content.Context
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

object SmsProcessor {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun process(context: Context, sender: String, body: String, receivedAt: Long = System.currentTimeMillis(), subscriptionId: Int = -1) {
        scope.launch {
            val db = DatabaseProvider.get(context)
            val msgRepo = MessageRepository(db)
            val settingsRepo = SettingsRepository(db)
            val blockRepo = BlockListRepository(db)

            val existing = db.messageDao().getBySender(sender)
            val isDup = existing.any { it.body == body && kotlin.math.abs(it.receivedAt - receivedAt) < 5000 }
            if (isDup) return@launch

            val settings = settingsRepo.get()
            if (!settings.consentGranted) return@launch

            // Handle STOP reply from forwarding destination: block the last forwarded sender.
            if (PhoneNormalizer.equalsNormalized(sender, settings.destination) &&
                body.trim().equals("STOP", ignoreCase = true)
            ) {
                val toBlock = settings.lastForwardedSender
                if (!toBlock.isNullOrBlank()) {
                    blockRepo.block(toBlock)
                    msgRepo.moveSenderToBlocked(toBlock)
                }
                settingsRepo.setLastForwardedSender(null)
                msgRepo.save(
                    Message(
                        sender = sender,
                        body = body,
                        receivedAt = receivedAt,
                        folder = Message.FOLDER_INBOX,
                        forwardingStatus = Message.STATUS_LOOP_EXCLUDED,
                        failureReason = "stop_command",
                        subscriptionId = subscriptionId
                    )
                )
                return@launch
            }

            val blocked = blockRepo.getAllRaw().toSet()
            val decision = MessagePolicy.decide(
                IncomingMessage(sender, body, receivedAt),
                settings.destination,
                settings.forwardingEnabled,
                blocked,
                settings.consentGranted
            )

            val id = msgRepo.save(
                Message(
                    sender = sender,
                    body = body,
                    receivedAt = receivedAt,
                    folder = decision.folder,
                    forwardingStatus = decision.forwardingStatus,
                    failureReason = decision.reason,
                    subscriptionId = subscriptionId
                )
            )

            if (decision.forward) {
                val dest = settings.destination ?: return@launch
                android.util.Log.d("SmsProcessor", "forwarding sender=$sender subId=$subscriptionId dest=$dest bodyLen=${body.length}")
                SmsSender.send(
                    context = context,
                    destination = dest,
                    body = "From $sender: $body",
                    messageId = id,
                    onResult = { success, reason ->
                        scope.launch {
                            android.util.Log.d("SmsProcessor", "send onResult success=$success reason=$reason id=$id")
                            if (success) {
                                msgRepo.updateStatus(id, Message.STATUS_SENT, null)
                                settingsRepo.setLastForwardedSender(sender)
                            } else {
                                msgRepo.updateStatus(id, Message.STATUS_FAILED, reason)
                            }
                        }
                    }
                )
            }
        }
    }
}