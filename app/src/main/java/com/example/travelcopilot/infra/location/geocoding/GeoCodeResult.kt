package com.example.travelcopilot.infra.location.geocoding

data class GeoCodeResult(
    val latitude: Double,
    val longitude: Double,
    val formattedAddress: String?,
    val placeId: String?
)
