package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.domain.event.TripEvent
import kotlinx.coroutines.flow.Flow

interface ITripEventRepository {

    suspend fun addEvent(event: TripEvent): Long

    suspend fun getEvent(eventId: Long): TripEvent?

    suspend fun getEventsForTrip(tripId: Long): List<TripEvent>
    suspend fun getEventsAfter(
        tripId: Long,
        timestamp: Long
    ): List<TripEvent>

    fun observeEventsForTrip(tripId: Long): Flow<List<TripEvent>>

    suspend fun getRecentEvents(tripId: Long, limit: Int = 50): List<TripEvent>

    suspend fun deleteEventsForTrip(tripId: Long)
}