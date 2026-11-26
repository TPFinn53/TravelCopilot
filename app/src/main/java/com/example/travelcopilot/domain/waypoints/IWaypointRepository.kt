package com.example.travelcopilot.domain.waypoints

import com.example.travelcopilot.domain.model.Waypoint
import kotlinx.coroutines.flow.Flow

interface IWaypointRepository {

    suspend fun getWaypoints(
        tripId: Long
    ): List<Waypoint>

    suspend fun getById(
        id: Long
    ): Waypoint?

    suspend fun getByQuery(
        query: String
    ): Waypoint?

    suspend fun insert(
        waypoint: Waypoint
    )

    suspend fun delete(
        waypointId: Long
    )

    fun observeWaypoints(tripId: Long): Flow<List<Waypoint>>
}