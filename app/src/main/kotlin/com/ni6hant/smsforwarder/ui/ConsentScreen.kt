package com.ni6hant.smsforwarder.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ConsentScreen(
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("SMS Forwarding Consent", style = MaterialTheme.typography.headlineSmall)
            Text(
                "This app can read incoming SMS messages and forward their contents and sender " +
                    "information to a phone number you configure. SMS may contain one-time passwords, " +
                    "banking alerts, and other private or sensitive information."
            )
            Text(
                "Forwarding is off by default and will only start after you explicitly accept and " +
                    "configure a destination. You can view or revoke this consent at any time in Settings, " +
                    "which immediately stops forwarding."
            )
            Text(
                "Permissions: SMS access is needed to read and forward messages; phone state access " +
                    "identifies which SIM received a message; contacts access shows saved names instead of numbers."
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = onAccept) { Text("I Agree") }
                OutlinedButton(onClick = onDecline) { Text("Decline & Exit") }
            }
        }
    }
}