package com.example.travelcopilot.data.repository

import com.example.travelcopilot.data.local.dao.WaypointDao
import com.example.travelcopilot.data.local.mapper.toDomain
import com.example.travelcopilot.data.local.mapper.toEntity
import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.waypoints.IWaypointRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
    class WaypointRepository @Inject constructor(
    private val dao: WaypointDao
) : IWaypointRepository {


    override suspend fun getById(
        id: Long
    ): Waypoint? {

        return dao.getById(id)
            ?.toDomain()
    }


    override suspend fun getWaypoints(
        tripId: Long
    ): List<Waypoint> {

        return dao.getByTripId(tripId)
            .map { entity ->
                entity.toDomain()
            }
    }


    override suspend fun getByQuery(
        query: String
    ): Waypoint? {

        return dao.getByQuery(query)
            ?.toDomain()
    }


    override suspend fun insert(
        waypoint: Waypoint
    ) {

        dao.insert(
            waypoint.toEntity()
        )
    }
    override suspend fun delete(
        waypointId: Long
    ) {

        dao.deleteByTripId(
            waypointId
        )
    }
    override fun observeWaypoints(
        tripId: Long
    ): Flow<List<Waypoint>> {

        return dao.observeByTripId(tripId)
            .map { entities ->
                entities.map { it.toDomain() }
            }
    }
}