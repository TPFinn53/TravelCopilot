package com.example.travelcopilot.infra.location

import android.location.Location
import com.example.travelcopilot.data.repository.LocationRepository
import com.example.travelcopilot.domain.model.TripLocation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripLocationRecorder @Inject constructor(
    private val locationTracker: ILocationTracker,
    private val locationRepository: LocationRepository
) {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private var recordingJob: Job? = null

    private var activeTripId: Long? = null

    /**
     * Begin recording GPS locations for a trip.
     */
    fun startRecording(
        tripId: Long
    ) {

        if (
            recordingJob != null &&
            activeTripId == tripId
        ) {
            return
        }

        stopRecording()

        activeTripId = tripId

        locationTracker.startTracking()

        recordingJob = scope.launch {

            locationTracker
                .locationStream
                .collectLatest { location ->

                    persist(
                        tripId,
                        location
                    )
                }
        }
    }

    /**
     * Stop recording.
     */
    fun stopRecording() {

        recordingJob?.cancel()

        recordingJob = null

        activeTripId = null

        locationTracker.stopTracking()
    }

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

        locationRepository.addLocationPoint(
            entity
        )
    }

    fun isRecording(): Boolean {

        return recordingJob != null
    }
}