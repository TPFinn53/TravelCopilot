package com.example.travelcopilot.core.engine.waypoint

import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.navigation.ResolvedWaypoint
import com.example.travelcopilot.domain.navigation.WaypointResolutionSource


class WaypointResolver {

    suspend fun resolve(
        waypoint: Waypoint
    ): ResolvedWaypoint? {

        return ResolvedWaypoint(
            id = waypoint.id,
            tripId = waypoint.tripId,
            name = waypoint.name,
            latitude = waypoint.latitude ?: return null,
            longitude = waypoint.longitude ?: return null,
            category = null,
            catalogId = null,
            placeId = waypoint.placeId,
            source = WaypointResolutionSource.CUSTOM_OVERRIDE
        )
    }
}