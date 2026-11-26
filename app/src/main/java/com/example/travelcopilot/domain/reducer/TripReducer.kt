package com.example.travelcopilot.domain.reducer

import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.state.AIState
import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.domain.state.TripRuntimeState
import com.example.travelcopilot.domain.trip.effect.SideEffect
import com.example.travelcopilot.domain.trip.effect.SideEffect.*

object TripReducer {

    fun reduce(
        state: TripRuntimeState,
        event: TripEvent
    ): ReductionResult {

        var newState = state

        val effects =
            mutableListOf<SideEffect>()

        when (event) {

            is TripEvent.TripCreated -> {
                newState =
                    newState.copy(
                        lifecycle = TripState.Idle,
                        lastUpdatedAt = event.timestamp
                    )
            }

            is TripEvent.TripStarted -> {
                newState =
                    newState.copy(
                        lifecycle = TripState.Active,
                        lastUpdatedAt = event.timestamp
                    )
            }

            is TripEvent.TripStopped -> {
                newState =
                    newState.copy(
                        lifecycle = TripState.Stopping,
                        lastUpdatedAt = event.timestamp
                    )
            }

            is TripEvent.TripCompleted -> {
                newState =
                    newState.copy(
                        lifecycle = TripState.Completed,
                        ai = AIState.Idle,
                        lastUpdatedAt = event.timestamp
                    )
            }

            is TripEvent.DrivingDetected -> {
                newState =
                    newState.copy(
                        lifecycle = TripState.Active,
                        lastUpdatedAt = event.timestamp
                    )
            }

            is TripEvent.IdleDetected -> {
                newState =
                    newState.copy(
                        lifecycle = TripState.Paused,
                        lastUpdatedAt = event.timestamp
                    )
            }

            is TripEvent.ParkedDetected -> {
                newState =
                    newState.copy(
                        lifecycle = TripState.Paused,
                        lastUpdatedAt = event.timestamp
                    )
            }

            is TripEvent.UserMessage -> {

                newState =
                    newState.copy(
                        ai = AIState.Thinking,
                        lastUpdatedAt = event.timestamp
                    )

                // Build AI context later in executor
                // effects += RequestAI(...)
            }

            is TripEvent.AiMessage -> {
                newState =
                    newState.copy(
                        ai = AIState.Idle,
                        lastUpdatedAt = event.timestamp
                    )
            }

            is TripEvent.NavigationStarted -> {
                effects += EmitAnalytics(
                    event = "navigation_started",
                    data = mapOf(
                        "tripId" to event.tripId
                    )
                )
            }
            is TripEvent.StateTransitionAccepted,
            is TripEvent.StateTransitionRejected,
            is TripEvent.Warning,
            is TripEvent.Error,
            is TripEvent.FuelStop,
            is TripEvent.RestStop,
            is TripEvent.ScenicStop,
            is TripEvent.FoodStop,
            is TripEvent.UserNote,
            is TripEvent.VoiceNote,
            is TripEvent.NavigationFailed,
            is TripEvent.NavigationRequested,
            is TripEvent.StopSuggestion,
            is TripEvent.TripPaused,
            is TripEvent.TripResumed,
            is TripEvent.DestinationArrived,
            is TripEvent.WaypointArrived,
            is TripEvent.WaypointLeft,
            is TripEvent.WaypointSkipped,
            is TripEvent.NavigationReplaned -> {
                // no state mutation yet
            }
        }

        effects += SideEffect.PersistState(
            state = newState
        )

        return ReductionResult(
            state = newState,
            effects = effects
        )
    }
}
