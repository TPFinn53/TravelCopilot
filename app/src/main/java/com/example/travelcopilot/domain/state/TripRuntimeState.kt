package com.example.travelcopilot.domain.state

data class TripRuntimeState(

    val tripId: Long,

    val lifecycle: TripState = TripState.Idle,

    val route: RouteState = RouteState.Empty,

    val ai: AIState = AIState.Idle,

    val lastUpdatedAt: Long = System.currentTimeMillis()
)