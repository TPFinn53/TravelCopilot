package com.example.travelcopilot.data.local.mapper

import com.example.travelcopilot.data.local.entity.TripEventEntity
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.event.TripEvent.*
import com.example.travelcopilot.domain.event.TripEventType

// ============================================================
// DOMAIN -> ENTITY
// ============================================================

fun TripEvent.toEntity(): TripEventEntity {
    return when (this) {
        is NavigationRequested ->
            baseEntity(this, TripEventType.NAVIGATION_REQUESTED)
        is TripStopped ->
            baseEntity(this, TripEventType.TRIP_STOPPED)
        is TripCreated ->
            baseEntity(this, TripEventType.TRIP_CREATED)
        is TripStarted ->
            baseEntity(this, TripEventType.TRIP_STARTED)
        is TripPaused ->
            baseEntity(this, TripEventType.TRIP_PAUSED)
        is TripResumed ->
            baseEntity(this, TripEventType.TRIP_RESUMED)
        is TripCompleted ->
            baseEntity(this, TripEventType.TRIP_COMPLETED)
        is DrivingDetected ->
            baseEntity(this, TripEventType.DRIVING_DETECTED).copy(
                floatValue = speedMps
            )
        is IdleDetected ->
            baseEntity(this, TripEventType.IDLE_DETECTED).copy(
                longValue = durationMs
            )
        is ParkedDetected ->
            baseEntity(this, TripEventType.PARKED_DETECTED)
        is NavigationStarted ->
            baseEntity(this, TripEventType.NAVIGATION_STARTED).copy(
                textValue = destinationName
            )
        is NavigationFailed ->
            baseEntity(this, TripEventType.NAVIGATION_FAILED).copy(
                textValue = "$destinationName|$reason"
            )
        is DestinationArrived ->
            baseEntity(this, TripEventType.DESTINATION_ARRIVED).copy(
                textValue = destinationName
            )
        is UserMessage ->
            baseEntity(this, TripEventType.USER_MESSAGE).copy(
                textValue = text
            )
        is AiMessage ->
            baseEntity(this, TripEventType.AI_MESSAGE).copy(
                textValue = text
            )
        is VoiceNote ->
            baseEntity(this, TripEventType.VOICE_TRANSCRIPT).copy(
                textValue = transcript
            )
        is Warning ->
            baseEntity(this, TripEventType.WARNING).copy(
                textValue = message
            )

        is Error ->
            baseEntity(this, TripEventType.ERROR).copy(
                textValue = message
            )

        is StateTransitionAccepted ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.STATE_TRANSITION_ACCEPTED,
                timestamp = timestamp
            )

        is StateTransitionRejected ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.STATE_TRANSITION_REJECTED,
                timestamp = timestamp,
                textValue = reason
            )

        is FoodStop ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.FOOD_STOP,
                timestamp = timestamp,
                textValue = locationName
            )
        is FuelStop ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.FUEL_STOP,
                timestamp = timestamp,
                textValue = locationName
            )
        is RestStop ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.REST_STOP,
                timestamp = timestamp,
                textValue = locationName
            )
        is ScenicStop ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.SCENIC_STOP,
                timestamp = timestamp,
                textValue = locationName
            )
        is UserNote ->
            baseEntity(this, TripEventType.USER_NOTE).copy(
                textValue = text
            )
        is StopSuggestion ->
            baseEntity(this, TripEventType.SUGGESTED_STOP).copy(
                textValue = locationName
            )

        is WaypointArrived ->
            baseEntity(this, TripEventType.WAYPOINT_ARRIVED).copy(
                longValue = waypointId,
                textValue = waypointName
            )
        is WaypointLeft ->
            baseEntity(this, TripEventType.WAYPOINT_LEFT).copy(
                longValue = waypointId,
                textValue = waypointName
            )
        is WaypointSkipped ->
            baseEntity(this, TripEventType.WAYPOINT_SKIPPED).copy(
                longValue = waypointId,
                textValue = "$waypointName|$reason"
            )
        is NavigationReplaned ->
            baseEntity(this, TripEventType.NAVIGATION_REPLANED).copy(
                textValue = reason
            )
    }
}

