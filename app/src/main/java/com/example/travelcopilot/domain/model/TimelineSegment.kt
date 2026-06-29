package com.example.travelcopilot.domain.model

data class TimelineSegment(
    val startTime: Long,
    val endTime: Long,
    val distanceMeters: Double,
    val averageSpeedMps: Double,
    val points: List<TripLocation>
)