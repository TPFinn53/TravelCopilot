package com.example.travelcopilot.domain.repository

import android.location.Location
import com.example.travelcopilot.domain.model.TripLocation
import kotlinx.coroutines.flow.Flow

interface ILocationRepository {

    suspend fun insertLocation(
        tripId: Long,
        location: Location
    )
    fun observeTripLocations(
        tripId: Long
    ): Flow<List<TripLocation>>

    suspend fun addLocationPoint(
        point: TripLocation
    ): Long

    suspend fun addLocationPoints(
        locations: List<TripLocation>
    )

    suspend fun getLatestLocation(
        tripId: Long
    ): TripLocation?

    suspend fun clearTripLocations(
        tripId: Long
    )
}