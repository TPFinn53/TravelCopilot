package com.example.travelcopilot.infra.location

import android.location.Location
import com.example.travelcopilot.data.repository.LocationRepository
import com.example.travelcopilot.domain.model.TripLocation
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripLocationRecorder @Inject constructor(
    private val locationTracker: ILocationTracker,
    private val locationRepository: LocationRepository
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var recordingJob: Job? = null
    private var activeTripId: Long? = null

    // -----------------------------------------------------
    // INTERNAL STREAM (typed, stable, broadcast-safe)
    // -----------------------------------------------------
    private val _locationStream = MutableSharedFlow<Location>(
        replay = 0,
        extraBufferCapacity = 64
    )

    val locationStream: Flow<Location> = _locationStream.asSharedFlow()

    // =========================================================
    // START RECORDING
    // =========================================================

    fun startRecording(tripId: Long) {

        if (recordingJob != null && activeTripId == tripId) return

        stopRecording()

        activeTripId = tripId

        locationTracker.startTracking()

        recordingJob = scope.launch {

            locationTracker.locationStream
                .collect { location ->

                    _locationStream.tryEmit(location)

                    persist(tripId, location)
                }
        }
    }

    // =========================================================
    // STOP RECORDING
    // =========================================================

    fun stopRecording() {

        recordingJob?.cancel()
        recordingJob = null

        activeTripId = null

        locationTracker.stopTracking()
    }

    // =========================================================
    // PERSISTENCE
    // =========================================================

    private suspend fun persist(
        tripId: Long,
        location: Location
    ) {

        val entity = TripLocation(
            tripId = tripId,
            latitude = location.latitude,
            longitude = location.longitude,
            altitudeMeters = location.altitude,
            accuracyMeters = location.accuracy,
            speedMps = location.speed,
            bearing = location.bearing,
            timestamp = location.time
        )

        locationRepository.addLocationPoint(entity)
    }

    // =========================================================
    // STATE
    // =========================================================

    fun isRecording(): Boolean = recordingJob != null
}