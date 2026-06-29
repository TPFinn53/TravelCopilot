package com.example.travelcopilot.viewmodel.map

import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.model.TripWaypoint
import com.google.android.gms.maps.model.LatLng

data class MapUiState(

    /**
     * Active authoritative trip.
     */
    val activeTrip: Trip? = null,

    /**
     * Persisted GPS route points.
     */
    val routePoints: List<LatLng> = emptyList(),

    /**
     * Current live GPS position.
     */
    val currentLocation: LatLng? = null,

    /**
     * Persisted trip waypoints.
     */
    val waypoints: List<TripWaypoint> = emptyList(),

    /**
     * Camera follow behavior.
     */
    val followModeEnabled: Boolean = true,

    /**
     * Replay state.
     */
    val replayModeEnabled: Boolean = false,

    val replayPositionIndex: Int = 0,

    /**
     * Selected map marker / waypoint.
     */
    val selectedWaypointId: Long? = null,

    /**
     * Loading + error state.
     */
    val isLoading: Boolean = false,

    val errorMessage: String? = null,

    /**
     * UX helpers.
     */
    val hasActiveTrip: Boolean = false,

    val hasRoute: Boolean = false,

    val hasWaypoints: Boolean = false
) {
    val durationFormatted: String? = null
    val distanceKm: Double? = null
    val speedKmh: Double? = null
    val isTripActive: Boolean = false
    val routePointCount: Long? = null
    val currentLocationText: String? = null
}