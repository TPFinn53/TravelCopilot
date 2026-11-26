package com.example.travelcopilot.core.trip.pipeline

import android.location.Location

class RouteLockManager {

    private var lastReplanTime = 0L
    private var lastReplanLat = 0.0
    private var lastReplanLon = 0.0

    companion object {
        private const val MIN_DISTANCE_METERS = 120f
        private const val MIN_TIME_MS = 45_000L
    }

    fun shouldAllowReplan(
        lat: Double,
        lon: Double,
        isNearManeuver: Boolean = false
    ): Boolean {

        if (isNearManeuver) return false

        val now = System.currentTimeMillis()

        val distance = FloatArray(1)

        Location.distanceBetween(
            lastReplanLat,
            lastReplanLon,
            lat,
            lon,
            distance
        )

        val movedEnough = distance[0] > MIN_DISTANCE_METERS
        val timeOk = (now - lastReplanTime) > MIN_TIME_MS

        return movedEnough && timeOk
    }

    fun markReplanAttempt(lat: Double, lon: Double) {
        lastReplanTime = System.currentTimeMillis()
        lastReplanLat = lat
        lastReplanLon = lon
    }

    fun reset() {
        lastReplanTime = 0L
        lastReplanLat = 0.0
        lastReplanLon = 0.0
    }
}