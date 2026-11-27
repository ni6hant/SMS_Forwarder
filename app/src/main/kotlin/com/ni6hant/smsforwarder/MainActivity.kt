package com.ni6hant.smsforwarder

import android.app.role.RoleManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ni6hant.smsforwarder.ui.MessagesViewModel
import com.ni6hant.smsforwarder.ui.SettingsViewModel
import com.ni6hant.smsforwarder.ui.SmsForwarderApp

class MainActivity : ComponentActivity() {
    private val roleLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestDefaultSmsRoleIfNeeded()
        setContent {
            MaterialTheme {
                val settingsVm: SettingsViewModel = viewModel()
                val messagesVm: MessagesViewModel = viewModel()
                SmsForwarderApp(settingsVm, messagesVm)
            }
        }
    }

    private fun requestDefaultSmsRoleIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        val rm = getSystemService(RoleManager::class.java) ?: return
        if (rm.isRoleHeld(RoleManager.ROLE_SMS)) return
        val intent = rm.createRequestRoleIntent(RoleManager.ROLE_SMS)
        roleLauncher.launch(intent)
    }
}