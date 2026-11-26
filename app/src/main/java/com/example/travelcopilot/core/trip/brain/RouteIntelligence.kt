package com.example.travelcopilot.core.trip.brain

import android.location.Location
import com.example.travelcopilot.domain.state.RouteState
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class RouteIntelligence @Inject constructor() {


    /**
     * Determines current route condition.
     *
     * IMPORTANT:
     * This does NOT:
     * - calculate routes
     * - reroute
     * - use Google Maps APIs
     * - calculate ETA
     *
     * It only evaluates available trip state.
     */
    fun assessRoute(
        location: Location,
        routeState: RouteState
    ): RouteAssessment {


        /*
         * No active route available.
         *
         * TravelCopilot is a planning assistant.
         * Google Maps owns navigation execution.
         */
        if (routeState.activeRoute == null) {
            return RouteAssessment.ON_ROUTE
        }


        /*
         * Current implementation intentionally conservative.
         *
         * Future:
         * - compare persisted route checkpoints
         * - evaluate waypoint progress
         * - consume Google Maps lifecycle events
         *
         * WITHOUT implementing navigation.
         */
        return RouteAssessment.ON_ROUTE
    }
}