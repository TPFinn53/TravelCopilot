package com.example.travelcopilot.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.travelcopilot.data.local.entity.TripSummaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TripSummaryDao {
    @Query("SELECT * FROM trip_summaries WHERE tripId = :tripId")
    fun getSummariesForTrip(tripId: Long): Flow<List<TripSummaryEntity>>

    @Query("SELECT * FROM trip_summaries WHERE tripId = :tripId AND summaryType = :type LIMIT 1")
    suspend fun getSummary(tripId: Long, type: String): TripSummaryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(summary: TripSummaryEntity): Long

    @Query("DELETE FROM trip_summaries WHERE tripId = :tripId")
    suspend fun deleteForTrip(tripId: Long)
}
