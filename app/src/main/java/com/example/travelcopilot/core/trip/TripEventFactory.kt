package com.example.travelcopilot.core.trip

import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.event.TripEvent.*
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.domain.state.TripState

object TripEventFactory {

    fun from(
        type: TripEventType,
        tripId: Long,
        timestamp: Long,
        metadata: Map<String, Any?> = emptyMap()
    ): TripEvent {

        return when (type) {

            TripEventType.TRIP_STARTED ->
                TripStarted(timestamp, tripId)

            TripEventType.TRIP_COMPLETED ->
                TripCompleted(timestamp, tripId)

            TripEventType.TRIP_STOPPED ->
                TripStopped(timestamp, tripId)

            TripEventType.TRIP_CREATED ->
                TripCreated(timestamp, tripId)

            TripEventType.TRIP_PAUSED ->
                TripPaused(timestamp, tripId)

            TripEventType.TRIP_RESUMED ->
                TripResumed(timestamp, tripId)

            TripEventType.NAVIGATION_FAILED ->
                NavigationFailed(
                    timestamp,
                    tripId,
                    metadata["destination"] as String,
                    metadata["reason"] as String?
                )

            TripEventType.DRIVING_DETECTED ->
                DrivingDetected(
                    timestamp = timestamp,
                    tripId = tripId,
                    speedMps = metadata["speedMps"] as? Float ?: 0f
                )
            TripEventType.IDLE_DETECTED ->
                IdleDetected(
                    timestamp = timestamp,
                    tripId = tripId,
                    durationMs = metadata["durationMs"] as? Long ?: 0L
                )
            TripEventType.PARKED_DETECTED ->
                ParkedDetected(timestamp, tripId)

            TripEventType.NAVIGATION_STARTED ->
                NavigationStarted(
                    timestamp,
                    tripId,
                    metadata["destination"] as? String
                )

            TripEventType.DESTINATION_ARRIVED ->
                DestinationArrived(
                    timestamp,
                    tripId,
                    metadata["destination"] as? String
                )

            TripEventType.USER_MESSAGE ->
                UserMessage(
                    timestamp,
                    tripId,
                    metadata["message"] as? String ?: ""
                )

            TripEventType.AI_MESSAGE ->
                AiMessage(
                    timestamp,
                    tripId,
                    metadata["message"] as? String ?: ""
                )

            TripEventType.WARNING ->
                Warning(
                    timestamp,
                    tripId,
                    metadata["message"] as? String ?: "Warning"
                )
            TripEventType.ERROR ->
                Error(
                    timestamp,
                    tripId,
                    metadata["message"] as? String ?: "Error"
                )

            TripEventType.STATE_TRANSITION_ACCEPTED ->
                StateTransitionAccepted(
                    timestamp,
                    tripId,
                    eventType = type
                )

            TripEventType.STATE_TRANSITION_REJECTED ->
                StateTransitionRejected(
                    timestamp,
                    tripId,
                    type,
                    metadata["reason"] as? String ?: "Rejected"
                )

            TripEventType.FOOD_STOP ->
                FoodStop(timestamp, tripId, metadata["location"] as String)
            TripEventType.FUEL_STOP ->
                FuelStop(timestamp, tripId, metadata["location"] as String)
            TripEventType.REST_STOP ->
                RestStop(timestamp, tripId, metadata["location"] as String)
            TripEventType.SCENIC_STOP ->
                ScenicStop(timestamp, tripId, metadata["location"] as String)
            TripEventType.VOICE_TRANSCRIPT ->
                VoiceNote(timestamp,tripId,metadata["transcript"] as String)
            TripEventType.NAVIGATION_REQUESTED ->
                NavigationRequested(timestamp, tripId, metadata["destination"] as String)
            TripEventType.USER_NOTE ->
                UserNote(timestamp, tripId, metadata["usernote"] as String)
            TripEventType.SUGGESTED_STOP ->
                StopSuggestion(timestamp, tripId, metadata["location"] as String)

            TripEventType.WAYPOINT_ARRIVED ->
                WaypointArrived(
                    timestamp = timestamp,
                    tripId = tripId,
                    waypointId = metadata["waypointId"] as? Long ?: -1L,
                    waypointName = metadata["waypointName"] as? String
                )

            TripEventType.WAYPOINT_LEFT ->
                WaypointLeft(
                    timestamp = timestamp,
                    tripId = tripId,
                    waypointId = metadata["waypointId"] as? Long ?: -1L,
                    waypointName = metadata["waypointName"] as? String
                )

            TripEventType.WAYPOINT_SKIPPED ->
                WaypointSkipped(
                    timestamp = timestamp,
                    tripId = tripId,
                    waypointId = metadata["waypointId"] as? Long ?: -1L,
                    waypointName = metadata["waypointName"] as? String,
                    reason = metadata["reason"] as? String
                )

            TripEventType.NAVIGATION_REPLANED ->
                NavigationReplaned(
                    timestamp = timestamp,
                    tripId = tripId,
                    reason = metadata["reason"] as? String
                )
        }
    }
}
