package com.example.travelcopilot.ui.screens.main

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.travelcopilot.infra.copilot.CopilotService
import com.example.travelcopilot.ui.components.AppPermissionGate
import com.example.travelcopilot.ui.components.VoicePulseOverlay
import com.example.travelcopilot.ui.navigation.NavigationGraph
import com.example.travelcopilot.viewmodel.main.MainViewModel

@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val voiceState by viewModel.voiceState.collectAsState()
    val amplitude by viewModel.amplitude.collectAsState()
    val serviceStarted = remember { mutableStateOf(false) }

    AppPermissionGate {
        // Start the background service
        LaunchedEffect(Unit) {
            if (!serviceStarted.value) {
                val intent = Intent(context, CopilotService::class.java).apply {
                    action = CopilotService.ACTION_START
                }
                ContextCompat.startForegroundService(context, intent)
                serviceStarted.value = true
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            // Polarsteps-style Map and Timeline Navigation
            NavigationGraph()

            // Dynamic Voice Pulse
            VoicePulseOverlay(
                state = voiceState,
                amplitude = amplitude
            )
        }
    }
}
