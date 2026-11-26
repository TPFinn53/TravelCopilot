package com.example.travelcopilot.domain.mapper

import com.example.travelcopilot.domain.model.StopCandidate
import com.example.travelcopilot.domain.model.Waypoint

fun StopCandidate.toWaypoint(
    tripId: Long,
    orderIndex: Int
): Waypoint =
    Waypoint(
        id = 0L,
        tripId = tripId,
        query = name,
        name = name,
        latitude = latitude,
        longitude = longitude,
        placeId = null,
        category = null,
        orderIndex = orderIndex,
        isPinned = false
    )