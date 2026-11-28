package com.ni6hant.smsforwarder

import android.app.role.RoleManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ni6hant.smsforwarder.data.db.SettingsEntity
import com.ni6hant.smsforwarder.ui.ConsentScreen
import com.ni6hant.smsforwarder.ui.MessagesViewModel
import com.ni6hant.smsforwarder.ui.SettingsViewModel
import com.ni6hant.smsforwarder.ui.SmsForwarderApp
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val roleLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { }
    private val phoneStateLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    private val contactsLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settingsVm: SettingsViewModel = viewModel()
            val messagesVm: MessagesViewModel = viewModel()
            val settings by settingsVm.settings.collectAsState()
            var ready by remember { mutableStateOf(false) }
            LaunchedEffect(settings) {
                android.util.Log.d("MainActivity", "settings=$settings")
            }
            LaunchedEffect(Unit) {
                delay(150)
                ready = true
            }
            val darkTheme = when (settings.themeMode) {
                SettingsEntity.THEME_LIGHT -> false
                SettingsEntity.THEME_DARK -> true
                else -> isSystemInDarkTheme()
            }
            MaterialTheme(colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme()) {
                if (!ready) {
                    // Avoid flashing consent screen before settings load.
                } else if (!settings.consentGranted) {
                    ConsentScreen(
                        onAccept = { settingsVm.setConsent(true) },
                        onDecline = { finish() }
                    )
                } else {
                    LaunchedEffect(Unit) {
                        requestDefaultSmsRoleIfNeeded()
                        requestPhoneStateIfNeeded()
                        requestContactsIfNeeded()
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
        if (checkSelfPermission(android.Manifest.permission.READ_PHONE_STATE) == android.content.pm.PackageManager.PERMISSION_GRANTED) return
        phoneStateLauncher.launch(android.Manifest.permission.READ_PHONE_STATE)
    }

    private fun requestContactsIfNeeded() {
        if (checkSelfPermission(android.Manifest.permission.READ_CONTACTS) == android.content.pm.PackageManager.PERMISSION_GRANTED) return
        contactsLauncher.launch(android.Manifest.permission.READ_CONTACTS)
    }
}