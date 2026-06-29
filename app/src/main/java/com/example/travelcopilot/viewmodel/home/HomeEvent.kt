package com.example.travelcopilot.viewmodel.home

sealed class HomeEvent {
    data class CreateTrip(val name: String, val destination: String) : HomeEvent()
    data class StartTrip(val tripId: Long) : HomeEvent()
    data class PauseTrip(val tripId: Long) : HomeEvent()
    data class ResumeTrip(val tripId: Long) : HomeEvent()
    data class CompleteTrip(val tripId: Long) : HomeEvent()

    // Map
    data class ToggleFollowMode(val enabled: Boolean) : HomeEvent()

    // Waypoints
    data class AddWaypoint(
        val tripId: Long,
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val orderIndex: Int,
        val category: String?,
        val notes: String?
    ) : HomeEvent()

    data class RemoveWaypoint(val waypointId: Long) : HomeEvent()
}