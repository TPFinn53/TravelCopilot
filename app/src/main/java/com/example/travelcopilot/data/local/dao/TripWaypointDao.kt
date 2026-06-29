package com.example.travelcopilot.data.local.dao

import androidx.room.*
import com.example.travelcopilot.data.local.entity.TripWaypointEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TripWaypointDao {

    @Query("""
        SELECT * 
        FROM trip_waypoints 
        WHERE tripId = :tripId 
        ORDER BY orderIndex
    """)
    fun observeTripWaypoints(
        tripId: Long
    ): Flow<List<TripWaypointEntity>>

    @Query("""
        SELECT * 
        FROM trip_waypoints 
        WHERE tripId = :tripId 
        ORDER BY orderIndex
    """)
    suspend fun getTripWaypoints(
        tripId: Long
    ): List<TripWaypointEntity>

    @Query("SELECT * FROM trip_waypoints WHERE id = :id")
    suspend fun getWaypoint(
        id: Long
    ): TripWaypointEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(
        entity: TripWaypointEntity
    )

    @Update
    suspend fun update(
        entity: TripWaypointEntity
    )

    @Query("DELETE FROM trip_waypoints WHERE id = :id")
    suspend fun delete(
        id: Long
    )

    @Query("""
        UPDATE trip_waypoints
        SET orderIndex = :orderIndex
        WHERE id = :id
    """)
    suspend fun updateOrderIndex(
        id: Long,
        orderIndex: Int
    )

    @Query("""
        DELETE FROM trip_waypoints
        WHERE tripId = :tripId
    """)
    suspend fun clearTripWaypoints(
        tripId: Long
    )

    @Query("""
        SELECT * 
        FROM trip_waypoints
        WHERE tripId = :tripId
          AND orderIndex > :currentOrderIndex
        ORDER BY orderIndex
        LIMIT 1
    """)
    suspend fun getNextWaypoint(
        tripId: Long,
        currentOrderIndex: Int
    ): TripWaypointEntity?
}