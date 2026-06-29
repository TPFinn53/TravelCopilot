package com.example.travelcopilot.infra.location.resolver

import com.example.travelcopilot.domain.model.WaypointCategory
import com.example.travelcopilot.domain.navigation.IWaypointResolver
import com.example.travelcopilot.domain.navigation.ResolvedWaypoint
import com.example.travelcopilot.domain.navigation.Waypoint
import com.example.travelcopilot.domain.navigation.WaypointResolutionSource
import com.example.travelcopilot.infra.location.geocoding.GeoCoderService
import com.example.travelcopilot.infra.location.places.IPlacesService
import javax.inject.Inject

class DefaultWaypointResolver @Inject constructor(
    private val placesService: IPlacesService,
    private val geoCoderService: GeoCoderService
) : IWaypointResolver {

    override suspend fun resolve(waypoint: Waypoint): ResolvedWaypoint? {

        // 1. Try Places first (highest confidence for POIs)
        val placeCandidates = placesService.searchPlaces(
            query = waypoint.query,
            limit = 3
        )

        val bestPlace = placeCandidates.maxByOrNull { it.confidence }

        if (bestPlace != null && bestPlace.confidence >= 0.7f) {
            return ResolvedWaypoint(
                id = waypoint.id,
                tripId = waypoint.tripId,
                name = bestPlace.name,
                latitude = bestPlace.latitude,
                longitude = bestPlace.longitude,
                category = WaypointCategory.UNKNOWN,
                catalogId = null,
                placeId = bestPlace.placeId,
                source = WaypointResolutionSource.GOOGLE_PLACES
            )
        }

        // 2. Fallback to geocoding (addresses, vague queries)
        val geoResult = geoCoderService.geocode(waypoint.query)

        if (geoResult != null) {
            return ResolvedWaypoint(
                id = waypoint.id,
                tripId = waypoint.tripId,
                name = waypoint.name.ifBlank { waypoint.query },
                latitude = geoResult.latitude,
                longitude = geoResult.longitude,
                placeId = geoResult.placeId,
                category = WaypointCategory.UNKNOWN,
                catalogId = null,
                source = WaypointResolutionSource.GEOCODER
            )
        }

        // 3. Resolution failed
        return null
    }
}