package com.example.travelcopilot.data.repository

import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.model.ChatMessage
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.repository.IChatRepository
import com.example.travelcopilot.domain.repository.IStorageRepository
import com.example.travelcopilot.domain.repository.ITripEventRepository
import com.example.travelcopilot.domain.repository.ITripRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StorageRepository @Inject constructor(
    private val tripRepository: ITripRepository,
    private val chatRepository: IChatRepository,
    private val eventRepository: ITripEventRepository
) : IStorageRepository {

    // =========================================================
    // TRIPS
    // =========================================================

    override suspend fun getAllTrips(): List<Trip> {
        return tripRepository.getAllTrips()
    }

    override suspend fun getTripById(
        tripId: Long
    ): Trip? {
        return tripRepository.getTrip(tripId)
    }

    override suspend fun getActiveTrip(): Trip? {
        return tripRepository.getActiveTrip()
    }

    // Convenience methods (not part of IStorageRepository)

    // =========================================================
    // EVENTS
    // =========================================================

    override suspend fun getEventsForTrip(
        tripId: Long
    ): List<TripEvent> {
        return eventRepository.getEventsForTrip(tripId)
    }

    override suspend fun getRecentEvents(
        tripId: Long,
        limit: Int
    ): List<TripEvent> {
        return eventRepository.getRecentEvents(
            tripId,
            limit
        )
    }
    // =========================================================
    // CHAT
    // =========================================================

    suspend fun getChatMessages(
        tripId: Long
    ): List<ChatMessage> {
        return chatRepository.getMessages(tripId)
    }

    override suspend fun getAllChats(): List<ChatMessage> {
        return chatRepository.getAllMessages()
    }

    override suspend fun getRecentChatMessages(
        tripId: Long,
        limit: Int
    ): List<ChatMessage> {
        return chatRepository.getRecentMessages(
            tripId,
            limit
        )
    }
}