package com.example.travelcopilot.core.engine.waypoint

import com.example.travelcopilot.domain.model.TripWaypoint
import com.example.travelcopilot.domain.model.WaypointCategory
import com.example.travelcopilot.domain.navigation.ResolvedWaypoint
import com.example.travelcopilot.domain.navigation.WaypointResolutionSource
import com.example.travelcopilot.domain.repository.IWaypointCatalogRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaypointResolver @Inject constructor(
    private val catalogRepository: IWaypointCatalogRepository
) {

    suspend fun resolve(
        tripWaypoint: TripWaypoint
    ): ResolvedWaypoint {

        val catalogWaypoint =
            tripWaypoint.catalogId?.let { id ->
                catalogRepository.getById(id)
            }

        val latitude = when {
            tripWaypoint.customLat != null ->
                tripWaypoint.customLat

            catalogWaypoint != null ->
                catalogWaypoint.lat

            else ->
                throw IllegalStateException(
                    "Waypoint ${tripWaypoint.id} has no latitude."
                )
        }

        val longitude = when {
            tripWaypoint.customLng != null ->
                tripWaypoint.customLng

            catalogWaypoint != null ->
                catalogWaypoint.lng

            else ->
                throw IllegalStateException(
                    "Waypoint ${tripWaypoint.id} has no longitude."
                )
        }

        val name =
            tripWaypoint.customName
                ?: catalogWaypoint?.name
                ?: "Unnamed Waypoint"

        val category =
            catalogWaypoint?.category
                ?: WaypointCategory.USER

        val catalogId =
            catalogWaypoint?.id

        val source = when {
            tripWaypoint.customLat != null &&
                    tripWaypoint.customLng != null ->
                WaypointResolutionSource.COORDINATES

            catalogWaypoint != null ->
                WaypointResolutionSource.INTERNAL_DB

            else ->
                WaypointResolutionSource.FALLBACK_GEOCODE
        }

        return ResolvedWaypoint(
            id = tripWaypoint.id,
            tripId = tripWaypoint.tripId,
            name = name,
            latitude = latitude,
            longitude = longitude,
            catalogId = catalogId,
            category = category,
            placeId = null,
            source = source
        )
    }
}