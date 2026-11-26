package com.example.travelcopilot.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.travelcopilot.ui.navigation.TripMapAction
import com.example.travelcopilot.viewmodel.map.TripMapUiState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.*

@Composable
fun TripMapScreen(
    uiState: TripMapUiState,
    modifier: Modifier = Modifier,
    onAction: (TripMapAction) -> Unit
) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(0.0, 0.0), 2f)
    }

    Log.i("TripFlow", "checking logger")
    // Handle initial centering if provided via navigation arguments
    LaunchedEffect(uiState.initialCenter) {
        uiState.initialCenter?.let { center ->
            cameraPositionState.position = CameraPosition.fromLatLngZoom(center, 15f)
        }
    }

    // Existing logic to fit the trip path if it exists
    LaunchedEffect(uiState.path) {
        if (uiState.path.isNotEmpty()) {
            Log.i("TripFlow", "UI | Screen: Received reactive path update with ${uiState.path.size} points. Re-drawing polyline.")
            val boundsBuilder = LatLngBounds.builder()
            uiState.path.forEach { boundsBuilder.include(it) }
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 150),
                1000
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(
                zoomControlsEnabled = true,
                zoomGesturesEnabled = true,
                myLocationButtonEnabled = true
            ),
            properties = MapProperties(
                isMyLocationEnabled = true, // 🚀 Always enable for map view
                mapStyleOptions = null
            )
        ) {
            if (uiState.path.size >= 2) {
                Polyline(
                    points = uiState.path,
                    color = MaterialTheme.colorScheme.primary,
                    width = 12f,
                    geodesic = true,
                    jointType = com.google.android.gms.maps.model.JointType.ROUND
                )
            }

            uiState.waypoints.forEach { waypoint ->
                if (waypoint.latitude != null && waypoint.longitude != null) {
                    Marker(
                        state = MarkerState(position = LatLng(waypoint.latitude, waypoint.longitude)),
                        title = waypoint.name
                    )
                }
            }
        }

        if (uiState.hasActiveTrip) {
            TripSummaryOverlay(
                uiState = uiState,
                onAction = onAction,
                modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp)
            )
        }
    }
}

@Composable
private fun TripSummaryOverlay(
    uiState: TripMapUiState,
    onAction: (TripMapAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth().heightIn(min = 120.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = uiState.tripName, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = uiState.destinationName ?: "Exploring...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = { onAction(TripMapAction.OpenGoogleMaps) }) {
                    Text("Navigate")
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                StatItem(label = "Steps", value = uiState.waypoints.size.toString())
                StatItem(label = "Status", value = uiState.tripState::class.simpleName ?: "Active")
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column {
        Text(text = label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}
