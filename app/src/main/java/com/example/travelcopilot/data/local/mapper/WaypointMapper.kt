package com.example.travelcopilot.data.local.mapper

import com.example.travelcopilot.data.local.entity.WaypointEntity
import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.model.WaypointCategory


fun WaypointEntity.toDomain(): Waypoint {

    return Waypoint(
        id = id,
        tripId = tripId,
        query = query,
        name = name,
        latitude = latitude,
        longitude = longitude,
        placeId = placeId,
        category = category?.let {
            WaypointCategory.valueOf(it)
        },
        orderIndex = orderIndex,
        isPinned = isPinned
    )
}


fun Waypoint.toEntity(): WaypointEntity {

    return WaypointEntity(
        id = id,
        tripId = tripId,
        query = query,
        name = name,
        latitude = latitude,
        longitude = longitude,
        placeId = placeId,
        category = category?.name,
        orderIndex = orderIndex,
        isPinned = isPinned
    )
}