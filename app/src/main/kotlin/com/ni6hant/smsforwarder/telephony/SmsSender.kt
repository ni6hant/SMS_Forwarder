package com.ni6hant.smsforwarder.telephony

import android.content.Context
import android.os.Build
import android.telephony.SmsManager

object SmsSender {
    fun send(context: Context, destination: String, body: String, subscriptionId: Int = -1, onResult: (Boolean, String?) -> Unit) {
        try {
            val smsManager = if (subscriptionId > 0 && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                SmsManager.getSmsManagerForSubscriptionId(subscriptionId)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                context.getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            } ?: run {
                onResult(false, "no_sms_manager")
                return
            }
            val parts = smsManager.divideMessage(body)
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(destination, null, parts, null, null)
            } else {
                smsManager.sendTextMessage(destination, null, body, null, null)
            }
            onResult(true, null)
        } catch (e: Exception) {
            onResult(false, e.javaClass.simpleName)
        }
    }
}