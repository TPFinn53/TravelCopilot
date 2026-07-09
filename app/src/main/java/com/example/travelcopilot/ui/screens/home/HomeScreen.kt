package com.example.travelcopilot.ui.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
        // STATUS
        // =========================================================

        Text(
            text = uiState.statusText,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = when {
                uiState.isTracking -> "Tracking Active"
                uiState.isPaused -> "Paused"
                uiState.isVoiceActive -> "Voice Active"
                else -> "Idle"
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // =========================================================
        // ACTIONS
        // =========================================================

        PrimaryButton(
            text = "Start Trip"
        ) {
            onEvent(HomeEvent.StartTrip)
        }

        PrimaryButton(
            text = "Pause Trip"
        ) {
            onEvent(HomeEvent.PauseTrip)
        }

        PrimaryButton(
            text = "Resume Trip"
        ) {
            onEvent(HomeEvent.ResumeTrip)
        }

        PrimaryButton(
            text = "Complete Trip"
        ) {
            onEvent(HomeEvent.CompleteTrip)
        }

        Spacer(modifier = Modifier.height(16.dp))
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