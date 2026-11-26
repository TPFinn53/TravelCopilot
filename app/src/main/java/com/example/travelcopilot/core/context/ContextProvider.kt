package com.example.travelcopilot.core.context

import com.example.travelcopilot.core.analytics.TripAnalytics
import com.example.travelcopilot.domain.repository.*
import com.example.travelcopilot.domain.constants.QueryLimits
import com.example.travelcopilot.infra.location.LocationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ContextProvider @Inject constructor(
    val tripRepository: ITripRepository,
    val eventRepository: ITripEventRepository,
    val chatRepository: IChatRepository,
    val memoryRepository: IMemoryRepository,
    val locationProvider: LocationProvider
) {

    suspend fun getSnapshot(tripId: Long?, userQuery: String? = null): ContextSnapshot =
        withContext(Dispatchers.Default) {

        // ✅ Trip
        val trip = tripId?.let { tripRepository.getTrip(it)
            ?: throw IllegalStateException("Trip not found: $it") }

        // ✅ Location
        val location = locationProvider.getCurrentLocation()

        // ✅ Messages (LIMIT to recent)
        val messages = chatRepository.getRecentMessages(tripId, QueryLimits.CHAT_MESSAGES)

        // ✅ Memories (Relevant to current query)
        val relevantMemories = if (userQuery != null) {
            memoryRepository.getRelevantMemories(userQuery)
        } else {
            emptyList()
        }

        // ✅ Time calculations
        val currentTime = System.currentTimeMillis()

        // ✅ Events
        val events = tripId?.let { eventRepository.getRecentEvents(it) } ?: emptyList()

        val driveDurationMs = TripAnalytics.calculateDriveTime(events)
        val idleDurationMs = TripAnalytics.calculateIdleTime(events)
        val lastAiResponseTime = chatRepository.latestAssistantMessage(tripId)?.timestamp
            ?: TripAnalytics.findLastAiResponseTime(events)
        
        val speed = location?.speed ?: 0.0f
        val isStopped = speed < 2.0f

        val tripContext = trip?.let { TripContext(
            tripId = trip.id,
            tripName = trip.name,
            tripState = trip.state
        ) }

        val timeContext = TimeContext(
            currentTime = currentTime,
            driveDurationMs = driveDurationMs,
            idleDurationMs = idleDurationMs,
            lastAiResponseTime = lastAiResponseTime
        )

        val memoryContext = MemoryContext(
            recentEvents = events,
            recentMessages = messages,
            relevantMemories = relevantMemories,
            lastAiResponseTime = lastAiResponseTime
        )

        val signalContext = SignalContext(
            fuelLevelPercent = null // To be implemented with OBD2/Vehicle API
        )

        val locationContext = LocationContext(
            location = location,
            placeName = location?.placeName,
            city = location?.city,
            regionState = location?.regionState,
            distanceToDestinationMeters = null,
            isStopped = isStopped
        )

        ContextSnapshot(
            trip = tripContext,
            location = locationContext,
            time = timeContext,
            memory = memoryContext,
            signals = signalContext
        )
    }
}