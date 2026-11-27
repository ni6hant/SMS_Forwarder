package com.ni6hant.smsforwarder.data.repository

import com.ni6hant.smsforwarder.data.db.AppDatabase
import com.ni6hant.smsforwarder.data.db.Message
import kotlinx.coroutines.flow.Flow

class MessageRepository(private val db: AppDatabase) {
    fun observeInbox(): Flow<List<Message>> = db.messageDao().observeByFolder(Message.FOLDER_INBOX)
    fun observeBlocked(): Flow<List<Message>> = db.messageDao().observeByFolder(Message.FOLDER_BLOCKED)

    suspend fun save(message: Message): Long = db.messageDao().insert(message)

    suspend fun updateStatus(id: Long, status: String, reason: String? = null) {
        val existing = db.messageDao().getById(id) ?: return
        db.messageDao().update(existing.copy(forwardingStatus = status, failureReason = reason))
    }

    suspend fun delete(message: Message) = db.messageDao().delete(message)
    suspend fun deleteAllBlocked() = db.messageDao().deleteAllInFolder(Message.FOLDER_BLOCKED)
}