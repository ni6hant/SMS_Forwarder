package com.ni6hant.smsforwarder.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_senders")
data class BlockedSender(
    @PrimaryKey val normalizedNumber: String,
    val createdAt: Long
)