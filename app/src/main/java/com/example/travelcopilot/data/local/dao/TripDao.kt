package com.example.travelcopilot.data.local.dao

import androidx.room.*
import com.example.travelcopilot.data.local.entity.TripEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {

    // 📡 Streams all trips (for UI/history)
    @Query("SELECT * FROM trips ORDER BY createdAt DESC")
    fun observeAllTrips(): Flow<List<TripEntity>>

    // 📡 Observe active trip (used by CopilotService / state machine)
    @Query("SELECT * FROM trips WHERE isActive = 1 LIMIT 1")
    fun observeActiveTrip(): Flow<TripEntity?>

    @Query("SELECT * FROM trips WHERE id = :tripId")
    fun observeTripById(tripId: Long): Flow<TripEntity?>

    // Simple listing
    @Query("SELECT * FROM trips ORDER BY createdAt DESC")
    fun getAllTrips(): List<TripEntity>

    // 🔎 Single fetch
    @Query("SELECT * FROM trips WHERE id = :tripId")
    suspend fun getById(tripId: Long): TripEntity?

    // ➕ Create
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(trip: TripEntity): Long

    // ✏️ Update
    @Update
    suspend fun update(trip: TripEntity)

    // 🗑 Delete single trip
    @Query("DELETE FROM trips WHERE id = :tripId")
    suspend fun deleteById(tripId: Long)

    // 🧹 Clear all
    @Query("DELETE FROM trips")
    suspend fun clearAll()

    // 🚦 Active-trip management (critical for Copilot + StateMachine)
    @Query("UPDATE trips SET isActive = 0")
    suspend fun clearActiveFlag()

    @Query("UPDATE trips SET isActive = 1 WHERE id = :tripId")
    suspend fun setActive(tripId: Long)
    @Query("SELECT * FROM trips WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveTrip(): TripEntity?

    @Query("SELECT id FROM trips WHERE isActive = 1 LIMIT 1")
    fun observeActiveTripId(): Flow<Long?>
}