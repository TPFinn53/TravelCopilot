package com.example.travelcopilot.domain.route

data class Route(
    val id: String,
    val originName: String? = null,
    val destinationName: String? = null,
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0L
)