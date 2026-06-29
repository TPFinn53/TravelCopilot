package com.example.travelcopilot.ai.memory

import com.example.travelcopilot.ai.prompt.PromptRole
import com.example.travelcopilot.domain.model.Role
import com.example.travelcopilot.domain.repository.IChatRepository
import com.example.travelcopilot.domain.repository.ITripEventRepository
import com.example.travelcopilot.domain.repository.ITripSnapshotRepository

class TripAIContextBuilder(
    private val snapshotRepository: ITripSnapshotRepository,
    private val eventRepository: ITripEventRepository,
    private val chatRepository: IChatRepository
) {

    suspend fun build(
        tripId: Long
    ): TripAIContext {

        // =====================================================
        // Snapshot
        // =====================================================

        val snapshot =
            snapshotRepository.getLatestSnapshot(tripId)

        // =====================================================
        // Recent Events
        // =====================================================

        val recentEvents =
            eventRepository
                .getEventsForTrip(tripId)
                .takeLast(25)
                .map { event ->

                    when (event) {

                        is com.example.travelcopilot.domain.event.TripEvent.TripStarted ->
                            "Trip started"

                        is com.example.travelcopilot.domain.event.TripEvent.TripStopped ->
                            "Trip stopped"

                        is com.example.travelcopilot.domain.event.TripEvent.TripCompleted ->
                            "Trip completed"

                        is com.example.travelcopilot.domain.event.TripEvent.DrivingDetected ->
                            "Driving detected (${event.speedMps} m/s)"

                        is com.example.travelcopilot.domain.event.TripEvent.IdleDetected ->
                            "Idle detected"

                        is com.example.travelcopilot.domain.event.TripEvent.NavigationStarted ->
                            "Navigation started to ${event.destinationName ?: "destination"}"

                        is com.example.travelcopilot.domain.event.TripEvent.DestinationArrived ->
                            "Arrived at ${event.destinationName ?: "destination"}"

                        is com.example.travelcopilot.domain.event.TripEvent.Warning ->
                            "Warning: ${event.message}"

                        is com.example.travelcopilot.domain.event.TripEvent.Error ->
                            "Error: ${event.message}"

                        else ->
                            null
                    }
                }
                .filterNotNull()

        // =====================================================
        // Conversation
        // =====================================================

        val recentConversation =
            chatRepository
                .getRecentMessages(
                    tripId = tripId,
                    limit = 20
                )
                .map { message ->

                    TripConversationTurn(
                        role =
                            when (message.role) {
                                Role.USER -> PromptRole.USER
                                Role.AI -> PromptRole.ASSISTANT
                                else -> PromptRole.USER
                            },

                        content = message.content,
                        timestamp = message.timestamp
                    )
                }
        // =====================================================
        // Context
        // =====================================================

        return TripAIContext(
            tripId = tripId,

            lifecycleState =
                snapshot?.state?.javaClass?.simpleName
                    ?: "Idle",

            locationSummary =
                if (snapshot != null) {
                    "${snapshot.latitude}, ${snapshot.longitude}"
                } else {
                    null
                },

            recentEvents = recentEvents,

            recentConversation = recentConversation,

            totalDistanceMeters =
                snapshot?.totalDistanceMeters ?: 0.0,

            lastUpdatedAt =
                snapshot?.timestamp ?: 0L
        )
    }
}