package com.example.travelcopilot.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.travelcopilot.ui.screens.TripMapScreen
import com.example.travelcopilot.ui.screens.home.HomeRoute
import com.example.travelcopilot.viewmodel.map.TripMapViewModel

object Routes {
    const val HOME = "home"
    const val TRIP_MAP = "trip_map"
}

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
        // TRIP MAP
        // =========================================================

        composable(Routes.TRIP_MAP) {

            val viewModel: TripMapViewModel = hiltViewModel()

            val uiState = viewModel.uiState.collectAsState().value

            TripMapScreen(
                uiState = uiState,
                onAction = { action ->
                    when (action) {

                        TripMapAction.EndTrip -> {
                            viewModel.endTrip()
                        }

                        TripMapAction.OpenGoogleMaps -> {
                            viewModel.launchNavigation()
                        }
                    }
                }
            )
        }
    }
}