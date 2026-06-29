package com.example.travelcopilot.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.travelcopilot.data.local.entity.CatalogWaypointEntity

@Dao
interface WaypointCatalogDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<CatalogWaypointEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CatalogWaypointEntity)

    @Query("SELECT * FROM waypoint_catalog WHERE id = :id")
    suspend fun getById(id: Long): CatalogWaypointEntity?

    @Query("SELECT * FROM waypoint_catalog")
    suspend fun getAll(): List<CatalogWaypointEntity>

    // ----------------------------
    // SIMPLE GEO SEARCH (NO SPATIAL DB)
    // ----------------------------
    @Query(
        """
        SELECT * FROM waypoint_catalog
    """
    )
    suspend fun getAllForFiltering(): List<CatalogWaypointEntity>

    @Query(
        """
SELECT *
FROM waypoint_catalog
WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%'
   OR LOWER(category) LIKE '%' || LOWER(:query) || '%'
ORDER BY name
"""
    )
    suspend fun search(query: String): List<CatalogWaypointEntity>
}