package com.example.travelcopilot.data.mapper

import com.example.travelcopilot.data.local.entity.CatalogWaypointEntity
import com.example.travelcopilot.domain.model.CatalogWaypoint
import com.example.travelcopilot.domain.model.WaypointCategory

fun CatalogWaypointEntity.toDomain(): CatalogWaypoint =
    CatalogWaypoint(
        id = id,
        name = name,
        lat = lat,
        lng = lng,
        category = category
    )

fun CatalogWaypoint.toEntity(): CatalogWaypointEntity =
    CatalogWaypointEntity(
        id = id,
        name = name,
        lat = lat,
        lng = lng,
        category = category
    )