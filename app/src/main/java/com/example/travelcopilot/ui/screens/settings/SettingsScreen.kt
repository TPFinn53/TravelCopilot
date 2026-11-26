package com.example.travelcopilot.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.travelcopilot.viewmodel.settings.SettingsUiState
import com.example.travelcopilot.viewmodel.settings.SettingsEvent
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {

        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // =====================================================
        // STORAGE SECTION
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
        // LOCATION & GPS SETTINGS
        // =====================================================

        Text(
            text = "Location & GPS",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Background Tracking Switch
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

        Spacer(modifier = Modifier.height(16.dp))

        // GPS Polling Interval
        Text(
            text = "GPS Polling Interval: ${uiState.gpsPollingIntervalSeconds}s",
            style = MaterialTheme.typography.bodyMedium
        )
        Slider(
            value = uiState.gpsPollingIntervalSeconds.toFloat(),
            onValueChange = { onEvent(SettingsEvent.SetGpsPollingInterval(it.roundToInt())) },
            valueRange = 1f..60f,
            steps = 59
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Min Update Distance
        Text(
            text = "Minimum Update Distance: ${uiState.minUpdateDistanceMeters}m",
            style = MaterialTheme.typography.bodyMedium
        )
        Slider(
            value = uiState.minUpdateDistanceMeters,
            onValueChange = { onEvent(SettingsEvent.SetMinUpdateDistance(it)) },
            valueRange = 0f..100f,
            steps = 20
        )

        Spacer(modifier = Modifier.height(24.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(24.dp))

        // =====================================================
        // APP PREFERENCES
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

        Spacer(modifier = Modifier.height(24.dp))

        // Message (optional feedback)
        uiState.message?.let { msg ->
            Text(
                text = msg,
                color = MaterialTheme.colorScheme.primary
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}
