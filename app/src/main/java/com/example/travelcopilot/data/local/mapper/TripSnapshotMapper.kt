package com.example.travelcopilot.data.local.mapper

import com.example.travelcopilot.data.local.entity.TripSnapshotEntity
import com.example.travelcopilot.domain.model.TripSnapshot
import com.example.travelcopilot.domain.state.TripState

fun TripSnapshotEntity.toDomain(): TripSnapshot {
    return TripSnapshot(
        id = id,
        tripId = tripId,
        state = state.toTripState(),
        latitude = latitude,
        longitude = longitude,
        totalDistanceMeters = totalDistanceMeters,
        timestamp = timestamp
    )
}

fun TripSnapshot.toEntity(): TripSnapshotEntity {
    return TripSnapshotEntity(
        id = id,
        tripId = tripId,
        state = state.toKey(),
        latitude = latitude,
        longitude = longitude,
        totalDistanceMeters = totalDistanceMeters,
        timestamp = timestamp
    )
}
