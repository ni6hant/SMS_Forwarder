package com.ni6hant.smsforwarder.data.repository

import com.ni6hant.smsforwarder.data.db.AppDatabase
import com.ni6hant.smsforwarder.data.db.SettingsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(private val db: AppDatabase) {
    fun observe(): Flow<SettingsEntity> = db.settingsDao().observe().map { it ?: SettingsEntity() }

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
        db.settingsDao().upsert(cur.copy(consentGranted = granted))
    }
}