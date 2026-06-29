package com.example.travelcopilot.core.trip

import com.example.travelcopilot.domain.event.TripEvent

object TripEventBuilder {

    // =========================================================
    // Trip lifecycle
    // =========================================================

    fun created(
        tripId: Long,
        timestamp: Long
    ): TripEvent.TripCreated {
        return TripEvent.TripCreated(
            tripId = tripId,
            timestamp = timestamp
        )
    }

    fun started(
        tripId: Long,
        timestamp: Long
    ): TripEvent.TripStarted {
        return TripEvent.TripStarted(
            tripId = tripId,
            timestamp = timestamp
        )
    }

    fun stopped(
        tripId: Long,
        timestamp: Long
    ): TripEvent.TripStopped {
        return TripEvent.TripStopped(
            tripId = tripId,
            timestamp = timestamp
        )
    }

    fun completed(
        tripId: Long,
        timestamp: Long
    ): TripEvent.TripCompleted {
        return TripEvent.TripCompleted(
            tripId = tripId,
            timestamp = timestamp
        )
    }

    // =========================================================
    // Movement
    // =========================================================

    fun drivingDetected(
        tripId: Long,
        timestamp: Long,
        speedMps: Float
    ): TripEvent.DrivingDetected {
        return TripEvent.DrivingDetected(
            tripId = tripId,
            timestamp = timestamp,
            speedMps = speedMps
        )
    }

    fun idleDetected(
        tripId: Long,
        timestamp: Long,
        durationMs: Long
    ): TripEvent.IdleDetected {
        return TripEvent.IdleDetected(
            tripId = tripId,
            timestamp = timestamp,
            durationMs = durationMs
        )
    }

    fun parked(
        tripId: Long,
        timestamp: Long
    ): TripEvent.ParkedDetected {
        return TripEvent.ParkedDetected(
            tripId = tripId,
            timestamp = timestamp
        )
    }

    // =========================================================
    // Navigation
    // =========================================================

    fun navigationStarted(
        tripId: Long,
        timestamp: Long,
        destinationName: String?
    ): TripEvent.NavigationStarted {
        return TripEvent.NavigationStarted(
            tripId = tripId,
            timestamp = timestamp,
            destinationName = destinationName
        )
    }

    fun destinationArrived(
        tripId: Long,
        timestamp: Long,
        destinationName: String?
    ): TripEvent.DestinationArrived {
        return TripEvent.DestinationArrived(
            tripId = tripId,
            timestamp = timestamp,
            destinationName = destinationName
        )
    }

    // =========================================================
    // Stops
    // =========================================================

    fun fuelStop(
        tripId: Long,
        timestamp: Long,
        locationName: String?
    ): TripEvent.FuelStop {
        return TripEvent.FuelStop(
            tripId = tripId,
            timestamp = timestamp,
            locationName = locationName
        )
    }

    fun restStop(
        tripId: Long,
        timestamp: Long,
        locationName: String?
    ): TripEvent.RestStop {
        return TripEvent.RestStop(
            tripId = tripId,
            timestamp = timestamp,
            locationName = locationName
        )
    }

    fun scenicStop(
        tripId: Long,
        timestamp: Long,
        locationName: String?
    ): TripEvent.ScenicStop {
        return TripEvent.ScenicStop(
            tripId = tripId,
            timestamp = timestamp,
            locationName = locationName
        )
    }

    fun foodStop(
        tripId: Long,
        timestamp: Long,
        locationName: String?
    ): TripEvent.FoodStop {
        return TripEvent.FoodStop(
            tripId = tripId,
            timestamp = timestamp,
            locationName = locationName
        )
    }

    // =========================================================
    // Notes & media
    // =========================================================

    fun userNote(
        tripId: Long,
        timestamp: Long,
        text: String
    ): TripEvent.UserNote {
        return TripEvent.UserNote(
            tripId = tripId,
            timestamp = timestamp,
            text = text
        )
    }

    fun voiceNote(
        tripId: Long,
        timestamp: Long,
        transcript: String
    ): TripEvent.VoiceNote {
        return TripEvent.VoiceNote(
            tripId = tripId,
            timestamp = timestamp,
            transcript = transcript
        )
    }
    // =========================================================
    // Chat
    // =========================================================

    fun userMessage(
        tripId: Long,
        timestamp: Long,
        text: String
    ): TripEvent.UserMessage {
        return TripEvent.UserMessage(
            tripId = tripId,
            timestamp = timestamp,
            text = text
        )
    }

    fun aiMessage(
        tripId: Long,
        timestamp: Long,
        text: String
    ): TripEvent.AiMessage {
        return TripEvent.AiMessage(
            tripId = tripId,
            timestamp = timestamp,
            text = text
        )
    }

    // =========================================================
    // System
    // =========================================================

    fun warning(
        tripId: Long,
        timestamp: Long,
        message: String
    ): TripEvent.Warning {
        return TripEvent.Warning(
            tripId = tripId,
            timestamp = timestamp,
            message = message
        )
    }

    fun error(
        tripId: Long,
        timestamp: Long,
        message: String
    ): TripEvent.Error {
        return TripEvent.Error(
            tripId = tripId,
            timestamp = timestamp,
            message = message
        )
    }
}