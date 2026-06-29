package com.example.travelcopilot.data.local.mapper

import com.example.travelcopilot.data.local.entity.TripLocationEntity
import com.example.travelcopilot.domain.model.TripLocation

fun TripLocationEntity.toDomain(): TripLocation {

    return TripLocation(
        id = id,
        tripId = tripId,
        latitude = latitude,
        longitude = longitude,
        accuracyMeters = accuracyMeters,
        speedMps = speedMps,
        bearing = bearing,
        altitudeMeters = altitudeMeters,
        timestamp = timestamp
    )
}

fun TripLocation.toEntity(): TripLocationEntity {

    return TripLocationEntity(
        id = id,
        tripId = tripId,
        latitude = latitude,
        longitude = longitude,
        accuracyMeters = accuracyMeters,
        speedMps = speedMps,
        bearing = bearing,
        altitudeMeters = altitudeMeters,
        timestamp = timestamp
    )
}