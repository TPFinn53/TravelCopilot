package com.example.travelcopilot.ui.screens.home

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.travelcopilot.core.voice.VoiceState
import com.example.travelcopilot.viewmodel.home.HomeEvent
import com.example.travelcopilot.viewmodel.home.HomeUiState

@Composable
fun HomeScreen(uiState: HomeUiState, onEvent: (HomeEvent) -> Unit) {
    LaunchedEffect(uiState.voiceState) {
        Log.i("TravelCopilotVoice", "HomeScreen: Voice State = ${uiState.voiceState}")
    }
    LaunchedEffect(uiState.isVoiceActive) {
        Log.i("TravelCopilotVoice", "HomeScreen: Voice Activity Status = ${uiState.isVoiceActive}")
    }
    val voiceLabel = when (uiState.voiceState) {
        VoiceState.IDLE -> "Ready — Say Hey Scout"
        VoiceState.LISTENING -> "Listening..."
        VoiceState.PROCESSING -> "Processing..."
        VoiceState.SPEAKING -> "Speaking..."
    }
    val voiceColor = when (uiState.voiceState) {
        VoiceState.IDLE -> Color(0xFF16803C)
        VoiceState.LISTENING -> MaterialTheme.colorScheme.primary
        VoiceState.PROCESSING -> MaterialTheme.colorScheme.tertiary
        VoiceState.SPEAKING -> MaterialTheme.colorScheme.secondary
    }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = voiceLabel,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = MaterialTheme.typography.headlineMedium.fontSize * 0.5625f,
                lineHeight = MaterialTheme.typography.headlineMedium.lineHeight * 0.75f
            ),
            color = voiceColor
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = uiState.statusText, style = MaterialTheme.typography.bodyLarge,
            color = if (uiState.isTracking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(32.dp))
        PrimaryButton(text = "Start Quick Trip") { onEvent(HomeEvent.StartTrip) }
        SecondaryButton(text = "My Trips & Planning") { onEvent(HomeEvent.CreateTrip) }
        SecondaryButton(text = "Settings") { onEvent(HomeEvent.OpenSettings) }
        Spacer(modifier = Modifier.height(24.dp))
        if (uiState.isTracking || uiState.isPaused) {
            PrimaryButton(text = if (uiState.isPaused) "Resume Trip" else "Pause Trip") {
                if (uiState.isPaused) onEvent(HomeEvent.ResumeTrip) else onEvent(HomeEvent.PauseTrip)
            }
            SecondaryButton(text = "Complete Trip") { onEvent(HomeEvent.CompleteTrip) }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = MaterialTheme.shapes.medium) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun SecondaryButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, colors = ButtonDefaults.filledTonalButtonColors(),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = MaterialTheme.shapes.medium) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}
