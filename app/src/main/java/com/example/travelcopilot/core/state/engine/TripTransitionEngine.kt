package com.example.travelcopilot.core.state.engine

import com.example.travelcopilot.core.state.TripTransitionRules
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.state.TripState
import javax.inject.Inject

class TripTransitionEngine @Inject constructor(
    private val repository: ITripRepository
) {

    fun tryTransition(
        current: TripState,
        event: TripEventType
    ): TransitionResult {

        return TripTransitionRules.evaluate(
            current = current,
            event = event
        )
    }
}