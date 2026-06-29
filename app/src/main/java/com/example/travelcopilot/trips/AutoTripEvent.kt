package com.example.travelcopilot.trips

/**
 * Core event contract emitted by AutoEventDetectionEngine.
 * Represents real-world driving state changes derived from GPS data.
 */
sealed class AutoTripEvent {

    /**
     * Trip has started (first meaningful movement detected).
     */
    data class TripStarted(
        val timestamp: Long
    ) : AutoTripEvent()

    /**
     * Vehicle is actively moving.
     */
    data class MovementStarted(
        val timestamp: Long
    ) : AutoTripEvent()

    /**
     * Vehicle has stopped for a period of time.
     */
    data class StopDetected(
        val timestamp: Long,
        val durationMs: Long
    ) : AutoTripEvent()

    /**
     * Vehicle is idle (no meaningful movement for a while).
     */
    data class IdleDetected(
        val timestamp: Long
    ) : AutoTripEvent()

    /**
     * Trip has ended due to extended inactivity or system rule.
     */
    data class TripEnded(
        val timestamp: Long
    ) : AutoTripEvent()
}