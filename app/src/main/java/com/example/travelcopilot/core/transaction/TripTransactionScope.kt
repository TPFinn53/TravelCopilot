package com.example.travelcopilot.core.transaction

import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.model.TripSnapshot

interface TripTransactionScope {

    suspend fun updateTrip(trip: Trip)

    suspend fun addEvent(event: TripEvent)

    suspend fun saveSnapshot(snapshot: TripSnapshot)
}