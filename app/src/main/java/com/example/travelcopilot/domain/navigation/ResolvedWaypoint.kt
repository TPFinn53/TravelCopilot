package com.example.travelcopilot.domain.navigation

import com.example.travelcopilot.domain.model.WaypointCategory

data class ResolvedWaypoint(
    val id: Long,
    val tripId: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val category: WaypointCategory,
    val catalogId: Long?,
    val placeId: String?, // placeId is typically the unique identifier (ex. ChIJN1t_tDeuEmsRUsoyG83frY4) assigned to a place by the provider of the place search. In Android apps, it most commonly refers to a Google Places Place ID.
    val source: WaypointResolutionSource
)
enum class WaypointResolutionSource {
    GOOGLE_PLACES,
    GEOCODER,
    INTERNAL_DB,
    COORDINATES,
    FALLBACK_GEOCODE
}