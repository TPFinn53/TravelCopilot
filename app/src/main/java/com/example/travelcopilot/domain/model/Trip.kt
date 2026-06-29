package com.example.travelcopilot.domain.model

import com.example.travelcopilot.domain.state.TripState

data class Trip(
    val id: Long = 0,
    val name: String,
    val destinationName: String? = null,
    val destinationLatitude: Double? = null,
    val destinationLongitude: Double? = null,
    val state: TripState = TripState.Idle,
    val createdAt: Long,
    val startedAt: Long? = null,
    val completedAt: Long? = null,
    val lastUpdatedAt: Long? = null,
    val endedAt: Long? = null,
    val totalDistanceMeters: Double = 0.0,
    val driveTimeMs: Long = 0,
    val idleTimeMs: Long = 0
) {

    val isActive: Boolean
        get() = state != TripState.Completed
}