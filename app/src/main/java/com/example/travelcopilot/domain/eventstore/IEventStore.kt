package com.example.travelcopilot.domain.eventstore

import com.example.travelcopilot.domain.event.TripEvent
import kotlinx.coroutines.flow.Flow

interface IEventStore {
    suspend fun append(event: TripEvent)
    suspend fun load(tripId: Long): List<TripEvent>
}