// helper
private fun baseEntity(
    event: TripEvent,
    type: TripEventType
): TripEventEntity {
    return TripEventEntity(
        id = 0,
        tripId = event.tripId,
        type = type,
        timestamp = event.timestamp
    )
}

// ============================================================
// ENTITY -> DOMAIN
// ============================================================

fun TripEventEntity.toDomain(): TripEvent {
    return when (type) {

        TripEventType.TRIP_CREATED ->
            TripCreated(timestamp, tripId)

        TripEventType.TRIP_STARTED ->
            TripStarted(timestamp, tripId)

        TripEventType.TRIP_PAUSED ->
            TripPaused(timestamp, tripId)

        TripEventType.TRIP_RESUMED ->
            TripResumed(timestamp, tripId)

        TripEventType.TRIP_COMPLETED ->
            TripCompleted(timestamp, tripId)

        TripEventType.DRIVING_DETECTED ->
            DrivingDetected(timestamp, tripId, floatValue ?: 0f)

        TripEventType.IDLE_DETECTED ->
            IdleDetected(timestamp, tripId, longValue ?: 0L)

        TripEventType.PARKED_DETECTED ->
            ParkedDetected(timestamp, tripId)

        TripEventType.NAVIGATION_STARTED ->
            NavigationStarted(timestamp, tripId, textValue.orEmpty())

        TripEventType.NAVIGATION_FAILED -> {
            val parts = textValue?.split("|") ?: listOf("", "")
            NavigationFailed(
                timestamp,
                tripId,
                parts.getOrElse(0) { "" },
                parts.getOrElse(1) { "" }
            )
        }
        TripEventType.DESTINATION_ARRIVED ->
            DestinationArrived(timestamp, tripId, textValue.orEmpty())

        TripEventType.USER_MESSAGE ->
            UserMessage(timestamp, tripId, textValue.orEmpty())

        TripEventType.AI_MESSAGE ->
            AiMessage(timestamp, tripId, textValue.orEmpty())

        TripEventType.WARNING ->
            Warning(timestamp, tripId, textValue.orEmpty())

        TripEventType.ERROR ->
            Error(timestamp, tripId, textValue.orEmpty())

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
                reason = textValue.orEmpty()
            )

        TripEventType.TRIP_STOPPED ->
            TripStopped(timestamp, tripId)

        TripEventType.VOICE_TRANSCRIPT ->
            VoiceNote(
                timestamp,
                tripId,
                textValue.orEmpty()
            )
        TripEventType.NAVIGATION_REQUESTED ->
            NavigationRequested(timestamp, tripId, textValue.orEmpty())
        TripEventType.FOOD_STOP ->
            FoodStop(timestamp, tripId, textValue.orEmpty())
        TripEventType.FUEL_STOP ->
            FuelStop(timestamp, tripId, textValue.orEmpty())
        TripEventType.REST_STOP ->
            RestStop(timestamp, tripId, textValue.orEmpty())
        TripEventType.SCENIC_STOP ->
            ScenicStop(timestamp, tripId, textValue.orEmpty())
        TripEventType.USER_NOTE ->
            UserNote(timestamp, tripId, textValue.orEmpty())
        TripEventType.SUGGESTED_STOP ->
            StopSuggestion(timestamp, tripId, textValue.orEmpty())

        TripEventType.WAYPOINT_ARRIVED ->
            WaypointArrived(
                timestamp = timestamp,
                tripId = tripId,
                waypointId = longValue ?: 0L,
                waypointName = textValue
            )
        TripEventType.WAYPOINT_LEFT ->
            WaypointLeft(
                timestamp = timestamp,
                tripId = tripId,
                waypointId = longValue ?: 0L,
                waypointName = textValue
            )
        TripEventType.WAYPOINT_SKIPPED -> {
            val parts = textValue?.split("|") ?: listOf("", "")
            WaypointSkipped(
                timestamp = timestamp,
                tripId = tripId,
                waypointId = longValue ?: 0L,
                waypointName = parts.getOrElse(0) { "" },
                reason = parts.getOrElse(1) { "" }
            )
        }
        TripEventType.NAVIGATION_REPLANED ->
            NavigationReplaned(
                timestamp = timestamp,
                tripId = tripId,
                reason = textValue
            )
    }
}
