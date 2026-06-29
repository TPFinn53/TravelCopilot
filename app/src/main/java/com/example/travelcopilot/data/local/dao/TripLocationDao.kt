package com.example.travelcopilot.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.travelcopilot.data.local.entity.TripLocationEntity
import com.example.travelcopilot.data.local.entity.TripSnapshotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TripLocationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(
        entity: TripLocationEntity
    ): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(
        entity: TripLocationEntity
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocations(
        entities: List<TripLocationEntity>
    )

    @Query(
        """
        SELECT * FROM trip_locations
        WHERE tripId = :tripId
        ORDER BY timestamp ASC
        """
    )
    fun observeTripLocations(
        tripId: Long
    ): Flow<List<TripLocationEntity>>

    @Query(
        """
        SELECT * FROM trip_locations
        WHERE tripId = :tripId
        ORDER BY timestamp ASC
        """
    )
    suspend fun getTripLocations(
        tripId: Long
    ): List<TripLocationEntity>

    @Query(
        """
        DELETE FROM trip_locations
        WHERE tripId = :tripId
        """
    )
    suspend fun deleteTripLocations(
        tripId: Long
    )

    @Query("""
        SELECT * FROM trip_locations
        WHERE tripId = :tripId
        ORDER BY timestamp DESC
        LIMIT 1
    """)
    suspend fun getLatestLocation(
        tripId: Long
    ): TripLocationEntity?

}