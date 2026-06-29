package com.example.travelcopilot.domain.model

import com.example.travelcopilot.domain.state.TripState

/**
 * ============================================================
 * SNAPSHOT
 * ============================================================
 */

data class TripSnapshot(
    val id: Long = 0,
    val tripId: Long,
    val state: TripState,
    val latitude: Double,
    val longitude: Double,
    val totalDistanceMeters: Double,
    val timestamp: Long
)