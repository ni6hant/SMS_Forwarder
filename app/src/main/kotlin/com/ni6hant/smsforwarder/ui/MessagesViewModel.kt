package com.ni6hant.smsforwarder.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ni6hant.smsforwarder.data.db.DatabaseProvider
import com.ni6hant.smsforwarder.data.db.Message
import com.ni6hant.smsforwarder.data.repository.MessageRepository
import com.ni6hant.smsforwarder.telephony.SmsImporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MessagesViewModel(app: Application) : AndroidViewModel(app) {
    private val db = DatabaseProvider.get(app)
    private val repo = MessageRepository(db)

    val inbox: StateFlow<List<Message>> = repo.observeInbox()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blocked: StateFlow<List<Message>> = repo.observeBlocked()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sent: StateFlow<List<Message>> = repo.observeSent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun delete(message: Message) = viewModelScope.launch { repo.delete(message) }

    fun deleteEverywhere(context: android.content.Context, message: Message) = viewModelScope.launch {
        repo.deleteFromPhone(context, message)
        repo.delete(message)
    }
    fun clearBlocked() = viewModelScope.launch { repo.deleteAllBlocked() }

    private val _importResult = MutableStateFlow<Int?>(null)
    val importResult: StateFlow<Int?> = _importResult.asStateFlow()

    fun importExisting(context: android.content.Context) = viewModelScope.launch {
        val count = SmsImporter.importExisting(context)
        _importResult.value = count
    }

    fun clearImportResult() {
        _importResult.value = null
    }
}