package com.example.travelcopilot.domain.navigation

data class Waypoint(

    val id: Long,
    val tripId: Long,

    // 👇 THIS is what resolver needs
    val query: String,

    // Optional display override
    val name: String = "",

    // Optional hint (GPS pin / saved point)
    val latitude: Double? = null,
    val longitude: Double? = null
)
