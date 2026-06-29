package com.example.travelcopilot.domain.model

data class PlaceCandidate(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val placeId: String?,
    val address: String?,
    val confidence: Float = 1.0f
)