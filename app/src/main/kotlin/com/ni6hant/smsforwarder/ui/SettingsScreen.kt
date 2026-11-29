package com.ni6hant.smsforwarder.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.widget.Toast
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import android.app.role.RoleManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.ni6hant.smsforwarder.BuildConfig
import com.ni6hant.smsforwarder.data.db.SettingsEntity
import com.ni6hant.smsforwarder.ui.MessagesViewModel
import com.ni6hant.smsforwarder.telephony.SmsProcessor

@Composable
fun SettingsScreen(settingsVm: SettingsViewModel, messagesVm: MessagesViewModel) {
    val settings by settingsVm.settings.collectAsState()
    val blocked by settingsVm.blocked.collectAsState()
    val saveStatus by settingsVm.saveStatus.collectAsState()
    val importResult by messagesVm.importResult.collectAsState()
    val ctx = LocalContext.current
    LaunchedEffect(importResult) {
        importResult?.let { count ->
            Toast.makeText(ctx, "Imported $count messages", Toast.LENGTH_SHORT).show()
            messagesVm.clearImportResult()
        }
    }
    val roleGranted = remember { (ctx.getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_SMS) == true) }
    var destInput by remember(settings.destination) { mutableStateOf(settings.destination ?: "") }
    var confirmChecked by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("SMS Forwarder Open Source", style = MaterialTheme.typography.headlineSmall)
        Text("Disclosure: This app can automatically forward incoming SMS to a destination you configure. SMS may contain sensitive information. Forwarding is OFF by default. Enable only after you understand and accept this.")
        Text("Default SMS role: ${if (roleGranted) "Granted" else "Not granted (receive/forward may be unavailable)"}")
        Text("Theme")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("system" to "System", "light" to "Light", "dark" to "Dark").forEach { (mode, label) ->
                Button(
                    onClick = { settingsVm.setThemeMode(mode) },
                    enabled = settings.themeMode != mode
                ) { Text(label) }
            }
        }
        OutlinedTextField(
            value = destInput,
            onValueChange = { destInput = it },
            label = { Text("Destination number") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Checkbox(checked = confirmChecked, onCheckedChange = { confirmChecked = it })
            Text("I confirm this destination and understand forwarding behavior")
        }
        Button(
            onClick = { settingsVm.setDestination(destInput, confirmChecked) },
            enabled = destInput.isNotBlank() && confirmChecked
        ) { Text("Save destination") }
        saveStatus?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Forwarding: ${if (settings.forwardingEnabled) "ON" else "OFF"}")
            Spacer(Modifier.width(12.dp))
            Button(onClick = { settingsVm.setForwarding(!settings.forwardingEnabled) }, enabled = settings.destinationConfirmed && roleGranted) {
                Text(if (settings?.forwardingEnabled == true) "Disable" else "Enable")
            }
        }
        Text("Consent: ${if (settings.consentGranted) "Granted" else "Not granted"}")
        Button(onClick = { settingsVm.setConsent(false) }, enabled = settings.consentGranted) {
            Text("Revoke consent")
        }
        Button(onClick = { messagesVm.importExisting(ctx) }, enabled = settings.consentGranted) {
            Text("Import existing SMS (not forwarded)")
        }
        Text("Blocked senders: ${blocked.size}")
        blocked.forEach { b ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(b)
                TextButton(onClick = { settingsVm.unblock(b) }) { Text("Unblock") }
            }
        }
        if (BuildConfig.DEBUG) {
            val ctx = LocalContext.current
            Button(onClick = { SmsProcessor.process(ctx, "CP-blnkit-S", "Your OTP is 1234") }) {
                Text("Simulate short-code SMS (debug)")
            }
        }
    }
}