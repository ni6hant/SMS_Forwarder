package com.ni6hant.smsforwarder.telephony

import android.content.Context
import android.provider.Telephony
import com.ni6hant.smsforwarder.data.db.DatabaseProvider
import com.ni6hant.smsforwarder.data.db.Message
import com.ni6hant.smsforwarder.data.repository.MessageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object SmsImporter {
    suspend fun importExisting(context: Context): Int = withContext(Dispatchers.IO) {
        val db = DatabaseProvider.get(context)
        val repo = MessageRepository(db)
        var imported = 0
        try {
            val cursor = context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE, Telephony.Sms.SUBSCRIPTION_ID),
                null, null, "${Telephony.Sms.DATE} ASC"
            )
            cursor?.use {
                val addrIdx = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val bodyIdx = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
                val dateIdx = it.getColumnIndexOrThrow(Telephony.Sms.DATE)
                val subIdx = it.getColumnIndex(Telephony.Sms.SUBSCRIPTION_ID)
                while (it.moveToNext()) {
                    val sender = it.getString(addrIdx) ?: continue
                    val body = it.getString(bodyIdx) ?: ""
                    val date = it.getLong(dateIdx)
                    val subId = if (subIdx >= 0) it.getInt(subIdx) else -1
                    val existing = db.messageDao().getBySender(sender)
                    val isDup = existing.any { m -> m.body == body && m.receivedAt == date }
                    if (isDup) continue
                    repo.save(
                        Message(
                            sender = sender,
                            body = body,
                            receivedAt = date,
                            folder = Message.FOLDER_INBOX,
                            forwardingStatus = Message.STATUS_IMPORTED,
                            failureReason = "not_forwarded_imported",
                            subscriptionId = subId
                        )
                    )
                    imported++
                }
            }
        } catch (e: Exception) {
            // Permission or provider unavailable; ignore.
        }
        imported
    }
}