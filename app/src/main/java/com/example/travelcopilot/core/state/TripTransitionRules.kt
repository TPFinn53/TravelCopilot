package com.example.travelcopilot.core.state

import com.example.travelcopilot.core.state.engine.TransitionResult
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.domain.state.TripState

object TripTransitionRules {

    private val transitions: Map<TripState, Map<TripEventType, TripState>> = mapOf(

        TripState.Idle to mapOf(
            TripEventType.TRIP_STARTED to TripState.Starting
        ),

        TripState.Starting to mapOf(
            TripEventType.DRIVING_DETECTED to TripState.Active,
            TripEventType.ERROR to TripState.Error
        ),

        TripState.Active to mapOf(
            TripEventType.IDLE_DETECTED to TripState.Pausing,
            TripEventType.TRIP_STOPPED to TripState.Stopping,
            TripEventType.ERROR to TripState.Error
        ),

        TripState.Pausing to mapOf(
            TripEventType.PARKED_DETECTED to TripState.Paused,
            TripEventType.ERROR to TripState.Error
        ),

        TripState.Paused to mapOf(
            TripEventType.TRIP_STARTED to TripState.Resuming,
            TripEventType.TRIP_STOPPED to TripState.Stopping,
            TripEventType.ERROR to TripState.Error
        ),

        TripState.Resuming to mapOf(
            TripEventType.DRIVING_DETECTED to TripState.Active,
            TripEventType.ERROR to TripState.Error
        ),

        TripState.Stopping to mapOf(
            TripEventType.TRIP_COMPLETED to TripState.Completed,
            TripEventType.ERROR to TripState.Error
        ),

        TripState.Completed to mapOf(
            TripEventType.TRIP_STARTED to TripState.Idle // optional "restart trip"
        ),

        TripState.Error to mapOf(
            TripEventType.TRIP_STARTED to TripState.Idle
        )
    )

    fun evaluate(
        current: TripState,
        event: TripEventType
    ): TransitionResult {

        val next = transitions[current]?.get(event)

        return if (next != null) {
            TransitionResult.Success(next)
        } else {
            TransitionResult.Rejected(
                reason = "Invalid transition: $current + $event"
            )
        }
    }
}