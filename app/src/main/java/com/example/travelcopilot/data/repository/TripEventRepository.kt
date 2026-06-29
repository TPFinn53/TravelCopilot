package com.example.travelcopilot.data.repository

import com.example.travelcopilot.core.engine.tracking.TrackedPoint
import com.example.travelcopilot.data.local.dao.TripEventDao
import com.example.travelcopilot.data.local.mapper.toDomain
import com.example.travelcopilot.data.local.mapper.toEntity
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.repository.ITripEventRepository
import com.example.travelcopilot.infra.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripEventRepository @Inject constructor(
    private val tripEventDao: TripEventDao,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ITripEventRepository {

    override suspend fun addEvent(event: TripEvent): Long =
        withContext(dispatcher) {
            tripEventDao.insert(event.toEntity())
        }

    override suspend fun getEvent(eventId: Long): TripEvent? =
        withContext(dispatcher) {
            tripEventDao.getById(eventId)?.toDomain()
        }

    override suspend fun getEventsForTrip(tripId: Long): List<TripEvent> =
        withContext(dispatcher) {
            tripEventDao.getAll(tripId).map { it.toDomain() }
        }
    override suspend fun getEventsAfter(
        tripId: Long,
        timestamp: Long
    ): List<TripEvent> {

        return tripEventDao.getEventsAfter(
            tripId = tripId,
            timestamp = timestamp
        ).map { it.toDomain() }
    }
    override fun observeEventsForTrip(tripId: Long): Flow<List<TripEvent>> =
        tripEventDao.observeEvents(tripId)
            .map { list -> list.map { it.toDomain() } }

    override suspend fun getRecentEvents(tripId: Long, limit: Int): List<TripEvent> =
        withContext(dispatcher) {
            tripEventDao.getRecentEvents(tripId, limit).map { it.toDomain() }
        }

    override suspend fun deleteEventsForTrip(tripId: Long) =
        withContext(dispatcher) {
            tripEventDao.deleteForTrip(tripId)
        }

    suspend fun clearAll() =
        withContext(dispatcher) {
            tripEventDao.clearAll()
        }
}