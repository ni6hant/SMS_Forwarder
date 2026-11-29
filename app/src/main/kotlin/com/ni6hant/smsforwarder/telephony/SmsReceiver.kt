package com.ni6hant.smsforwarder.telephony

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION &&
            intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION
        ) return
        val pendingResult = goAsync()
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        android.util.Log.d("SmsReceiver", "action=${intent.action} msgCount=${messages?.size ?: 0}")
        val sender = messages?.firstOrNull()?.originatingAddress
            ?: intent.getStringExtra("sender")
            ?: intent.getStringExtra("address")
            ?: "Unknown"
        val body = StringBuilder()
        if (messages != null && messages.isNotEmpty()) {
            for (m in messages) {
                body.append(m.messageBody ?: "")
            }
        } else {
            body.append(intent.getStringExtra("body") ?: "")
        }
        if (body.isEmpty() && messages.isNullOrEmpty()) {
            pendingResult.finish()
            return
        }
        val subscriptionId = intent.getIntExtra("subscription", intent.getIntExtra("slot", -1))
        android.util.Log.d("SmsReceiver", "sender=$sender subId=$subscriptionId")
        SmsProcessor.process(context, sender, body.toString(), subscriptionId = subscriptionId)
        // Finish pending result after a delay to allow async send to be queued.
        kotlinx.coroutines.GlobalScope.launch {
            kotlinx.coroutines.delay(5000)
            pendingResult.finish()
        }
    }
}