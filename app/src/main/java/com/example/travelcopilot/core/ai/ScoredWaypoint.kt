package com.example.travelcopilot.core.ai

import com.example.travelcopilot.domain.model.CatalogWaypoint

data class ScoredWaypoint(
    val waypoint: CatalogWaypoint,
    val score: Double,
    val reason: String
)