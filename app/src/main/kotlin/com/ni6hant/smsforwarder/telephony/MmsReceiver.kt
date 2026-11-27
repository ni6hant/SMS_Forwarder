package com.ni6hant.smsforwarder.telephony

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // MMS not supported in v1; no-op to satisfy default SMS role.
    }
}