package com.ni6hant.smsforwarder.telephony

import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SubscriptionManager

object SimLabel {
    fun label(context: Context, subscriptionId: Int): String {
        if (subscriptionId < 0) return "Unknown SIM"
        return try {
            if (context.checkSelfPermission(android.Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED) {
                val sm = context.getSystemService(SubscriptionManager::class.java)
                val info = sm?.getActiveSubscriptionInfo(subscriptionId)
                val slot = info?.simSlotIndex
                if (slot != null && slot >= 0) "SIM ${slot + 1}" else "SIM $subscriptionId"
            } else {
                "SIM $subscriptionId"
            }
        } catch (e: Exception) {
            "SIM $subscriptionId"
        }
    }
}