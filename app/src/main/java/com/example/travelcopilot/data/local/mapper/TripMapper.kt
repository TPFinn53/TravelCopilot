package com.example.travelcopilot.data.local.mapper

import com.example.travelcopilot.data.local.entity.TripEntity
import com.example.travelcopilot.domain.model.Trip

// =============================================================
// Entity -> Domain
// =============================================================

fun TripEntity.toDomain(): Trip {

    return Trip(
        id = id,
        name = name,
        destinationName = destinationName,
        destinationLatitude = destinationLatitude,
        destinationLongitude = destinationLongitude,

        // FIXED FIELD NAME
        state = stateKey.toTripState(),

        createdAt = createdAt,
        startedAt = startedAt,
        completedAt = completedAt,
        lastUpdatedAt = lastUpdatedAt,
        totalDistanceMeters = totalDistanceMeters.toDouble(),
        driveTimeMs = driveTimeMs,
        idleTimeMs = idleTimeMs
    )
}
// =============================================================
// Domain -> Entity
// =============================================================
fun Trip.toEntity(): TripEntity {

    return TripEntity(
        id = id,
        name = name,
        destinationName = destinationName,
        destinationLatitude = destinationLatitude,
        destinationLongitude = destinationLongitude,

        // FIXED FIELD NAME
        stateKey = state.toKey(),

        createdAt = createdAt,
        startedAt = startedAt,
        completedAt = completedAt,
        lastUpdatedAt = lastUpdatedAt,
        totalDistanceMeters = totalDistanceMeters.toFloat(),
        driveTimeMs = driveTimeMs,
        idleTimeMs = idleTimeMs
    )
}