package com.example.travelcopilot.core.trip.pipeline

data class NavigationIntentState(

    val isNavigating: Boolean = false,

    // true when approaching a turn / exit / ramp
    val inManeuverWindow: Boolean = false,

    // prevents repeated recalculation of same correction
    val lastReplanReason: String? = null,

    val lastManeuverTime: Long = 0L
)