package com.example.travelcopilot.data.local.mapper

import com.example.travelcopilot.data.local.entity.TripEventEntity
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.event.TripEvent.*
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.domain.state.TripStateKey

// ============================================================
// DOMAIN -> ENTITY
// ============================================================

fun TripEvent.toEntity(): TripEventEntity {

    return when (this) {

        is TripEvent.TripCreated ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.TRIP_CREATED,
                timestamp = timestamp
            )

        is TripEvent.TripStarted ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.TRIP_STARTED,
                timestamp = timestamp
            )

        is TripEvent.TripStopped ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.TRIP_STOPPED,
                timestamp = timestamp
            )

        is TripEvent.TripCompleted ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.TRIP_COMPLETED,
                timestamp = timestamp
            )

        is TripEvent.DrivingDetected ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.DRIVING_DETECTED,
                timestamp = timestamp,
                floatValue = speedMps
            )

        is TripEvent.IdleDetected ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.IDLE_DETECTED,
                timestamp = timestamp,
                longValue = durationMs
            )

        is TripEvent.Parked ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.PARKED,
                timestamp = timestamp
            )

        is TripEvent.NavigationStarted ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.NAVIGATION_STARTED,
                timestamp = timestamp,
                textValue = destinationName
            )

        is TripEvent.DestinationArrived ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.DESTINATION_ARRIVED,
                timestamp = timestamp,
                textValue = destinationName
            )

        is TripEvent.UserMessage ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.USER_MESSAGE,
                timestamp = timestamp,
                textValue = text
            )

        is TripEvent.AiMessage ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.AI_MESSAGE,
                timestamp = timestamp,
                textValue = text
            )

        is TripEvent.Warning ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.WARNING,
                timestamp = timestamp,
                textValue = message
            )

        is TripEvent.Error ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.ERROR,
                timestamp = timestamp,
                textValue = message
            )

        is TripEvent.StateTransitionAccepted ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.STATE_TRANSITION_ACCEPTED,
                timestamp = timestamp,
                fromState = from.toKey(),
                toState = to.toKey(),
                eventType = eventType
            )

        is TripEvent.StateTransitionRejected ->
            TripEventEntity(
                id = 0,
                tripId = tripId,
                type = TripEventType.STATE_TRANSITION_REJECTED,
                timestamp = timestamp,
                fromState = from.toKey(),
                eventType = eventType,
                textValue = reason
            )

        is TripEvent.FoodStop,
        is TripEvent.FuelStop,
        is TripEvent.RestStop,
        is TripEvent.ScenicStop,
        is TripEvent.UserNote,
        is TripEvent.VoiceNote,
        is TripEvent.PhotoCaptured,
        is TripEvent.OffRouteDetected,
        is TripEvent.TripStopEvent ->
            throw IllegalStateException("Event not implemented in mapper yet: $this")
    }
}

// ============================================================
// ENTITY -> DOMAIN
// ============================================================
fun TripEventEntity.toDomain(): TripEvent {

    return when (type) {

        TripEventType.TRIP_CREATED ->
            TripEvent.TripCreated(timestamp, tripId)

        TripEventType.TRIP_STARTED ->
            TripEvent.TripStarted(timestamp, tripId)

        TripEventType.TRIP_STOPPED ->
            TripEvent.TripStopped(timestamp, tripId)

        TripEventType.TRIP_COMPLETED ->
            TripEvent.TripCompleted(timestamp, tripId)

        TripEventType.DRIVING_DETECTED ->
            TripEvent.DrivingDetected(timestamp, tripId, floatValue ?: 0f)

        TripEventType.IDLE_DETECTED ->
            TripEvent.IdleDetected(timestamp, tripId, longValue ?: 0L)

        TripEventType.PARKED ->
            TripEvent.Parked(timestamp, tripId)

        TripEventType.NAVIGATION_STARTED ->
            TripEvent.NavigationStarted(timestamp, tripId, textValue.orEmpty())

        TripEventType.DESTINATION_ARRIVED ->
            TripEvent.DestinationArrived(timestamp, tripId, textValue.orEmpty())

        TripEventType.USER_MESSAGE ->
            TripEvent.UserMessage(timestamp, tripId, textValue.orEmpty())

        TripEventType.AI_MESSAGE ->
            TripEvent.AiMessage(timestamp, tripId, textValue.orEmpty())

        TripEventType.WARNING ->
            TripEvent.Warning(timestamp, tripId, textValue.orEmpty())

        TripEventType.ERROR ->
            TripEvent.Error(timestamp, tripId, textValue.orEmpty())

        TripEventType.STATE_TRANSITION_ACCEPTED ->
            TripEvent.StateTransitionAccepted(
                timestamp,
                tripId,
                fromState?.toTripState() ?: TripState.Error,
                toState?.toTripState() ?: TripState.Error,
                eventType ?: TripEventType.ERROR
            )

        TripEventType.STATE_TRANSITION_REJECTED ->
            TripEvent.StateTransitionRejected(
                timestamp,
                tripId,
                fromState?.toTripState() ?: TripState.Error,
                eventType ?: TripEventType.ERROR,
                reason = textValue.orEmpty()
            )

        TripEventType.FUEL_STOP ->
            throw IllegalStateException("Not implemented")

        TripEventType.REST_STOP ->
            throw IllegalStateException("Not implemented")

        TripEventType.SCENIC_STOP ->
            throw IllegalStateException("Not implemented")

        TripEventType.FOOD_STOP ->
            throw IllegalStateException("Not implemented")

        TripEventType.USER_NOTE ->
            throw IllegalStateException("Not implemented")

        TripEventType.VOICE_NOTE ->
            throw IllegalStateException("Not implemented")

        TripEventType.PHOTO_CAPTURED ->
            throw IllegalStateException("Not implemented")
    }
}