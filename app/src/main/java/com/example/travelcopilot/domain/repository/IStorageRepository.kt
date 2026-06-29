package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.model.ChatMessage
import com.example.travelcopilot.domain.model.Trip

/**
 * Facade-style repository for aggregated read access.
 *
 * Used for:
 * - Storage screens
 * - Debug / inspection UI
 * - AI context aggregation (optional future use)
 *
 * Should NOT be used for primary write operations.
 */
interface IStorageRepository {

    // =========================================================
    // TRIPS
    // =========================================================

    suspend fun getAllTrips(): List<Trip>

    suspend fun getTripById(tripId: Long): Trip?

    suspend fun getActiveTrip(): Trip?

    // =========================================================
    // EVENTS
    // =========================================================

    suspend fun getEventsForTrip(tripId: Long): List<TripEvent>

    suspend fun getRecentEvents(
        tripId: Long,
        limit: Int = 50
    ): List<TripEvent>

    // =========================================================
    // CHAT
    // =========================================================

    suspend fun getAllChats(): List<ChatMessage>

    suspend fun getRecentChatMessages(
        tripId: Long,
        limit: Int
    ): List<ChatMessage>
}