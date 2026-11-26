package com.example.travelcopilot.data.local.mapper

import com.example.travelcopilot.data.local.entity.TripEntity
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.model.Waypoint


// =============================================================
// Entity -> Domain
// =============================================================

fun TripEntity.toDomain(): Trip {

    val destination =
        if (
            destinationLatitude != null &&
            destinationLongitude != null
        ) {

            Waypoint(
                id = 0L,
                tripId = id,
                query = destinationName ?: "",
                name = destinationName ?: "",
                latitude = destinationLatitude,
                longitude = destinationLongitude,
                placeId = null,
                category = null,
                orderIndex = 0,
                isPinned = true
            )

        } else {
            null
        }


    return Trip(
        id = id,
        name = name,

        destination = destination,

        // Hydrated separately by WaypointRepository
        waypoints = emptyList(),

        state = stateKey.toTripState(),

        createdAt = createdAt,
        startedAt = startedAt,
        completedAt = completedAt,
        lastUpdatedAt = lastUpdatedAt,

        totalDistanceMeters = totalDistanceMeters.toDouble(),
        driveTimeMs = driveTimeMs,
        idleTimeMs = idleTimeMs,

        currentLat = currentLat,
        currentLng = currentLng,
        currentLocationName = currentLocationName
    )
}



// =============================================================
// Domain -> Entity
// =============================================================

fun Trip.toEntity(): TripEntity {

    return TripEntity(

        id = id,

        name = name,


        destinationName =
            destination?.name
                ?.ifBlank {
                    destination.query
                },


        destinationLatitude =
            destination?.latitude,


        destinationLongitude =
            destination?.longitude,


        stateKey =
            state.toKey(),


        createdAt = createdAt,

        startedAt = startedAt,

        completedAt = completedAt,

        lastUpdatedAt = lastUpdatedAt,


        totalDistanceMeters =
            totalDistanceMeters.toFloat(),


        driveTimeMs = driveTimeMs,

        idleTimeMs = idleTimeMs,

        currentLat = currentLat,
        currentLng = currentLng,
        currentLocationName = currentLocationName
    )
}
