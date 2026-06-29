package com.example.travelcopilot.data.store.event

import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.eventstore.IEventStore

class InMemoryEventStore : IEventStore {

    private val events = mutableListOf<TripEvent>()

    override suspend fun append(event: TripEvent) {
        events.add(event)
    }
    override suspend fun load(tripId: Long): List<TripEvent> {
        return events.filter { it.tripId == tripId }
    }
}