package com.example.travelcopilot.core.trip.tracking

import android.location.Location
import com.example.travelcopilot.core.trip.pipeline.ReplanGate
import com.example.travelcopilot.domain.navigation.INavigationCoordinator
import com.example.travelcopilot.domain.repository.ITripRepository
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class NavigationReplanManager @Inject constructor(
    private val sliceBuilder: WaypointSliceBuilder,
    private val navigationCoordinator: INavigationCoordinator,
    private val tripRepository: ITripRepository,
    private val replanGate: ReplanGate
) {


    /**
     * Deterministic replan entry point.
     *
     * Responsibilities:
     * - decide if Google Maps should be relaunched
     * - rebuild waypoint context
     * - hand navigation execution to Google Maps
     *
     * Does NOT:
     * - calculate routes
     * - provide turn-by-turn navigation
     * - render maps
     */
    suspend fun replan(
        currentLocation: Location
    ) {


        // -----------------------------------------------------
        // 1. GATE CHECK
        // -----------------------------------------------------

        if (!replanGate.shouldReplan(
                currentLocation.latitude,
                currentLocation.longitude
            )
        ) {
            return
        }



        // -----------------------------------------------------
        // 2. LOAD ACTIVE TRIP
        // -----------------------------------------------------

        val trip =
            tripRepository.getActiveTrip()
                ?: return


        val destination =
            trip.destination
                ?: return



        // -----------------------------------------------------
        // 3. BUILD WAYPOINT SLICE
        // -----------------------------------------------------

        val slice =
            sliceBuilder.buildSlice(
                currentLocation = currentLocation,
                waypoints = trip.waypoints,
                destination = destination
            )


        if (slice.isEmpty()) {
            return
        }



        // -----------------------------------------------------
        // 4. GOOGLE MAPS HANDOFF ONLY
        // -----------------------------------------------------

        val destinationLatitude =
            destination.latitude
                ?: return


        val destinationLongitude =
            destination.longitude
                ?: return



        navigationCoordinator.navigateTo(
            latitude = destinationLatitude,
            longitude = destinationLongitude,
            label =
                destination.name.ifBlank {
                    destination.query
                }
        )


        /*
         * IMPORTANT:
         *
         * slice is not passed into a routing engine.
         *
         * TravelCopilot owns:
         * - waypoint planning
         * - destination selection
         * - Google Maps launch
         *
         * Google Maps owns:
         * - route calculation
         * - navigation execution
         */
    }
}