package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.domain.model.TripWaypoint

interface ITripWaypointRepository {

    suspend fun getTripWaypoints(tripId: Long): List<TripWaypoint>

    fun observeTripWaypoints(tripId: Long): kotlinx.coroutines.flow.Flow<List<TripWaypoint>>

    suspend fun getWaypoint(waypointId: Long): TripWaypoint?

    suspend fun addWaypoint(waypoint: TripWaypoint)

    suspend fun updateWaypoint(waypoint: TripWaypoint)

    suspend fun removeWaypoint(waypointId: Long)

    suspend fun reorderWaypoint(waypointId: Long, newOrderIndex: Int)

    suspend fun clearTripWaypoints(tripId: Long)

    suspend fun getNextWaypoint(
        tripId: Long,
        currentOrderIndex: Int
    ): TripWaypoint?
}