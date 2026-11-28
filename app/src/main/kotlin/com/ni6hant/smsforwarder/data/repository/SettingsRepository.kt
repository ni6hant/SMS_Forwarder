package com.ni6hant.smsforwarder.data.repository

import com.ni6hant.smsforwarder.data.db.AppDatabase
import com.ni6hant.smsforwarder.data.db.SettingsEntity
import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val db: AppDatabase) {
    fun observe(): Flow<SettingsEntity?> = db.settingsDao().observe()

    suspend fun get(): SettingsEntity = db.settingsDao().get() ?: SettingsEntity()

    suspend fun setDestination(destination: String?, confirmed: Boolean) {
        val cur = get()
        db.settingsDao().upsert(cur.copy(destination = destination, destinationConfirmed = confirmed))
    }

    suspend fun setForwardingEnabled(enabled: Boolean) {
        val cur = get()
        db.settingsDao().upsert(cur.copy(forwardingEnabled = enabled))
    }

    suspend fun setThemeMode(mode: String) {
        val cur = get()
        db.settingsDao().upsert(cur.copy(themeMode = mode))
    }

    suspend fun setConsent(granted: Boolean) {
        val cur = get()
        android.util.Log.d("SettingsRepo", "setConsent granted=$granted cur=$cur")
        db.settingsDao().upsert(cur.copy(consentGranted = granted))
        android.util.Log.d("SettingsRepo", "upsert done")
    }

    suspend fun setLastForwardedSender(sender: String?) {
        val cur = get()
        db.settingsDao().upsert(cur.copy(lastForwardedSender = sender))
    }
}