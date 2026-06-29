package com.example.travelcopilot.ui.screens.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import com.example.travelcopilot.viewmodel.home.HomeViewModel
import com.example.travelcopilot.viewmodel.home.HomeNavigation

@Composable
fun HomeRoute(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigation handling (ONLY HERE)
    LaunchedEffect(Unit) {
        viewModel.navigation.collect { nav ->

            when (nav) {
                HomeNavigation.OpenMapScreen ->
                    navController.navigate("map")

                HomeNavigation.OpenStorageScreen ->
                    navController.navigate("storage")

                HomeNavigation.OpenChatScreen ->
                    navController.navigate("chat")

                is HomeNavigation.OpenTripScreen ->
                    navController.navigate("trip/${nav.tripId}")
            }
        }
    }

    HomeScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent
    )
}