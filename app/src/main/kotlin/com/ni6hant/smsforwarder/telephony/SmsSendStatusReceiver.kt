package com.ni6hant.smsforwarder.telephony

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ni6hant.smsforwarder.data.db.DatabaseProvider
import com.ni6hant.smsforwarder.data.db.Message
import com.ni6hant.smsforwarder.data.repository.MessageRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmsSendStatusReceiver : BroadcastReceiver() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("id", -1L)
        if (id < 0) return
        val resultCode = resultCode
        android.util.Log.d("SmsSendStatus", "action=${intent.action} id=$id resultCode=$resultCode")

        scope.launch {
            val db = DatabaseProvider.get(context)
            val repo = MessageRepository(db)
            val msg = db.messageDao().getById(id) ?: return@launch
            when (intent.action) {
                "SMS_SENT_RESULT" -> {
                    val status = if (resultCode == android.app.Activity.RESULT_OK) Message.STATUS_SENT else Message.STATUS_FAILED
                    val reason = if (resultCode == android.app.Activity.RESULT_OK) null else "resultCode=$resultCode"
                    repo.updateStatus(id, status, reason)
                }
                "SMS_DELIVERED_RESULT" -> {
                    if (resultCode == android.app.Activity.RESULT_OK) {
                        repo.updateStatus(id, Message.STATUS_DELIVERED, null)
                    }
                }
            }
        }
    }
}