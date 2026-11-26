package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.model.Waypoint
import kotlinx.coroutines.flow.Flow

interface ITripRepository {

    suspend fun createTrip(trip: Trip): Long

    suspend fun getTrip(tripId: Long): Trip?

    suspend fun getAllTrips(): List<Trip>

    suspend fun getActiveTrip(): Trip?

    suspend fun updateTrip(trip: Trip)

    suspend fun deleteTrip(tripId: Long)

    suspend fun setActiveTrip(tripId: Long?)


    // =========================================================
    // OBSERVATION
    // =========================================================

    fun observeTrips(): Flow<List<Trip>>

    fun observeActiveTrip(): Flow<Trip?>

    fun observeActiveTripId(): Flow<Long?>

    fun observeTrip(tripId: Long): Flow<Trip?>


    // =========================================================
    // WAYPOINTS
    // =========================================================

    suspend fun updateWaypoint(
        waypoint: Waypoint
    )

    suspend fun updateWaypoints(
        waypoints: List<Waypoint>
    )
}
