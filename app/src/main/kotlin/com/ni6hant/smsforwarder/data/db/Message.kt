package com.ni6hant.smsforwarder.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "messages",
    indices = [Index(value = ["sender"]), Index(value = ["receivedAt"])]
)
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val body: String,
    val receivedAt: Long,
    val folder: String,
    val forwardingStatus: String,
    val failureReason: String? = null,
    val subscriptionId: Int = -1
) {
    companion object {
        const val FOLDER_INBOX = "INBOX"
        const val FOLDER_BLOCKED = "BLOCKED"
        const val FOLDER_SENT = "SENT"
        const val STATUS_NONE = "NONE"
        const val STATUS_QUEUED = "QUEUED"
        const val STATUS_SENT = "SENT"
        const val STATUS_FAILED = "FAILED"
        const val STATUS_DELIVERED = "DELIVERED"
        const val STATUS_LOOP_EXCLUDED = "LOOP_EXCLUDED"
        const val STATUS_BLOCKED = "BLOCKED"
        const val STATUS_DISABLED = "DISABLED"
        const val STATUS_UNSUPPORTED = "UNSUPPORTED"
        const val STATUS_IMPORTED = "IMPORTED"
    }
}