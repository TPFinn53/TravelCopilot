package com.example.travelcopilot.data.local.dao

import androidx.room.*
import com.example.travelcopilot.data.local.entity.WaypointEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WaypointDao {

    @Query("SELECT * FROM waypoints WHERE id = :id")
    suspend fun getById(id: Long): WaypointEntity?

    @Query("SELECT * FROM waypoints WHERE tripId = :tripId")
    suspend fun getByTripId(tripId: Long): List<WaypointEntity>

    @Query("SELECT * FROM waypoints WHERE `query` = :query")
    suspend fun getByQuery(query: String): WaypointEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: WaypointEntity): Long

    @Update
    suspend fun update(entity: WaypointEntity)

    @Delete
    suspend fun delete(entity: WaypointEntity)

    @Query("DELETE FROM waypoints WHERE tripId = :tripId")
    suspend fun deleteByTripId(tripId: Long)

    @Query("""
    SELECT *
    FROM waypoints
    WHERE tripId = :tripId
    ORDER BY orderIndex
""")
    fun observeByTripId(
        tripId: Long
    ): Flow<List<WaypointEntity>>
}