package com.example.travelcopilot.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.travelcopilot.viewmodel.settings.SettingsUiState
import com.example.travelcopilot.viewmodel.settings.SettingsEvent

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // =====================================================
        // STORAGE SECTION (NAVIGATION ONLY)
        // =====================================================

        Text(
            text = "Storage",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Manage backups, exports, and storage location",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                onEvent(SettingsEvent.OpenStorageSettings)
            }
        ) {
            Text("Open Storage Settings")
        }

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(24.dp))

        // =====================================================
        // APP SETTINGS SECTION
        // =====================================================

        Text(
            text = "App Preferences",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Dark Mode
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Dark Mode")

            Switch(
                checked = uiState.darkModeEnabled,
                onCheckedChange = {
                    onEvent(SettingsEvent.SetDarkMode(it))
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Speech
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Speech")

            Switch(
                checked = uiState.speechEnabled,
                onCheckedChange = {
                    onEvent(SettingsEvent.SetSpeechEnabled(it))
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Continuous Listening
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Continuous Listening")

            Switch(
                checked = uiState.continuousListeningEnabled,
                onCheckedChange = {
                    onEvent(SettingsEvent.SetContinuousListeningEnabled(it))
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Background Tracking
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Background Tracking")

            Switch(
                checked = uiState.backgroundTrackingEnabled,
                onCheckedChange = {
                    onEvent(SettingsEvent.SetBackgroundTrackingEnabled(it))
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Metric Units
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Metric Units")

            Switch(
                checked = uiState.metricUnitsEnabled,
                onCheckedChange = {
                    onEvent(SettingsEvent.SetMetricUnitsEnabled(it))
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // AI Daily Summaries
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Daily AI Summaries")

            Switch(
                checked = uiState.aiDailySummariesEnabled,
                onCheckedChange = {
                    onEvent(SettingsEvent.SetAiDailySummariesEnabled(it))
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Voice
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Voice Assistant")

            Switch(
                checked = uiState.voiceEnabled,
                onCheckedChange = {
                    onEvent(SettingsEvent.SetVoiceEnabled(it))
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // GPS Interval (simple display placeholder)
        Text(
            text = "GPS Interval: ${uiState.gpsPollingIntervalSeconds}s",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Message (optional feedback)
        uiState.message?.let { msg ->
            Text(
                text = msg,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}