package com.ni6hant.smsforwarder.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 0,
    val destination: String? = null,
    val forwardingEnabled: Boolean = false,
    val destinationConfirmed: Boolean = false
)