package com.example.travelcopilot.domain.model

data class TripLocation(
    val id: Long = 0,
    val tripId: Long,
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val speedMps: Float,
    val bearing: Float,
    val altitudeMeters: Double?,
    val timestamp: Long
)