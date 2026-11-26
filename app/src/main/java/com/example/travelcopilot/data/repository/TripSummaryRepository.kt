package com.example.travelcopilot.data.repository

import com.example.travelcopilot.core.analytics.TripAnalytics
import com.example.travelcopilot.data.local.dao.TripEventDao
import com.example.travelcopilot.data.local.dao.TripSummaryDao
import com.example.travelcopilot.data.local.entity.TripSummaryEntity
import com.example.travelcopilot.data.local.mapper.toDomain
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.repository.ITripSummaryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripSummaryRepository @Inject constructor(
    private val summaryDao: TripSummaryDao,
    private val eventDao: TripEventDao,
    private val tripRepository: TripRepository
) : ITripSummaryRepository {

    override fun observeSummaries(tripId: Long): Flow<List<TripSummaryEntity>> {
        return summaryDao.getSummariesForTrip(tripId)
    }

    override suspend fun saveSummary(summary: TripSummaryEntity): Long {
        return summaryDao.insert(summary)
    }

    override suspend fun getSummary(tripId: Long, type: String): TripSummaryEntity? {
        return summaryDao.getSummary(tripId, type)
    }

    override suspend fun generateSummary(tripId: Long, type: String): TripSummaryEntity {
        val trip = tripRepository.getTrip(tripId) ?: throw IllegalArgumentException("Trip not found")
        val entities = eventDao.getAll(tripId)
        val events = entities.map { it.toDomain() }

        val driveTime = TripAnalytics.calculateDriveTime(events)
        val idleTime = TripAnalytics.calculateIdleTime(events)
        val stopCount = events.count { 
            it is TripEvent.RestStop || it is TripEvent.FuelStop || 
            it is TripEvent.FoodStop || it is TripEvent.ScenicStop 
        }
        val noteCount = events.count { it is TripEvent.UserNote || it is TripEvent.VoiceNote }

        val content = buildSummaryContent(trip.name, type, driveTime, stopCount, noteCount)

        val summary = TripSummaryEntity(
            tripId = tripId,
            summaryType = type,
            content = content,
            totalDistanceMeters = trip.totalDistanceMeters.toDouble(),
            driveTimeMs = driveTime,
            idleTimeMs = idleTime,
            stopCount = stopCount,
            noteCount = noteCount
        )

        summaryDao.insert(summary)
        return summary
    }

    private fun buildSummaryContent(
        tripName: String,
        type: String,
        driveTime: Long,
        stopCount: Int,
        noteCount: Int
    ): String {
        val hours = driveTime / 3_600_000
        val minutes = (driveTime % 3_600_000) / 60_000
        
        return """
            Trip Summary for $tripName ($type)
            -----------------------------------
            Total Drive Time: ${hours}h ${minutes}m
            Stops Logged: $stopCount
            Notes Taken: $noteCount
            
            It was a productive session. Safe travels!
        """.trimIndent()
    }
}
