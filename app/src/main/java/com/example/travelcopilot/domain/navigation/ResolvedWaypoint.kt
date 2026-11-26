package com.example.travelcopilot.domain.navigation

import com.example.travelcopilot.domain.model.WaypointCategory

data class ResolvedWaypoint(

    val id: Long,

    val tripId: Long,

    val name: String,

    val latitude: Double,

    val longitude: Double,

    val category: WaypointCategory? = null,

    val catalogId: Long? = null,

    val placeId: String? = null,

    val source: WaypointResolutionSource
)