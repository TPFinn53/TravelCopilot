package com.example.travelcopilot.core.trip.brain

import android.location.Location
import com.example.travelcopilot.domain.state.RouteState
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class NavigationBrain @Inject constructor(
    private val routeIntelligence: RouteIntelligence
) {

    companion object {
        private const val REPLAN_COOLDOWN_MS = 45_000L
    }

    private var lastReplanTime = 0L
    private var routeLockedUntil = 0L

    private val visitedWaypointIds = mutableSetOf<Long>()


    /**
     * Returns true only the first time this waypoint is encountered.
     */
    fun markWaypointUsed(
        waypointId: Long
    ): Boolean =
        visitedWaypointIds.add(waypointId)



    /**
     * Reset runtime navigation state.
     */
    fun reset() {

        visitedWaypointIds.clear()
        lastReplanTime = 0L
        routeLockedUntil = 0L
    }



    /**
     * GPS acceptance gate.
     *
     * Future:
     * - accuracy threshold
     * - jitter detection
     * - stale location rejection
     */
    fun shouldAcceptLocation(
        location: Location
    ): Boolean {

        return true
    }



    /**
     * Route assessment delegated to RouteIntelligence.
     *
     * NavigationBrain does not analyze routes.
     * It only decides whether action is allowed.
     */
    fun assessRoute(
        location: Location,
        routeState: RouteState
    ): RouteAssessment {

        return routeIntelligence.assessRoute(
            location,
            routeState
        )
    }



    /**
     * Convenience overload.
     *
     * Temporary until TripEventPipeline provides RouteState.
     */
    fun shouldReplan(
        isNearManeuver: Boolean
    ): Boolean {

        return shouldReplan(
            assessment = RouteAssessment.ON_ROUTE,
            isNearManeuver = isNearManeuver
        )
    }



    fun shouldReplan(
        assessment: RouteAssessment,
        isNearManeuver: Boolean
    ): Boolean {

        val now = System.currentTimeMillis()


        if (now < routeLockedUntil) {
            return false
        }


        if (isNearManeuver) {
            return false
        }


        return when (assessment) {

            RouteAssessment.ON_ROUTE,
            RouteAssessment.DRIFTING,
            RouteAssessment.DRIFT_DETECTED -> false


            RouteAssessment.OFF_ROUTE -> {

                if (now - lastReplanTime <
                    REPLAN_COOLDOWN_MS
                ) {
                    false
                } else {

                    lastReplanTime = now
                    true
                }
            }
        }
    }



    fun lockRoute(
        durationMs: Long = 20_000L
    ) {

        routeLockedUntil =
            System.currentTimeMillis() + durationMs
    }



    fun isRouteLocked(): Boolean {

        return System.currentTimeMillis() <
                routeLockedUntil
    }
}