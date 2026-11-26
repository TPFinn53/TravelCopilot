package com.example.travelcopilot.core.trip.pipeline

import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class ReplanGate @Inject constructor() {

    private var lastReplanTime = 0L
    private var lastLat = 0.0
    private var lastLon = 0.0

    private var consecutiveBlocks = 0

    fun shouldReplan(lat: Double, lon: Double): Boolean {

        val now = System.currentTimeMillis()

        val movedEnough = distance(lastLat, lastLon, lat, lon) > 120f
        val timeOk = (now - lastReplanTime) > 45_000L

        val allowed = movedEnough && timeOk

        if (allowed) {
            lastReplanTime = now
            lastLat = lat
            lastLon = lon
            consecutiveBlocks = 0
            return true
        }

        consecutiveBlocks++
        return false
    }

    fun reset() {
        lastReplanTime = 0L
        lastLat = 0.0
        lastLon = 0.0
        consecutiveBlocks = 0
    }

    private fun distance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Float {
        val result = FloatArray(1)
        android.location.Location.distanceBetween(
            lat1, lon1, lat2, lon2, result
        )
        return result[0]
    }
}