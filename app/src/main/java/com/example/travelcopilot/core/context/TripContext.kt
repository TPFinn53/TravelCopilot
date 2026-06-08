package com.example.travelcopilot.core.context

import com.example.travelcopilot.domain.state.TripState

data class TripContext(
    val tripId: Long,
    val tripName: String,
    val tripState: TripState?
)