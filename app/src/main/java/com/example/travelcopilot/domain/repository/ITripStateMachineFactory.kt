package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.core.state.TripStateMachine

interface ITripStateMachineFactory {
    fun create(tripId: Long): TripStateMachine
}