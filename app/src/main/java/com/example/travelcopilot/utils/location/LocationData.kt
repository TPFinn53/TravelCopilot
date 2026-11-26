package com.example.travelcopilot.utils.location

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val speed: Float,

    val placeName: String?,
    val city: String?,
    val regionState: String?,
    val fullAddress: String? = null
)