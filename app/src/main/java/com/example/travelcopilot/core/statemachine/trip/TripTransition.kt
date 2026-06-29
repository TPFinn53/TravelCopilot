package com.example.travelcopilot.core.statemachine.trip

import com.example.travelcopilot.domain.state.TripState

object TripTransitions {

    private val allowed = mapOf(
        TripState.Idle to setOf("START"),
        TripState.Starting to setOf("STARTED", "ERROR"),
        TripState.Active to setOf("PAUSE", "STOP", "ERROR"),
        TripState.Pausing to setOf("PAUSED", "ERROR"),
        TripState.Paused to setOf("RESUME", "STOP", "ERROR"),
        TripState.Resuming to setOf("ACTIVE", "ERROR"),
        TripState.Stopping to setOf("COMPLETED", "ERROR"),
        TripState.Completed to emptySet(),
        TripState.Error to setOf("RESET")
    )

    fun validate(state: TripState, event: String) {
        require(allowed[state]?.contains(event) == true) {
            "Invalid transition: $state + $event"
        }
    }
}

