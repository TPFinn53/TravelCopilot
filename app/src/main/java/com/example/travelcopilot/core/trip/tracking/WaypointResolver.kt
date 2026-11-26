package com.example.travelcopilot.core.trip.tracking

import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.navigation.ResolvedWaypoint
import com.example.travelcopilot.domain.navigation.WaypointResolutionSource
import com.example.travelcopilot.domain.waypoints.IWaypointRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaypointResolver @Inject constructor(
    private val waypointRepository: IWaypointRepository
) {


    suspend fun resolve(
        waypoint: Waypoint
    ): ResolvedWaypoint? {


        // ---------------------------------------------------------
        // 1. CUSTOM WAYPOINT WITH COORDINATES
        // ---------------------------------------------------------

        if (
            waypoint.latitude != null &&
            waypoint.longitude != null
        ) {

            return ResolvedWaypoint(

                id = waypoint.id,

                tripId = waypoint.tripId,

                name =
                    waypoint.name
                        .ifBlank {
                            waypoint.query
                        },

                latitude = waypoint.latitude,

                longitude = waypoint.longitude,

                category = waypoint.category,

                catalogId = null,

                placeId = waypoint.placeId,

                source =
                    WaypointResolutionSource.CUSTOM_OVERRIDE
            )
        }



        // ---------------------------------------------------------
        // 2. LOOKUP STORED WAYPOINT
        // ---------------------------------------------------------

        val stored =
            waypointRepository
                .getByQuery(
                    waypoint.query
                )
                ?: return null



        val latitude =
            stored.latitude
                ?: return null


        val longitude =
            stored.longitude
                ?: return null



        return ResolvedWaypoint(

            id = waypoint.id,

            tripId = waypoint.tripId,

            name =
                stored.name
                    .ifBlank {
                        waypoint.query
                    },

            latitude = latitude,

            longitude = longitude,

            category = stored.category,

            catalogId = stored.id,

            placeId = stored.placeId,

            source =
                WaypointResolutionSource.CATALOG
        )
    }
}