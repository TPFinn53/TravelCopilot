package com.example.travelcopilot.core.trip.tracking

import com.example.travelcopilot.domain.model.Waypoint

sealed class WaypointEvent {

    data class Arrived(
        val waypoint: Waypoint
    ) : WaypointEvent()

    data class Left(
        val waypoint: Waypoint
    ) : WaypointEvent()

    data class Skipped(
        val waypoint: Waypoint
    ) : WaypointEvent()
}