package com.example.travelcopilot.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.travelcopilot.ui.navigation.NavigationAction
import com.example.travelcopilot.viewmodel.home.HomeEvent
import com.example.travelcopilot.viewmodel.home.HomeUiState

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onEvent: (HomeEvent) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // =========================================================
        // STATUS HEADER
        // =========================================================

        Text(
            text = uiState.statusText,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = when {
                uiState.isTracking -> "Tracking Active"
                uiState.isPaused -> "Paused"
                uiState.isVoiceActive -> "Voice Active"
                else -> "Idle"
            }
        )

        Spacer(Modifier.height(24.dp))

        // =========================================================
        // TRIP ACTIONS
        // =========================================================

        PrimaryButton(
            text = "Pause Trip",
            onClick = {
                // placeholder: will later become domain event
            }
        )

        PrimaryButton(
            text = "Resume Trip",
            onClick = {
                // placeholder
            }
        )

        PrimaryButton(
            text = "Complete Trip",
            onClick = {
                // placeholder
            }
        )

        Spacer(Modifier.height(16.dp))
    }
}
/**
 * Stateless reusable button
 */
@Composable
private fun PrimaryButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(text)
    }
}

