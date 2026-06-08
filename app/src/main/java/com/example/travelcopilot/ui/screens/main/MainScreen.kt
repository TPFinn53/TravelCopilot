package com.example.travelcopilot.ui.screens.main

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.travelcopilot.infra.copilot.CopilotService
import com.example.travelcopilot.ui.components.MicrophonePermissionGate
import com.example.travelcopilot.ui.navigation.NavigationGraph
import com.example.travelcopilot.viewmodel.main.MainViewModel

@Composable
fun MainScreen(
    mainViewModel: MainViewModel = hiltViewModel()
) {

    val context = LocalContext.current

    val serviceStarted = remember { mutableStateOf(false) }

    MicrophonePermissionGate {

        // ------------------------------------------------------------
        // Start background service ONCE
        // ------------------------------------------------------------
        LaunchedEffect(Unit) {
            if (!serviceStarted.value) {

                val intent = Intent(
                    context,
                    CopilotService::class.java
                ).apply {
                    action = CopilotService.ACTION_START
                }

                context.startService(intent)

                serviceStarted.value = true
            }
        }

        // ------------------------------------------------------------
        // App navigation root
        // ------------------------------------------------------------
        NavigationGraph()
    }
}