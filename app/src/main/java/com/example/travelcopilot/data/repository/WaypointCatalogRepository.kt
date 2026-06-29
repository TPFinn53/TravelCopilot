package com.example.travelcopilot.data.repository

import com.example.travelcopilot.core.geo.distanceMeters
import com.example.travelcopilot.data.local.dao.WaypointCatalogDao
import com.example.travelcopilot.data.mapper.toDomain
import com.example.travelcopilot.domain.model.CatalogWaypoint
import com.example.travelcopilot.domain.model.WaypointCategory
import com.example.travelcopilot.domain.repository.IWaypointCatalogRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaypointCatalogRepository @Inject constructor(
    private val dao: WaypointCatalogDao
) : IWaypointCatalogRepository {

    override suspend fun getById(id: Long): CatalogWaypoint? =
        dao.getById(id)?.toDomain()

    override suspend fun getAll(): List<CatalogWaypoint> =
        dao.getAll()
            .map { it.toDomain() }

    override suspend fun search(query: String): List<CatalogWaypoint> =
        dao.search(query.trim())
            .map { it.toDomain() }

    override suspend fun findNearby(
        lat: Double,
        lng: Double,
        radiusMeters: Double
    ): List<CatalogWaypoint> =
        loadWaypoints()
            .filter { it.distanceTo(lat, lng) <= radiusMeters }

    override suspend fun findNearbyByCategory(
        lat: Double,
        lng: Double,
        category: WaypointCategory,
        radiusMeters: Double
    ): List<CatalogWaypoint> =
        loadWaypoints()
            .filter { waypoint ->
                waypoint.category == category &&
                        waypoint.distanceTo(lat, lng) <= radiusMeters
            }

    private suspend fun loadWaypoints(): List<CatalogWaypoint> =
        dao.getAllForFiltering().map { it.toDomain() }

    private fun CatalogWaypoint.distanceTo(
        lat: Double,
        lng: Double
    ): Double =
        distanceMeters(
            lat1 = lat,
            lng1 = lng,
            lat2 = this.lat,
            lng2 = this.lng
        )
}