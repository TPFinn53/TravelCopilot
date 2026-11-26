package com.example.travelcopilot.domain.model

data class StopCandidate(

    // Display information
    val name: String,

    // Location
    val latitude: Double,
    val longitude: Double,

    // What kind of stop this is
    val type: StopType,

    // Why it was suggested
    val reason: String,

    // Higher score = better suggestion
    val score: Int,

    // Optional metadata
    val estimatedStopMinutes: Int? = null,
    val notes: String? = null
)
