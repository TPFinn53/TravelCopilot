package com.example.travelcopilot.domain.reducer

import com.example.travelcopilot.domain.state.TripRuntimeState
import com.example.travelcopilot.domain.trip.effect.SideEffect

data class ReductionResult(
    val state: TripRuntimeState,
    val effects: List<SideEffect> = emptyList()
)