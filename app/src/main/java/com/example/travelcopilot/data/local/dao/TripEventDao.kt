package com.example.travelcopilot.data.local.dao

import androidx.room.*
import com.example.travelcopilot.data.local.entity.TripEntity
import com.example.travelcopilot.data.local.entity.TripEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TripEventDao {

    // ➕ Insert event (source of truth for trip history)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: TripEventEntity): Long

    @Query("SELECT * FROM trip_events WHERE id = :eventId")
    suspend fun getById(eventId: Long): TripEventEntity?

    // 📡 Live event stream (timeline / replay / UI debugging)
    @Query("""
        SELECT * FROM trip_events
        WHERE tripId = :tripId
        ORDER BY timestamp ASC
    """)
    fun observeEvents(tripId: Long): Flow<List<TripEventEntity>>

    // 🔎 Recent events (AI context injection / summarization)
    @Query("""
        SELECT * FROM trip_events
        WHERE tripId = :tripId
        ORDER BY timestamp DESC
        LIMIT :limit
    """)
    suspend fun getRecentEvents(
        tripId: Long,
        limit: Int = 50
    ): List<TripEventEntity>

    // 🧹 Delete all events for a trip
    @Query("""
        DELETE FROM trip_events
        WHERE tripId = :tripId
    """)
    suspend fun deleteForTrip(tripId: Long)

    // 🧹 Full wipe (debug / reset)
    @Query("DELETE FROM trip_events")
    suspend fun clearAll()

    // 🔎 Optional: full history fetch (replay engine use)
    @Query("""
        SELECT * FROM trip_events
        WHERE tripId = :tripId
        ORDER BY timestamp ASC
    """)
    suspend fun getAllEventsForTrip(tripId: Long): List<TripEventEntity>

    @Query("""
    DELETE FROM trip_events
    WHERE tripId = :tripId
""")
    suspend fun clearTripEvents(
        tripId: Long
    )

    @Query("""
        SELECT * FROM trip_events
        WHERE tripId = :tripId
        ORDER BY timestamp ASC
    """)
    suspend fun getAll(tripId: Long): List<TripEventEntity>

    @Query("""
    SELECT *
    FROM trip_events
    WHERE tripId = :tripId
      AND timestamp > :timestamp
    ORDER BY timestamp ASC
""")
    suspend fun getEventsAfter(
        tripId: Long,
        timestamp: Long
    ): List<TripEventEntity>
}