package com.example.travelcopilot.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.travelcopilot.ui.screens.ChatScreen
import com.example.travelcopilot.ui.screens.TripDetailScreen
import com.example.travelcopilot.ui.screens.TripMapScreen
import com.example.travelcopilot.ui.screens.TripScreen
import com.example.travelcopilot.ui.screens.home.HomeRoute
import com.example.travelcopilot.ui.screens.settings.SettingsRoute
import com.example.travelcopilot.ui.screens.storage.StorageScreenRoute
import com.example.travelcopilot.ui.screens.trip.CreateTripScreen
import com.example.travelcopilot.viewmodel.map.TripMapViewModel

@Composable
fun NavigationGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {

        // =========================================================
        // HOME
        // =========================================================

        composable(Routes.HOME) {
            HomeRoute(
                navController = navController
            )
        }

        // =========================================================
        // MAP
        // =========================================================

        composable(
            route = Routes.MAP_WITH_LOCATION,
            arguments = listOf(
                navArgument("lat") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument("lng") { 
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            val viewModel: TripMapViewModel = hiltViewModel()
            val uiState = viewModel.uiState.collectAsState().value

            TripMapScreen(
                uiState = uiState,
                onAction = { action ->
                    when (action) {
                        TripMapAction.EndTrip -> viewModel.endTrip()
                        TripMapAction.OpenGoogleMaps -> viewModel.launchNavigation()
                    }
                }
            )
        }

        // =========================================================
        // TRIPS LIST
        // =========================================================

        composable(Routes.TRIPS) {
            TripScreen(
                onOpenChat = { tripId ->
                    navController.navigate(Routes.chat(tripId))
                },
                onNavigateToWorldMap = {
                    navController.navigate(Routes.WORLD_MAP)
                },
                onNavigateToCreateTrip = {
                    navController.navigate(Routes.CREATE_TRIP)
                },
                onNavigateToTripDetail = { tripId ->
                    navController.navigate(Routes.tripDetail(tripId))
                }
            )
        }

        // =========================================================
        // WORLD MAP
        // =========================================================

        composable(Routes.WORLD_MAP) {
            val viewModel: TripMapViewModel = hiltViewModel()
            val uiState = viewModel.uiState.collectAsState().value

            TripMapScreen(
                uiState = uiState,
                onAction = { action ->
                    when (action) {
                        TripMapAction.EndTrip -> viewModel.endTrip()
                        TripMapAction.OpenGoogleMaps -> viewModel.launchNavigation()
                    }
                }
            )
        }

        // =========================================================
        // CREATE TRIP
        // =========================================================

        composable(Routes.CREATE_TRIP) {
            CreateTripScreen(
                onTripCreated = { tripId ->
                    navController.navigate(Routes.tripDetail(tripId)) {
                        popUpTo(Routes.HOME)
                    }
                },
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // =========================================================
        // TRIP DETAIL
        // =========================================================

        composable(
            route = Routes.TRIP_DETAIL,
            arguments = listOf(
                navArgument("tripId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getLong("tripId") ?: return@composable
            TripDetailScreen(
                navController = navController,
                tripId = tripId
            )
        }

        // =========================================================
        // CHAT
        // =========================================================

        composable(
            route = Routes.CHAT,
            arguments = listOf(
                navArgument("tripId") { type = NavType.LongType }
            )
        ) {
            ChatScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // =========================================================
        // STORAGE
        // =========================================================

        composable(Routes.STORAGE) {
            StorageScreenRoute(navController = navController)
        }

        // =========================================================
        // SETTINGS
        // =========================================================

        composable(Routes.SETTINGS) {
            SettingsRoute()
        }
    }
}
