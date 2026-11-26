package com.example.travelcopilot.core.trip.pipeline

import android.location.Location
import com.example.travelcopilot.core.location.GpsSmoother
import com.example.travelcopilot.core.trip.brain.NavigationBrain
import com.example.travelcopilot.core.trip.brain.RouteAssessment
import com.example.travelcopilot.core.trip.tracking.NavigationReplanManager
import com.example.travelcopilot.core.trip.tracking.SuggestedStopProcessor
import com.example.travelcopilot.core.trip.tracking.WaypointEvent
import com.example.travelcopilot.core.trip.tracking.WaypointTrackingEngine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripEventPipeline @Inject constructor(
    private val gpsSmoother: GpsSmoother,
    private val waypointEngine: WaypointTrackingEngine,
    private val navigationBrain: NavigationBrain,
    private val replanManager: NavigationReplanManager,
    private val suggestedStopProcessor: SuggestedStopProcessor
) {

    suspend fun process(location: Location): List<Any> {

        val events = mutableListOf<Any>()

        val smoothed = gpsSmoother.smooth(location)

        // =========================================================
        // 1. GPS ACCEPTANCE FILTER
        // =========================================================

        if (!navigationBrain.shouldAcceptLocation(smoothed)) {
            return emptyList()
        }


        // =========================================================
        // 2. WAYPOINT EVENT DETECTION
        // =========================================================

        waypointEngine
            .onLocationUpdate(smoothed)
            ?.let { event ->

                val waypointId = when (event) {

                    is WaypointEvent.Arrived ->
                        event.waypoint.id

                    is WaypointEvent.Left ->
                        event.waypoint.id

                    is WaypointEvent.Skipped ->
                        event.waypoint.id
                }

                if (navigationBrain.markWaypointUsed(waypointId)) {
                    events += event
                }
            }


        // =========================================================
        // 3. REPLAN DECISION
        // =========================================================
        //
        // Google Maps owns route calculation.
        // TravelCopilot does not calculate off-route state.
        //
        // Future:
        // Navigation callbacks may provide route status.
        //

        val shouldReplan = navigationBrain.shouldReplan(
            assessment = RouteAssessment.ON_ROUTE,
            isNearManeuver = false
        )

        if (shouldReplan) {

            replanManager.replan(smoothed)

            navigationBrain.lockRoute()
        }


        // =========================================================
        // 4. SUGGESTED STOPS
        // =========================================================

        suggestedStopProcessor.processLocation(smoothed)


        return events
    }
}