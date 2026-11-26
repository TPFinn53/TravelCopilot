package com.example.travelcopilot.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.travelcopilot.viewmodel.map.WorldMapViewModel
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@OptIn(MapsComposeExperimentalApi::class)
@Composable
fun WorldMapScreen(
    onBack: () -> Unit,
    onTripClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WorldMapViewModel
) {
    Log.i("FINN", "rendering world map screen")
    val uiState by viewModel.uiState.collectAsState()

    // 🌍 To show the 3D Globe properly, we start at a very low zoom level.
    // Zoom levels below 2.0 (e.g., 1.0) provide the best "planet in space" view.
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.Builder()
            .target(LatLng(0.0, 0.0))
            .zoom(1.0f) // 🚀 Zoom 1.0 for a truly global view
            .tilt(0f)
            .build()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = MapUiSettings(
                zoomControlsEnabled = true,
                zoomGesturesEnabled = true,
                scrollGesturesEnabled = true,
                rotationGesturesEnabled = true,
                compassEnabled = true,
                myLocationButtonEnabled = false,
                tiltGesturesEnabled = true 
            ),
            properties = MapProperties(
                // 🛰️ Use Satellite for the "Space" look
                mapType = if (uiState.isSatelliteMode) MapType.SATELLITE else MapType.NORMAL,
                // 🚀 Allow zooming out as much as the SDK permits to ensure the globe is visible
                minZoomPreference = 1f, 
                isBuildingEnabled = true,
                isMyLocationEnabled = false,
                mapStyleOptions = null 
            )
        ) {
            // 🌍 Enable 3D Globe view. 
            // The 3D Globe activates at low zoom levels when mapType is Satellite/Hybrid.
            MapEffect(uiState.isSatelliteMode) { map ->
                runCatching {
                    Log.i("FINN", "Enabling Globe Mode")
                    val setGlobeEnabledMethod = map::class.java.getMethod("setGlobeEnabled", Boolean::class.javaPrimitiveType)
                    setGlobeEnabledMethod.invoke(map, true) 
                }.onFailure {
                    Log.e("FINN", "Failed to enable Globe mode", it)
                }
            }

            uiState.paths.forEach { tripData ->
                if (tripData.path.isNotEmpty()) {
                    Polyline(
                        points = tripData.path,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                        width = 12f,
                        geodesic = true,
                        clickable = true,
                        onClick = { onTripClick(tripData.tripId) }
                    )

                    Marker(
                        state = rememberMarkerState(position = tripData.path.first()),
                        title = tripData.tripName,
                        onClick = {
                            onTripClick(tripData.tripId)
                            true
                        }
                    )
                }
            }
        }

        // Floating immersive controls
        Row(
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingActionButton(
                onClick = onBack,
                containerColor = Color.Black.copy(alpha = 0.6f),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            FloatingActionButton(
                onClick = { viewModel.toggleMapType() },
                containerColor = Color.Black.copy(alpha = 0.6f),
                contentColor = if (uiState.isSatelliteMode) MaterialTheme.colorScheme.primary else Color.White,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Public, contentDescription = "Toggle Perspective")
            }
        }
    }
}
