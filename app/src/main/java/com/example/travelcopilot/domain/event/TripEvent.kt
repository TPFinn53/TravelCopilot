package com.example.travelcopilot.domain.event

sealed class TripEvent {

    abstract val timestamp: Long
    abstract val tripId: Long

    // =========================================================
    // LIFECYCLE
    // =========================================================

    data class TripCreated(
        override val timestamp: Long,
        override val tripId: Long
    ) : TripEvent()

    data class TripStarted(
        override val timestamp: Long,
        override val tripId: Long
    ) : TripEvent()

    data class TripStopped(
        override val timestamp: Long,
        override val tripId: Long
    ) : TripEvent()
    data class TripPaused(
        override val timestamp: Long,
        override val tripId: Long
    ) : TripEvent()

    data class TripResumed(
        override val timestamp: Long,
        override val tripId: Long
    ) : TripEvent()

    data class TripCompleted(
        override val timestamp: Long,
        override val tripId: Long
    ) : TripEvent()

    // =========================================================
    // MOVEMENT
    // =========================================================

    data class DrivingDetected(
        override val timestamp: Long,
        override val tripId: Long,
        val speedMps: Float
    ) : TripEvent()

    data class IdleDetected(
        override val timestamp: Long,
        override val tripId: Long,
        val durationMs: Long
    ) : TripEvent()

    data class ParkedDetected(
        override val timestamp: Long,
        override val tripId: Long
    ) : TripEvent()

    // =========================================================
    // NAVIGATION
    // =========================================================

    data class NavigationRequested(
        override val timestamp: Long,
        override val tripId: Long,
        val destinationName: String?
    ) : TripEvent()
    data class NavigationStarted(
        override val timestamp: Long,
        override val tripId: Long,
        val destinationName: String?
    ) : TripEvent()

    data class NavigationFailed(
        override val timestamp: Long,
        override val tripId: Long,
        val destinationName: String,
        val reason: String?
    ) : TripEvent()

    data class DestinationArrived(
        override val timestamp: Long,
        override val tripId: Long,
        val destinationName: String?
    ) : TripEvent()

    data class NavigationReplaned(
        override val timestamp: Long,
        override val tripId: Long,
        val reason: String? = null
    ) : TripEvent()

    // =========================================================
    // INTERACTION
    // =========================================================

    data class UserMessage(
        override val timestamp: Long,
        override val tripId: Long,
        val text: String
    ) : TripEvent()

    data class AiMessage(
        override val timestamp: Long,
        override val tripId: Long,
        val text: String
    ) : TripEvent()

    data class VoiceNote(
        override val timestamp: Long,
        override val tripId: Long,
        val transcript: String
    ) : TripEvent()

    data class UserNote(
        override val timestamp: Long,
        override val tripId: Long,
        val text: String
    ) : TripEvent()

    data class FuelStop(
        override val timestamp: Long,
        override val tripId: Long,
        val locationName: String?
    ) : TripEvent()

    data class RestStop(
        override val timestamp: Long,
        override val tripId: Long,
        val locationName: String?
    ) : TripEvent()

    data class ScenicStop(
        override val timestamp: Long,
        override val tripId: Long,
        val locationName: String?
    ) : TripEvent()

    data class FoodStop(
        override val timestamp: Long,
        override val tripId: Long,
        val locationName: String?
    ) : TripEvent()

    data class StopSuggestion(
        override val timestamp: Long,
        override val tripId: Long,
        val locationName: String?
    ) : TripEvent()

    // =========================================================
    // SYSTEM
    // =========================================================

    data class Warning(
        override val timestamp: Long,
        override val tripId: Long,
        val message: String
    ) : TripEvent()

    data class Error(
        override val timestamp: Long,
        override val tripId: Long,
        val message: String
    ) : TripEvent()

    data class StateTransitionAccepted(
        override val timestamp: Long,
        override val tripId: Long,
        val eventType: TripEventType
    ) : TripEvent()

    data class StateTransitionRejected(
        override val timestamp: Long,
        override val tripId: Long,
        val eventType: TripEventType,
        val reason: String
    ) : TripEvent()

    data class WaypointArrived(
        override val timestamp: Long,
        override val tripId: Long,
        val waypointId: Long,
        val waypointName: String?
    ) : TripEvent()

    data class WaypointLeft(
        override val timestamp: Long,
        override val tripId: Long,
        val waypointId: Long,
        val waypointName: String?
    ) : TripEvent()

    data class WaypointSkipped(
        override val timestamp: Long,
        override val tripId: Long,
        val waypointId: Long,
        val waypointName: String?,
        val reason: String? = null
    ) : TripEvent()
}
