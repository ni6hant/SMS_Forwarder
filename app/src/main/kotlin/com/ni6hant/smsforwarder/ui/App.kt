package com.ni6hant.smsforwarder.ui

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun SmsForwarderApp(settingsVm: SettingsViewModel, messagesVm: MessagesViewModel) {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    Scaffold(
        bottomBar = {
            NavigationBar {
                val items = listOf("inbox" to "Forward", "sent" to "Sent", "blocked" to "Don't Forward", "settings" to "Settings")
                items.forEach { (route, label) ->
                    NavigationBarItem(
                        selected = currentRoute == route || currentRoute?.startsWith("conversation") == true && route == "inbox",
                        onClick = {
                            nav.navigate(route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        label = { Text(label) },
                        icon = {},
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { pad ->
        NavHost(navController = nav, startDestination = "inbox", modifier = Modifier.padding(pad)) {
            composable("inbox") { InboxScreen(messagesVm, settingsVm, { sender -> nav.navigate("conversation/${Uri.encode(sender)}") }, { nav.navigate("compose") }) }
            composable("sent") { SentScreen(messagesVm) }
            composable("blocked") { BlockedScreen(messagesVm, settingsVm) { sender -> nav.navigate("conversation/${Uri.encode(sender)}") } }
            composable("settings") { SettingsScreen(settingsVm, messagesVm) }
            composable("compose") { ComposeScreen(messagesVm) { nav.popBackStack() } }
            composable(
                "conversation/{sender}",
                arguments = listOf(navArgument("sender") { type = NavType.StringType })
            ) { entry ->
                val sender = Uri.decode(entry.arguments?.getString("sender") ?: "")
                Column(Modifier.fillMaxSize()) {
                    TextButton(onClick = { nav.popBackStack() }) { Text("Back") }
                    ConversationScreen(messagesVm, sender)
                }
            }
        }
    }
}