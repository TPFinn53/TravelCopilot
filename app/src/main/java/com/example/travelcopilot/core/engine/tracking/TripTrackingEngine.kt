package com.example.travelcopilot.core.engine.tracking

import android.location.Location
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.model.TripSnapshot
import com.example.travelcopilot.domain.state.TripState
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripTrackingEngine @Inject constructor() :
    ITripTrackingStateProvider {

    companion object {

        private const val MOVING_SPEED_MPS = 4.5f

        private const val IDLE_THRESHOLD_MS = 60_000L
        private const val PAUSE_THRESHOLD_MS = 300_000L

        private const val MIN_DISTANCE_METERS = 3.0
        private const val MAX_ACCURACY_METERS = 80f

        private const val SNAPSHOT_INTERVAL_MS = 300_000L
    }

    // ----------------------------------------------------
    // Tracking State Provider Contract
    // ----------------------------------------------------

    private var currentLatitude = 0.0
    private var currentLongitude = 0.0

    override fun latitude(): Double =
        currentLatitude

    override fun longitude(): Double =
        currentLongitude

    override fun totalDistanceMeters(): Double =
        totalDistanceMeters

    // ----------------------------------------------------
    // Internal Tracking State
    // ----------------------------------------------------

    private var state: TripState = TripState.Idle

    private var lastLocation: Location? = null

    private var idleStartTimestamp: Long? = null
    private var lastMovingTimestamp: Long = 0L

    private var totalDistanceMeters: Double = 0.0

    private var lastSnapshotTimestamp: Long = 0L

    // ----------------------------------------------------
    // Public Accessors
    // ----------------------------------------------------

    fun currentState(): TripState =
        state

    // ----------------------------------------------------
    // Main Reducer Entry Point
    // ----------------------------------------------------

    fun processLocation(
        tripId: Long,
        location: Location
    ): TripEvent? {

        updateTrackingState(location)

        return reduce(
            tripId = tripId,
            location = location
        )
    }

    // ----------------------------------------------------
    // GPS State Updates
    // ----------------------------------------------------

    private fun updateTrackingState(
        location: Location
    ) {

        currentLatitude = location.latitude
        currentLongitude = location.longitude

        if (location.accuracy <= MAX_ACCURACY_METERS) {

            lastLocation?.let { previous ->

                val distance =
                    previous.distanceTo(location).toDouble()

                if (distance >= MIN_DISTANCE_METERS) {
                    totalDistanceMeters += distance
                }
            }
        }

        lastLocation = location
    }

    // ----------------------------------------------------
    // Deterministic State Reduction
    // ----------------------------------------------------

    private fun reduce(
        tripId: Long,
        location: Location
    ): TripEvent? {

        val timestamp = location.time
        val speed = location.speed

        if (speed >= MOVING_SPEED_MPS) {

            idleStartTimestamp = null
            lastMovingTimestamp = timestamp

            return when (state) {

                TripState.Idle -> {

                    state = TripState.Active

                    TripEvent.DrivingDetected(
                        timestamp = timestamp,
                        tripId = tripId,
                        speedMps = speed
                    )
                }

                TripState.Paused -> {

                    state = TripState.Active

                    TripEvent.TripStarted(
                        timestamp = timestamp,
                        tripId = tripId
                    )
                }

                else -> null
            }
        }

        val idleStart =
            idleStartTimestamp ?: timestamp.also {
                idleStartTimestamp = it
            }

        val idleDuration =
            timestamp - idleStart

        if (
            idleDuration >= PAUSE_THRESHOLD_MS &&
            state == TripState.Active
        ) {

            state = TripState.Paused

            return TripEvent.TripStopped(
                timestamp = timestamp,
                tripId = tripId
            )
        }

        if (
            idleDuration >= IDLE_THRESHOLD_MS &&
            state == TripState.Active
        ) {

            return TripEvent.IdleDetected(
                timestamp = timestamp,
                tripId = tripId,
                durationMs = idleDuration
            )
        }

        return null
    }

    // ----------------------------------------------------
    // Snapshot Support
    // ----------------------------------------------------

    fun buildSnapshot(
        tripId: Long,
        location: Location
    ): TripSnapshot? {

        val now = location.time

        if (
            now - lastSnapshotTimestamp <
            SNAPSHOT_INTERVAL_MS
        ) {
            return null
        }

        lastSnapshotTimestamp = now

        return TripSnapshot(
            tripId = tripId,
            state = state,
            latitude = currentLatitude,
            longitude = currentLongitude,
            totalDistanceMeters = totalDistanceMeters,
            timestamp = now
        )
    }

    // ----------------------------------------------------
    // Session Reset
    // ----------------------------------------------------

    fun reset() {

        state = TripState.Idle

        currentLatitude = 0.0
        currentLongitude = 0.0

        lastLocation = null

        idleStartTimestamp = null
        lastMovingTimestamp = 0L

        totalDistanceMeters = 0.0

        lastSnapshotTimestamp = 0L
    }
}