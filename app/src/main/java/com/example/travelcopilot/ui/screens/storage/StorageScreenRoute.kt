package com.example.travelcopilot.ui.screens.storage

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.travelcopilot.viewmodel.storage.StorageViewModel
import com.example.travelcopilot.ui.screens.storage.StorageScreen
import com.example.travelcopilot.viewmodel.storage.StorageEvent

@Composable
fun StorageScreenRoute(
    navController: NavController,
    viewModel: StorageViewModel = hiltViewModel()
) {

    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    StorageScreen(
        uiState = uiState,
        onClearCache = { viewModel.onEvent(StorageEvent.ClearCache)},
        onClearRoutes = { viewModel.onEvent(StorageEvent.ClearRoutes)},
        onClearAllTrips = { viewModel.onEvent(StorageEvent.ClearAllTrips)}
    )
}