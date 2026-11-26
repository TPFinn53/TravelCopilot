package com.example.travelcopilot.core.trip.tracking

import android.location.Location
import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.navigation.ResolvedWaypoint
import com.example.travelcopilot.domain.repository.ITripRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WaypointTrackingEngine @Inject constructor(
    private val tripRepository: ITripRepository,
    private val resolver: WaypointResolver
) {


    private val mutex = Mutex()
    private val states =
        mutableMapOf<Long, WaypointLockState>()
    private var resolvedWaypoints:
            List<Pair<Waypoint, ResolvedWaypoint>> =
        emptyList()

    suspend fun initialize() {

        val trip = tripRepository
            .getActiveTrip()
            ?: return

        val resolved = mutableListOf<Pair<Waypoint, ResolvedWaypoint>>()

        for (waypoint in trip.waypoints) {

            val resolvedWaypoint = resolver.resolve(waypoint)

            if (resolvedWaypoint != null) {
                resolved.add(
                    Pair(
                        waypoint,
                        resolvedWaypoint
                    )
                )
            }
        }

        resolvedWaypoints = resolved

        states.clear()
    }
    suspend fun onLocationUpdate(
        location: Location
    ): WaypointEvent? =
        mutex.withLock {


            val now =
                System.currentTimeMillis()


            for ((waypoint, resolved) in resolvedWaypoints) {


                val distance =
                    distanceMeters(
                        location.latitude,
                        location.longitude,
                        resolved.latitude,
                        resolved.longitude
                    )


                val state =
                    states.getOrPut(
                        waypoint.id
                    ) {

                        WaypointLockState(
                            waypoint.id
                        )
                    }



                state.lastDistance =
                    distance



                if (
                    now < state.lockedUntil
                ) {
                    continue
                }



                if (
                    distance <= ARRIVAL_RADIUS_METERS
                ) {


                    if (
                        state.insideSince == null
                    ) {
                        state.insideSince = now
                    }


                    state.outsideSince = null



                    if (
                        now - state.insideSince!! >=
                        ENTER_STABILITY_MS &&
                        state.status != LockedStatus.ARRIVED
                    ) {


                        state.status =
                            LockedStatus.ARRIVED


                        state.lockedUntil =
                            now + COOLDOWN_MS


                        return WaypointEvent.Arrived(
                            waypoint
                        )
                    }


                } else {


                    if (
                        state.outsideSince == null
                    ) {
                        state.outsideSince = now
                    }


                    state.insideSince = null



                    if (
                        state.status ==
                        LockedStatus.ARRIVED &&
                        now - state.outsideSince!! >=
                        EXIT_STABILITY_MS
                    ) {


                        state.lockedUntil =
                            now + COOLDOWN_MS


                        return WaypointEvent.Left(
                            waypoint
                        )
                    }
                }
            }


            null
        }



    suspend fun reset() =
        mutex.withLock {

            states.clear()
            resolvedWaypoints =
                emptyList()
        }



    private data class WaypointLockState(
        val waypointId: Long,
        var lastDistance: Float = Float.MAX_VALUE,
        var insideSince: Long? = null,
        var outsideSince: Long? = null,
        var lockedUntil: Long = 0L,
        var status: LockedStatus =
            LockedStatus.UNSTABLE
    )


    private enum class LockedStatus {
        UNSTABLE,
        ARRIVED
    }



    private fun distanceMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Float {

        val result =
            FloatArray(1)


        Location.distanceBetween(
            lat1,
            lon1,
            lat2,
            lon2,
            result
        )


        return result[0]
    }



    companion object {

        private const val ARRIVAL_RADIUS_METERS = 50f

        private const val ENTER_STABILITY_MS = 8_000L

        private const val EXIT_STABILITY_MS = 12_000L

        private const val COOLDOWN_MS = 60_000L
    }
}