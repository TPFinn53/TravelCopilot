package com.example.travelcopilot.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.example.travelcopilot.ui.screens.main.MainScreen
import com.example.travelcopilot.ui.screens.TripScreen
import com.example.travelcopilot.ui.screens.ChatScreen
import com.example.travelcopilot.ui.screens.settings.SettingsRoute
import com.example.travelcopilot.ui.storage.StorageSettingsScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomBar(navController)
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = Screen.Main.route,
            modifier = Modifier.padding(padding)
        ) {

            composable("storage_settings") {
                StorageSettingsScreen()
            }

            composable("settings") {
                SettingsRoute()
            }

            composable(Screen.Main.route) {
                MainScreen()
            }

            composable(Screen.Trip.route) {
                TripScreen(
                    onOpenChat = { navController.popBackStack() }
                )
            }

            composable(Screen.Chat.route) {
                ChatScreen(
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}