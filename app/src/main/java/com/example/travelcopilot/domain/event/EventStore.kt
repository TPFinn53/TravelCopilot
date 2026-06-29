package com.example.travelcopilot.domain.event

import kotlinx.coroutines.flow.Flow

interface EventStore {

    /**
     * Append a new event.
     */
    suspend fun append(event: TripEvent)

    /**
     * Append multiple events atomically if possible.
     */
    suspend fun appendAll(events: List<TripEvent>)

    /**
     * Full event stream for a trip.
     */
    fun observe(tripId: Long): Flow<List<TripEvent>>

    /**
     * Load all events for replay.
     */
    suspend fun getEvents(
        tripId: Long
    ): List<TripEvent>

    /**
     * Load events after a timestamp.
     */
    suspend fun getEventsAfter(
        tripId: Long,
        timestamp: Long
    ): List<TripEvent>
}