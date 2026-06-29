package com.example.travelcopilot.domain.navigation

import com.example.travelcopilot.domain.model.WaypointCategory

data class CatalogWaypoint(
    val id: Long,                  // Room primary key
    val placeId: String?,          // Google Places ID (optional)
    val name: String,
    val lat: Double,
    val lng: Double,
    val category: WaypointCategory
)
