package com.example.travelcopilot.data.local.mapper

import com.example.travelcopilot.data.local.entity.TripWaypointEntity
import com.example.travelcopilot.domain.model.TripWaypoint

fun TripWaypointEntity.toDomain(): TripWaypoint {
    return TripWaypoint(
        id = id,
        tripId = tripId,

        catalogId = catalogId,
        orderIndex = orderIndex,

        customName = name,
        customLat = lat,
        customLng = lng,

        notes = notes,
        isPinned = isPinned,

        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun TripWaypoint.toEntity(): TripWaypointEntity {
    return TripWaypointEntity(
        id = id,
        tripId = tripId,

        catalogId = catalogId,
        orderIndex = orderIndex,

        name = customName ?: "",
        lat = customLat ?: 0.0,
        lng = customLng ?: 0.0,

        category = "USER", // or resolve from catalog if needed

        notes = notes,
        isPinned = isPinned,

        createdAt = createdAt,
        updatedAt = updatedAt
    )
}