package com.example.travelcopilot.ui.screens.map

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.travelcopilot.viewmodel.map.MapUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onBack: () -> Unit,
    uiState: MapUiState = MapUiState() // optional until wired to VM
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Map") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            // ------------------------------------------------------------
            // MAP AREA (placeholder for Google Maps / Mapbox)
            // ------------------------------------------------------------
            MapContainer(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                uiState = uiState
            )

            // ------------------------------------------------------------
            // BOTTOM TRIP STATUS PANEL
            // ------------------------------------------------------------
            TripStatusPanel(uiState = uiState)
        }
    }
}
@Composable
fun MapContainer(
    modifier: Modifier = Modifier,
    uiState: MapUiState
) {
    Card(modifier = modifier.padding(8.dp)) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Text(
                text = "Map View",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Current Location:",
                style = MaterialTheme.typography.bodySmall
            )

            uiState.currentLocationText?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Route Points: ${uiState.routePointCount}",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "⚠️ Replace this with Google Maps Compose / Mapbox render",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
@Composable
fun TripStatusPanel(uiState: MapUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Text(
                text = if (uiState.isTripActive) "Trip Active" else "No Active Trip",
                style = MaterialTheme.typography.titleMedium
            )

            if (uiState.isTripActive) {
                Text("Speed: ${uiState.speedKmh} km/h")
                Text("Distance: ${uiState.distanceKm} km")
                Text("Duration: ${uiState.durationFormatted}")
            } else {
                Text(
                    text = "Start a trip from Home to begin tracking.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}