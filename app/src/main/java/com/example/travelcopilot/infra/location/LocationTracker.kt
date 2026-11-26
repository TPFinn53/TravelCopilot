package com.example.travelcopilot.infra.location

import android.annotation.SuppressLint
import android.location.Location
import android.os.Looper
import android.util.Log
import com.example.travelcopilot.data.repository.SettingsRepository
import com.google.android.gms.location.*
import kotlinx.coroutines.flow.MutableSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationTracker @Inject constructor(
    private val fusedLocationClient: FusedLocationProviderClient,
    private val settingsRepository: SettingsRepository
) : ILocationTracker {

    private var tracking = false

    override val locationStream = MutableSharedFlow<Location>(
        replay = 1,
        extraBufferCapacity = 64
    )

    private val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            Log.i("TripFlow", "Hardware | Tracker: onLocationResult received. tracking=$tracking, count=${result.locations.size}")
            if (!tracking) return
            result.locations.forEach {
                Log.i("TripFlow", "Hardware | Sensor: FusedLocationProvider emitted location: ${it.latitude}, ${it.longitude}")
                val emitted = locationStream.tryEmit(it)
                if (!emitted) {
                    Log.w("TripFlow", "Hardware | Tracker: locationStream buffer full, dropped point!")
                }
            }
        }
        
        override fun onLocationAvailability(availability: LocationAvailability) {
            Log.i("TripFlow", "Hardware | Tracker: Location availability changed: isLocationAvailable=${availability.isLocationAvailable}")
        }
    }

    @SuppressLint("MissingPermission")
    override fun startTracking() {
        Log.i("TripFlow", "Hardware | Tracker: startTracking() called. current state tracking=$tracking")
        if (tracking) return
        tracking = true

        val settings = settingsRepository.getCurrentSettings()

        val request = LocationRequest.Builder(
            settings.locationAccuracyPriority,
            settings.gpsPollingIntervalSeconds * 1000L
        )
            .setMinUpdateDistanceMeters(settings.minUpdateDistanceMeters)
            .setWaitForAccurateLocation(false)
            .build()

        Log.i("TripFlow", "Hardware | Tracker: Requesting location updates (Interval: ${settings.gpsPollingIntervalSeconds}s, MinDist: ${settings.minUpdateDistanceMeters}m)")
        fusedLocationClient.requestLocationUpdates(
            request,
            callback,
            Looper.getMainLooper()
        ).addOnSuccessListener {
            Log.i("TripFlow", "Hardware | Tracker: FusedLocationProvider successfully subscribed")
        }.addOnFailureListener { e ->
            Log.e("TripFlow", "Hardware | Tracker: Failed to subscribe to location updates", e)
            tracking = false
        }
    }

    override fun stopTracking() {
        Log.i("TripFlow", "Hardware | Tracker: stopTracking() called. tracking=$tracking")
        if (!tracking) return
        tracking = false
        fusedLocationClient.removeLocationUpdates(callback)
    }

    override fun isTracking(): Boolean = tracking
}
