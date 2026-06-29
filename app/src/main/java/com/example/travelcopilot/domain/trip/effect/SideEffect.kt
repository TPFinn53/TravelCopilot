package com.example.travelcopilot.domain.trip.effect

import com.example.travelcopilot.domain.state.TripRuntimeState

sealed class SideEffect {

    data class RequestAI(
        val tripId: Long,
        val prompt: String
    ) : SideEffect()

    data class PersistState(
        val state: TripRuntimeState
    ) : SideEffect()

    data class RecalculateRoute(
        val tripId: Long
    ) : SideEffect()

    data class StartNavigation(
        val routeId: String
    ) : SideEffect()

    data class EmitAnalytics(
        val event: String,
        val data: Map<String, Any>
    ) : SideEffect()
}