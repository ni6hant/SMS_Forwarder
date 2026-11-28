package com.ni6hant.smsforwarder

import android.app.role.RoleManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import android.Manifest
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ni6hant.smsforwarder.data.db.SettingsEntity
import com.ni6hant.smsforwarder.ui.ConsentScreen
import com.ni6hant.smsforwarder.ui.MessagesViewModel
import com.ni6hant.smsforwarder.ui.SettingsViewModel
import com.ni6hant.smsforwarder.ui.SmsForwarderApp

class MainActivity : ComponentActivity() {
    private val roleLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { }
    private val phoneStateLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settingsVm: SettingsViewModel = viewModel()
            val messagesVm: MessagesViewModel = viewModel()
            val settings by settingsVm.settings.collectAsState()
            val darkTheme = when (settings.themeMode) {
                SettingsEntity.THEME_LIGHT -> false
                SettingsEntity.THEME_DARK -> true
                else -> isSystemInDarkTheme()
            }
            MaterialTheme(colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()) {
                if (!settings.consentGranted) {
                    ConsentScreen(
                        onAccept = { settingsVm.setConsent(true) },
                        onDecline = { finish() }
                    )
                } else {
                    LaunchedEffect(Unit) {
                        requestDefaultSmsRoleIfNeeded()
                        requestPhoneStateIfNeeded()
                    }
                    SmsForwarderApp(settingsVm, messagesVm)
                }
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

    private fun requestPhoneStateIfNeeded() {
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED) return
        phoneStateLauncher.launch(Manifest.permission.READ_PHONE_STATE)
    }
}