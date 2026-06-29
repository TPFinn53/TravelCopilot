package com.example.travelcopilot.core.event

import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.state.TripRuntimeState

interface IEventDispatcher {

    suspend fun dispatch(
        event: TripEvent,
        currentState: TripRuntimeState
    ): TripRuntimeState
}