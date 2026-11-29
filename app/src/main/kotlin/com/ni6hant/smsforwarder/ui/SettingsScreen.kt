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
import com.ni6hant.smsforwarder.telephony.SmsSender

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
    var destInput by remember(settings.destination) { mutableStateOf(settings.destination ?: "") }

    Column(Modifier.fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("SMS Forwarder Open Source", style = MaterialTheme.typography.headlineSmall)
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Theme:")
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
        Button(
            onClick = { settingsVm.setDestination(destInput, true) },
            enabled = destInput.isNotBlank()
        ) { Text("Save destination") }
        saveStatus?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Forwarding: ${if (settings.forwardingEnabled) "ON" else "OFF"}")
            Spacer(Modifier.width(12.dp))
            Button(onClick = { settingsVm.setForwarding(!settings.forwardingEnabled) }, enabled = settings.destinationConfirmed) {
                Text(if (settings?.forwardingEnabled == true) "Disable" else "Enable")
            }
        }
        Text("Consent: ${if (settings.consentGranted) "Granted" else "Not granted"}")
        Button(onClick = { settingsVm.setConsent(false) }, enabled = settings.consentGranted) {
            Text("Revoke consent")
        }
        Button(onClick = { messagesVm.importExisting(ctx) }, enabled = settings.consentGranted) {
            Text("Sync with phone SMS store")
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
            Button(onClick = { SmsProcessor.process(ctx, "CP-blnkit-S", "Your OTP is 1234", subscriptionId = 1) }) {
                Text("Simulate short-code (subId 1)")
            }
            Button(onClick = {
                val dest = settings.destination ?: "+919651138892"
                SmsSender.send(ctx, dest, "status test", 99999, { s, r -> android.util.Log.d("TestSend", "onResult success=$s reason=$r") })
            }) {
                Text("Test send status (debug)")
            }
            Button(onClick = { SmsProcessor.process(ctx, "CP-blnkit-S", "Your OTP is 1234", subscriptionId = 2) }) {
                Text("Simulate short-code (subId 2)")
            }
            if (BuildConfig.DEBUG) {
                Button(onClick = {
                    val dest = settings.destination ?: "+919651138892"
                    val variants = listOf(
                        "From JD-JIOMRT-S: 936866 is the OTP to log in to your JioMart Account(valid for 3 mins). Do not share it with anyone for security reasons.",
                        "936866 is the OTP to log in to your JioMart Account(valid for 3 mins). Do not share it with anyone for security reasons.",
                        "936866 is the OTP to log in to your JioMart Account(valid for 3 mins).",
                        "Do not share it with anyone for security reasons.",
                        "936866",
                        "OTP"
                    )
                    variants.forEach { v ->
                        android.telephony.SmsManager.getDefault().sendTextMessage(dest, null, v, null, null)
                    }
                }) {
                    Text("Send test variants (debug)")
                }
            }
        }
    }
}