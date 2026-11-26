package com.example.travelcopilot.viewmodel.home

sealed interface HomeEvent {

    // =========================================================
    // Trip lifecycle
    // =========================================================

    data object StartTrip : HomeEvent

    data object PauseTrip : HomeEvent

    data object ResumeTrip : HomeEvent

    data object CompleteTrip : HomeEvent

    // =========================================================
    // Trip creation
    // =========================================================

    data object CreateTrip : HomeEvent

    // =========================================================
    // Waypoints
    // =========================================================

    data object AddWaypoint : HomeEvent

    data class RemoveWaypoint(
        val waypointId: Long
    ) : HomeEvent

    // =========================================================
    // Map
    // =========================================================

    data object ToggleFollowMode : HomeEvent

    data object ShowCurrentLocation : HomeEvent

    // =========================================================
    // Navigation
    // =========================================================

    data object OpenSettings : HomeEvent
}