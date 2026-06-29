package com.example.travelcopilot.domain.navigation

sealed class NavigationEvent {

    data class Started(val waypoint: ResolvedWaypoint) : NavigationEvent()

    object Stopped : NavigationEvent()

    data class Failed(val reason: String) : NavigationEvent()
}