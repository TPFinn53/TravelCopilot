package com.example.travelcopilot.domain.ai

import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.event.TripEventType

sealed class AiNavigationSuggestion {

    data class SuggestStop(
        val type: TripEvent.StopSuggestion,
        val name: String,
        val lat: Double,
        val lng: Double,
        val reason: String
    ) : AiNavigationSuggestion()

    data class SuggestReroute(
        val reason: String,
        val confidence: Float
    ) : AiNavigationSuggestion()

    data class FatigueWarning(
        val severity: Severity,
        val reason: String
    ) : AiNavigationSuggestion()

    data class InsertWaypoint(
        val name: String,
        val lat: Double,
        val lng: Double,
        val category: String
    ) : AiNavigationSuggestion()

    enum class Severity {
        LOW, MEDIUM, HIGH
    }
}