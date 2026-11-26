package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.data.local.entity.TripSummaryEntity
import kotlinx.coroutines.flow.Flow

interface ITripSummaryRepository {
    fun observeSummaries(tripId: Long): Flow<List<TripSummaryEntity>>
    suspend fun saveSummary(summary: TripSummaryEntity): Long
    suspend fun getSummary(tripId: Long, type: String): TripSummaryEntity?
    suspend fun generateSummary(tripId: Long, type: String): TripSummaryEntity
}
