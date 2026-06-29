package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.domain.model.CatalogWaypoint
import com.example.travelcopilot.domain.model.WaypointCategory

interface IWaypointCatalogRepository {

    suspend fun getById(id: Long): CatalogWaypoint?

    suspend fun getAll(): List<CatalogWaypoint>

    suspend fun search(
        query: String
    ): List<CatalogWaypoint>

    suspend fun findNearby(
        lat: Double,
        lng: Double,
        radiusMeters: Double = 5000.0
    ): List<CatalogWaypoint>

    suspend fun findNearbyByCategory(
        lat: Double,
        lng: Double,
        category: WaypointCategory,
        radiusMeters: Double = 5000.0
    ): List<CatalogWaypoint>
}