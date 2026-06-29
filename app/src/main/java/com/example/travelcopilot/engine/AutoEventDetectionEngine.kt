package com.example.travelcopilot.engine

import com.example.travelcopilot.location.LocationSample
import com.example.travelcopilot.trips.AutoTripEvent
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlin.math.abs

class AutoEventDetectionEngine {

    // ------------------------------------------------------------
    // OUTPUT EVENT STREAM
    // ------------------------------------------------------------
    private val _events = MutableSharedFlow<AutoTripEvent>(extraBufferCapacity = 64)
    val events = _events.asSharedFlow()

    // ------------------------------------------------------------
    // INTERNAL STATE
    // ------------------------------------------------------------
    private var lastLocation: LocationSample? = null
    private var isTripActive = false
    private var lastMovementTime: Long = 0L

    // ------------------------------------------------------------
    // ENTRY POINT (called by GPS layer)
    // ------------------------------------------------------------
    suspend fun onLocationUpdate(location: LocationSample) {

        val previous = lastLocation
        lastLocation = location

        if (previous == null) return

        val speed = location.speedMps
        val now = location.timestamp

        val isMoving = speed > 1.5f
        val isStopped = speed < 0.5f

        // ------------------------------------------------------------
        // TRIP START DETECTION
        // ------------------------------------------------------------
        if (!isTripActive && isMoving) {
            isTripActive = true
            lastMovementTime = now

            _events.emit(AutoTripEvent.TripStarted(now))
            _events.emit(AutoTripEvent.MovementStarted(now))
        }

        // ------------------------------------------------------------
        // MOVEMENT TRACKING
        // ------------------------------------------------------------
        if (isTripActive && isMoving) {
            lastMovementTime = now
            _events.emit(AutoTripEvent.MovementStarted(now))
        }

        // ------------------------------------------------------------
        // STOP DETECTION
        // ------------------------------------------------------------
        if (isTripActive && isStopped) {
            _events.emit(
                AutoTripEvent.StopDetected(
                    timestamp = now,
                    durationMs = now - lastMovementTime
                )
            )
        }

        // ------------------------------------------------------------
        // IDLE DETECTION (simple timeout rule)
        // ------------------------------------------------------------
        val idleThreshold = 2 * 60 * 1000L // 2 minutes

        if (isTripActive && (now - lastMovementTime) > idleThreshold) {
            _events.emit(AutoTripEvent.IdleDetected(now))
        }

        // ------------------------------------------------------------
        // TRIP END DETECTION (extended inactivity)
        // ------------------------------------------------------------
        val tripEndThreshold = 10 * 60 * 1000L // 10 minutes

        if (isTripActive && (now - lastMovementTime) > tripEndThreshold) {
            isTripActive = false
            _events.emit(AutoTripEvent.TripEnded(now))
        }
    }
}