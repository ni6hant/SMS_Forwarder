package com.ni6hant.smsforwarder.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ni6hant.smsforwarder.data.db.SettingsEntity

@Composable
fun SettingsScreen(settingsVm: SettingsViewModel) {
    val settings by settingsVm.settings.collectAsState()
    val blocked by settingsVm.blocked.collectAsState()
    var destInput by remember(settings.destination) { mutableStateOf(settings.destination ?: "") }
    var confirmChecked by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("SMS Forwarder", style = MaterialTheme.typography.headlineSmall)
        Text("Disclosure: This app can automatically forward incoming SMS to a destination you configure. SMS may contain sensitive information. Forwarding is OFF by default. Enable only after you understand and accept this.")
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
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Text("Forwarding: ${if (settings.forwardingEnabled) "ON" else "OFF"}")
            Spacer(Modifier.width(12.dp))
            Button(onClick = { settingsVm.setForwarding(!settings.forwardingEnabled) }, enabled = settings.destinationConfirmed) {
                Text(if (settings.forwardingEnabled) "Disable" else "Enable")
            }
        }
        Text("Blocked senders: ${blocked.size}")
        blocked.forEach { b ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(b)
                TextButton(onClick = { settingsVm.unblock(b) }) { Text("Unblock") }
            }
        }
    }
}