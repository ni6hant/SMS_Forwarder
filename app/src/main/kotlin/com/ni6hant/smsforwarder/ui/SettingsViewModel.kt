package com.ni6hant.smsforwarder.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ni6hant.smsforwarder.data.db.DatabaseProvider
import com.ni6hant.smsforwarder.data.db.SettingsEntity
import com.ni6hant.smsforwarder.data.repository.BlockListRepository
import com.ni6hant.smsforwarder.data.repository.MessageRepository
import com.ni6hant.smsforwarder.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val db = DatabaseProvider.get(app)
    private val settingsRepo = SettingsRepository(db)
    private val blockRepo = BlockListRepository(db)
    private val messageRepo = MessageRepository(db)

    val settings: StateFlow<SettingsEntity> = settingsRepo.observe()
        .map { it ?: SettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsEntity())

    val blocked: StateFlow<Set<String>> = blockRepo.observeNormalized()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _saveStatus = MutableStateFlow<String?>(null)
    val saveStatus: StateFlow<String?> = _saveStatus.asStateFlow()

    fun setDestination(dest: String, confirmed: Boolean) = viewModelScope.launch {
        settingsRepo.setDestination(dest.trim(), confirmed)
        _saveStatus.value = "Destination saved"
        kotlinx.coroutines.delay(10_000)
        _saveStatus.value = null
    }

    fun setForwarding(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.setForwardingEnabled(enabled)
    }

    fun setThemeMode(mode: String) = viewModelScope.launch {
        settingsRepo.setThemeMode(mode)
    }

    fun setConsent(granted: Boolean) = viewModelScope.launch {
        android.util.Log.d("SettingsVM", "setConsent called granted=$granted")
        settingsRepo.setConsent(granted)
        if (!granted) settingsRepo.setForwardingEnabled(false)
        android.util.Log.d("SettingsVM", "setConsent done")
    }

    fun block(sender: String) = viewModelScope.launch {
        blockRepo.block(sender)
        messageRepo.moveSenderToBlocked(sender)
    }
    fun unblock(sender: String) = viewModelScope.launch {
        blockRepo.unblock(sender)
        messageRepo.moveSenderToInbox(sender)
    }
}