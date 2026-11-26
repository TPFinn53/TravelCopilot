package com.example.travelcopilot.core.trip.tracking

import android.location.Location
import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.navigation.ResolvedWaypoint
import com.example.travelcopilot.domain.navigation.WaypointResolutionSource
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class WaypointSliceBuilder @Inject constructor(
    private val resolver: WaypointResolver
) {

    companion object {
        private const val MAX_TOTAL_STOPS = 8
        private const val RESERVE_CURRENT = 1
        private const val RESERVE_DESTINATION = 1

        private const val PINNED_BONUS = 10_000.0
        private const val PROXIMITY_WEIGHT = 0.002
        private const val ORDER_PENALTY = 50.0
    }

    suspend fun buildSlice(
        currentLocation: Location,
        waypoints: List<Waypoint>,
        destination: Waypoint
    ): List<ResolvedWaypoint> {

        val active = mutableListOf<ResolvedWaypoint>()

        // -----------------------------------------------------
        // Current Location (always first)
        // -----------------------------------------------------

        active += ResolvedWaypoint(
            id = -1L,
            tripId = destination.tripId,
            name = "Current Location",
            latitude = currentLocation.latitude,
            longitude = currentLocation.longitude,
            category = null,
            catalogId = null,
            placeId = null,
            source = WaypointResolutionSource.CUSTOM_OVERRIDE
        )

        // -----------------------------------------------------
        // Resolve and score intermediate waypoints
        // -----------------------------------------------------

        val scored =
            mutableListOf<Pair<ResolvedWaypoint, Double>>()

        for (waypoint in waypoints) {

            val resolved = resolver.resolve(waypoint)
                ?: continue

            scored += Pair(
                resolved,
                score(
                    currentLocation,
                    waypoint,
                    resolved
                )
            )
        }

        scored.sortByDescending { it.second }

        val maxWaypoints =
            MAX_TOTAL_STOPS -
                    RESERVE_CURRENT -
                    RESERVE_DESTINATION

        active += scored
            .take(maxWaypoints)
            .map { it.first }

        // -----------------------------------------------------
        // Destination always last
        // -----------------------------------------------------

        resolver.resolve(destination)?.let {
            active += it
        }

        return active
    }

    private fun score(
        currentLocation: Location,
        waypoint: Waypoint,
        resolved: ResolvedWaypoint
    ): Double {

        val distance =
            distanceMeters(
                currentLocation.latitude,
                currentLocation.longitude,
                resolved.latitude,
                resolved.longitude
            )

        val proximityScore =
            1.0 / (1.0 + distance * PROXIMITY_WEIGHT)

        val pinnedScore =
            if (waypoint.isPinned)
                PINNED_BONUS
            else
                0.0

        val orderScore =
            -abs(waypoint.orderIndex.toDouble()) *
                    ORDER_PENALTY

        return pinnedScore +
                proximityScore +
                orderScore
    }

    private fun distanceMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {

        val earthRadius = 6_371_000.0

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a =
            kotlin.math.sin(dLat / 2) *
                    kotlin.math.sin(dLat / 2) +
                    kotlin.math.cos(Math.toRadians(lat1)) *
                    kotlin.math.cos(Math.toRadians(lat2)) *
                    kotlin.math.sin(dLon / 2) *
                    kotlin.math.sin(dLon / 2)

        val c =
            2 * kotlin.math.atan2(
                kotlin.math.sqrt(a),
                kotlin.math.sqrt(1 - a)
            )

        return earthRadius * c
    }
}