package com.ni6hant.smsforwarder

import android.app.Application

class SmsForwarderApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // No remote init; local only.
    }
}