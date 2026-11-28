package com.ni6hant.smsforwarder.telephony

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION &&
            intent.action != Telephony.Sms.Intents.SMS_DELIVER_ACTION
        ) return
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (messages.isEmpty()) return

        val sender = messages.firstOrNull()?.originatingAddress ?: return
        val body = StringBuilder()
        for (m in messages) {
            body.append(m.messageBody ?: "")
        }
        val subscriptionId = intent.getIntExtra("subscription", intent.getIntExtra("slot", -1))
        SmsProcessor.process(context, sender, body.toString(), subscriptionId = subscriptionId)
    }
}