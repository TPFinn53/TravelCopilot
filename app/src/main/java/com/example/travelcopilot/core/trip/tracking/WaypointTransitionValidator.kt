package com.example.travelcopilot.core.trip.tracking

import com.example.travelcopilot.domain.model.WaypointStatus

object WaypointTransitionValidator {

    fun canTransition(
        from: WaypointStatus,
        to: WaypointStatus
    ): Boolean {

        return when (from) {

            WaypointStatus.PENDING ->
                to == WaypointStatus.ARRIVED || to == WaypointStatus.SKIPPED

            WaypointStatus.ARRIVED ->
                to == WaypointStatus.LEFT

            WaypointStatus.LEFT ->
                false

            WaypointStatus.SKIPPED ->
                false
        }
    }
}