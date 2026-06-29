package com.example.travelcopilot.data.repository.waypoint

import com.example.travelcopilot.data.local.dao.TripWaypointDao
import com.example.travelcopilot.data.local.mapper.toDomain
import com.example.travelcopilot.data.local.mapper.toEntity
import com.example.travelcopilot.domain.model.TripWaypoint
import com.example.travelcopilot.domain.repository.ITripWaypointRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripWaypointRepository @Inject constructor(
    private val dao: TripWaypointDao
) : ITripWaypointRepository {

    override suspend fun getTripWaypoints(
        tripId: Long
    ): List<TripWaypoint> {
        return dao.getTripWaypoints(tripId)
            .map { it.toDomain() }
    }

    override fun observeTripWaypoints(
        tripId: Long
    ): Flow<List<TripWaypoint>> {
        return dao.observeTripWaypoints(tripId)
            .map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getWaypoint(
        waypointId: Long
    ): TripWaypoint? {
        return dao.getWaypoint(waypointId)?.toDomain()
    }

    override suspend fun addWaypoint(
        waypoint: TripWaypoint
    ) {
        dao.insert(waypoint.toEntity())
    }

    override suspend fun updateWaypoint(
        waypoint: TripWaypoint
    ) {
        dao.update(waypoint.toEntity())
    }

    override suspend fun removeWaypoint(
        waypointId: Long
    ) {
        dao.delete(waypointId)
    }

    override suspend fun reorderWaypoint(
        waypointId: Long,
        newOrderIndex: Int
    ) {
        dao.updateOrderIndex(waypointId, newOrderIndex)
    }

    override suspend fun clearTripWaypoints(
        tripId: Long
    ) {
        dao.clearTripWaypoints(tripId)
    }

    override suspend fun getNextWaypoint(
        tripId: Long,
        currentOrderIndex: Int
    ): TripWaypoint? {
        return dao.getNextWaypoint(
            tripId,
            currentOrderIndex
        )?.toDomain()
    }
}