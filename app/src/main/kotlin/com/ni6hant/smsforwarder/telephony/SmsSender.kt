package com.ni6hant.smsforwarder.telephony

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.SmsManager

object SmsSender {
    fun send(context: Context, destination: String, body: String, messageId: Long, onResult: (Boolean, String?) -> Unit) {
        try {
            @Suppress("DEPRECATION")
            val sms = SmsManager.getDefault() ?: run {
                onResult(false, "no_sms_manager")
                return
            }
            val sentPI = PendingIntent.getBroadcast(
                context,
                messageId.toInt(),
                Intent("SMS_SENT_RESULT").setPackage(context.packageName).putExtra("id", messageId),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val deliveredPI = PendingIntent.getBroadcast(
                context,
                (messageId + 100000).toInt(),
                Intent("SMS_DELIVERED_RESULT").setPackage(context.packageName).putExtra("id", messageId),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val parts = sms.divideMessage(body)
            android.util.Log.d("SmsSender", "sending to=$destination parts=${parts.size} id=$messageId")
            if (parts.size > 1) {
                sms.sendMultipartTextMessage(
                    destination,
                    null,
                    parts,
                    ArrayList(parts.map { sentPI }),
                    ArrayList(parts.map { deliveredPI })
                )
            } else {
                sms.sendTextMessage(destination, null, body, sentPI, deliveredPI)
            }
            onResult(true, "queued")
        } catch (e: Exception) {
            android.util.Log.e("SmsSender", "send failed", e)
            onResult(false, e.javaClass.simpleName)
        }
    }
}