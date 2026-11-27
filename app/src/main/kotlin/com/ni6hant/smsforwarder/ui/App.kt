package com.ni6hant.smsforwarder.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun SmsForwarderApp(settingsVm: SettingsViewModel, messagesVm: MessagesViewModel) {
    val nav = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = { nav.navigate("inbox") },
                    label = { Text("Inbox") },
                    icon = {}
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { nav.navigate("blocked") },
                    label = { Text("Blocked") },
                    icon = {}
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { nav.navigate("settings") },
                    label = { Text("Settings") },
                    icon = {}
                )
            }
        }
    ) { pad ->
        NavHost(navController = nav, startDestination = "inbox", modifier = Modifier.padding(pad)) {
            composable("inbox") { InboxScreen(messagesVm, settingsVm) }
            composable("blocked") { BlockedScreen(messagesVm) }
            composable("settings") { SettingsScreen(settingsVm) }
        }
    }
}