package com.example.travelcopilot.infra.location

import android.annotation.SuppressLint
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.*
import kotlinx.coroutines.flow.MutableSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationTracker @Inject constructor(

    private val fusedLocationClient: FusedLocationProviderClient

) : ILocationTracker {

    private var tracking = false

    override val locationStream = MutableSharedFlow<Location>(
        replay = 0,
        extraBufferCapacity = 64
    )

    private val callback = object : LocationCallback() {

        override fun onLocationResult(
            result: LocationResult
        ) {

            if (!tracking) return

            result.locations.forEach {

                locationStream.tryEmit(it)
            }
        }
    }

    @SuppressLint("MissingPermission")
    override fun startTracking() {

        if (tracking) return

        tracking = true

        val request = LocationRequest.Builder(

            Priority.PRIORITY_HIGH_ACCURACY,

            10_000L

        )
            .setMinUpdateDistanceMeters(15f)
            .setWaitForAccurateLocation(false)
            .build()

        fusedLocationClient.requestLocationUpdates(

            request,

            callback,

            Looper.getMainLooper()
        )
    }

    override fun stopTracking() {

        if (!tracking) return

        tracking = false

        fusedLocationClient.removeLocationUpdates(
            callback
        )
    }

    override fun isTracking(): Boolean {

        return tracking
    }
}