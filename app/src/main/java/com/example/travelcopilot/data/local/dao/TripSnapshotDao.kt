package com.example.travelcopilot.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.travelcopilot.data.local.entity.TripSnapshotEntity

@Dao
interface TripSnapshotDao {

    // =========================================================
    // INSERT
    // =========================================================

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(
        snapshot: TripSnapshotEntity
    ): Long

    // =========================================================
    // LATEST SNAPSHOT
    // =========================================================

    @Query("""
        SELECT * FROM trip_snapshots
        WHERE tripId = :tripId
        ORDER BY timestamp DESC
        LIMIT 1
    """)
    suspend fun getLatestSnapshot(
        tripId: Long
    ): TripSnapshotEntity?

    // =========================================================
    // ALL SNAPSHOTS FOR TRIP
    // =========================================================

    @Query("""
        SELECT * FROM trip_snapshots
        WHERE tripId = :tripId
        ORDER BY timestamp DESC
    """)
    suspend fun getSnapshotsForTrip(
        tripId: Long
    ): List<TripSnapshotEntity>

    // =========================================================
    // DELETE FOR TRIP
    // =========================================================

    @Query("""
        DELETE FROM trip_snapshots
        WHERE tripId = :tripId
    """)
    suspend fun deleteSnapshotsForTrip(
        tripId: Long
    )

    // =========================================================
    // CLEAR ALL
    // =========================================================

    @Query("""
        DELETE FROM trip_snapshots
    """)
    suspend fun clearAll()
}