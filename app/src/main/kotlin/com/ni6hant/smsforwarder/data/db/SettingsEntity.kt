package com.ni6hant.smsforwarder.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 0,
    val destination: String? = null,
    val forwardingEnabled: Boolean = false,
    val destinationConfirmed: Boolean = false,
    val themeMode: String = "system",
    val consentGranted: Boolean = false,
    val lastForwardedSender: String? = null
) {
    companion object {
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
    }
}