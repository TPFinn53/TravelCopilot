package com.example.travelcopilot.ui.screens.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.travelcopilot.ui.navigation.Routes
import com.example.travelcopilot.viewmodel.home.HomeViewModel
import com.example.travelcopilot.viewmodel.home.HomeNavigation

@Composable
fun HomeRoute(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // ---------------------------------------------------------
    // Navigation side effects (SAFE COLLECTION)
    // ---------------------------------------------------------
    LaunchedEffect(viewModel) {

        viewModel.navigation.collect { navigation ->

            when (navigation) {

                HomeNavigation.OpenMapScreen ->
                    navController.navigate(Routes.MAP)

                HomeNavigation.OpenStorageScreen ->
                    navController.navigate(Routes.STORAGE)

                HomeNavigation.OpenChatScreen ->
                    navController.navigate(Routes.CHAT)

                is HomeNavigation.OpenTripScreen ->
                    navController.navigate(
                        Routes.tripDetail(navigation.tripId)
                    )
            }
        }
    }

    // ---------------------------------------------------------
    // UI
    // ---------------------------------------------------------
    HomeScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent
    )
}