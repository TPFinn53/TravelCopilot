package com.example.travelcopilot.domain.model

import com.example.travelcopilot.domain.state.TripState

data class Trip(
    val id: Long = 0,
    val name: String,

    // Destination becomes a real object (or nullable waypoint)
    val destination: Waypoint? = null,

    // FULL waypoint system (THIS IS WHAT YOU ARE MISSING)
    val waypoints: List<Waypoint> = emptyList(),

    val state: TripState = TripState.Idle,
    val createdAt: Long,

    val startedAt: Long? = null,
    val completedAt: Long? = null,
    val lastUpdatedAt: Long? = null,
    val endedAt: Long? = null,

    val totalDistanceMeters: Double = 0.0,
    val driveTimeMs: Long = 0,
    val idleTimeMs: Long = 0,

    val currentLat: Double? = null,
    val currentLng: Double? = null,
    val currentLocationName: String? = null
) {
    val isActive: Boolean
        get() = state != TripState.Completed
}
