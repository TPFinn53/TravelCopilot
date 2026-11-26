package com.example.travelcopilot.core.context

data class ContextSnapshot(
    val trip: TripContext?,
    val location: LocationContext,
    val time: TimeContext,
    val memory: MemoryContext,
    val signals: SignalContext
)