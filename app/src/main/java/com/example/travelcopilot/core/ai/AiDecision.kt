package com.example.travelcopilot.core.ai

import com.example.travelcopilot.domain.model.CatalogWaypoint

sealed class AiDecision {

    data object None : AiDecision()

    data class SuggestStop(
        val waypoint: CatalogWaypoint,
        val reason: String
    ) : AiDecision()
}