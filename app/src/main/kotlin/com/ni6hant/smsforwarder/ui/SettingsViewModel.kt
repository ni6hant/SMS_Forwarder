package com.ni6hant.smsforwarder.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ni6hant.smsforwarder.data.db.DatabaseProvider
import com.ni6hant.smsforwarder.data.db.SettingsEntity
import com.ni6hant.smsforwarder.data.repository.BlockListRepository
import com.ni6hant.smsforwarder.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val db = DatabaseProvider.get(app)
    private val settingsRepo = SettingsRepository(db)
    private val blockRepo = BlockListRepository(db)

    val settings: StateFlow<SettingsEntity> = settingsRepo.observe()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsEntity())

    val blocked: StateFlow<Set<String>> = blockRepo.observeNormalized()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun setDestination(dest: String, confirmed: Boolean) = viewModelScope.launch {
        settingsRepo.setDestination(dest.trim(), confirmed)
    }

    fun setForwarding(enabled: Boolean) = viewModelScope.launch {
        settingsRepo.setForwardingEnabled(enabled)
    }

    fun block(sender: String) = viewModelScope.launch { blockRepo.block(sender) }
    fun unblock(sender: String) = viewModelScope.launch { blockRepo.unblock(sender) }
}