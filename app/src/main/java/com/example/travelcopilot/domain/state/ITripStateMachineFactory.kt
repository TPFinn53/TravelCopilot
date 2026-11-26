package com.example.travelcopilot.domain.state

import com.example.travelcopilot.core.state.TripStateMachine

interface ITripStateMachineFactory {
    fun create(tripId: Long): TripStateMachine
}