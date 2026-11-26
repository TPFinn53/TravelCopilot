package com.example.travelcopilot.core.trip.tracking

import android.location.Location
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SuggestedStopProcessor @Inject constructor() {

    private var lastProcessedTime = 0L

    fun processLocation(location: Location) {

        val now = System.currentTimeMillis()

        // throttle processing (avoid AI spam)
        if (now - lastProcessedTime < 5 * 60 * 1000L) return

        lastProcessedTime = now

        // TODO:
        // - analyze POIs
        // - detect rest/fuel/scenic opportunities
        // - emit suggestion event OR store in repository

        // Example placeholder logic:
        if (location.speed < 1.0f) {
            // idle detection candidate
        }
    }
}