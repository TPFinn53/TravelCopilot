package com.example.travelcopilot.infra.session

import android.util.Log
import com.example.travelcopilot.domain.state.ITripStateMachine
import com.example.travelcopilot.domain.state.ITripStateMachineFactory
import com.example.travelcopilot.core.trip.pipeline.TripEventPipeline
import com.example.travelcopilot.core.trip.tracking.WaypointEvent
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.repository.ITripSummaryRepository
import com.example.travelcopilot.infra.location.TripLocationRecorder
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripSessionController @Inject constructor(
    private val tripRepository: ITripRepository,
    private val stateMachineFactory: ITripStateMachineFactory,
    private val tripLocationRecorder: TripLocationRecorder,
    private val tripEventPipeline: TripEventPipeline,
    private val summaryRepository: ITripSummaryRepository
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var activeTripId: Long? = null
    private var stateMachine: ITripStateMachine? = null

    private var sessionJob: Job? = null
    private var trackingJob: Job? = null

    // =========================================================
    // SESSION BINDING
    // =========================================================

    fun bindIfNeeded() {
        if (sessionJob != null) return

        sessionJob = scope.launch {
            tripRepository.observeActiveTrip()
                .collectLatest { trip ->
                    Log.i("TripSession", "Observed active trip change: ${trip?.id}")
                    when {
                        trip == null -> stopSession()
                        activeTripId != trip.id -> startSession(trip.id)
                    }
                }
        }
    }

    // =========================================================
    // SESSION LIFECYCLE
    // =========================================================

    private suspend fun startSession(tripId: Long) {
        Log.i("TripFlow", "TripSessionController:startSession")

        stopSession()

        activeTripId = tripId
        stateMachine = stateMachineFactory.create(tripId)

        stateMachine?.recover()
        stateMachine?.start()

        tripLocationRecorder.startRecording(tripId)

        startPipeline()
        dispatch(TripEventType.TRIP_STARTED)

        Log.i("TripSession", "Started session: $tripId")
    }

    private fun stopSession() {
        if (activeTripId == null && stateMachine == null) return
        Log.i("TripSession", "Stopping session")
        trackingJob?.cancel()
        trackingJob = null

        tripLocationRecorder.stopRecording()

        val idToSummarize = activeTripId
        scope.launch {
            stateMachine?.stop()
            
            // If the trip was completed, generate a summary
            idToSummarize?.let { id ->
                val trip = tripRepository.getTrip(id)
                if (trip?.state?.toString()?.contains("Completed", ignoreCase = true) == true) {
                    summaryRepository.generateSummary(id, "FINAL")
                }
            }
        }

        activeTripId = null
        stateMachine = null

        Log.i("TripSession", "Stopped session")
    }

    private fun startPipeline() {
        trackingJob?.cancel()
        trackingJob = scope.launch {
            tripLocationRecorder.locationStream.collectLatest { location ->
                val events = tripEventPipeline.process(location)
                handlePipelineEvents(events)
            }
        }
    }

    private suspend fun handlePipelineEvents(events: List<Any>) {
        for (event in events) {
            when (event) {
                is WaypointEvent -> handleWaypointEvent(event)
                is TripEventType -> dispatch(event)
            }
        }
    }

    private suspend fun handleWaypointEvent(event: WaypointEvent) {
        when (event) {
            is WaypointEvent.Arrived -> dispatch(TripEventType.WAYPOINT_ARRIVED)
            is WaypointEvent.Left -> dispatch(TripEventType.WAYPOINT_LEFT)
            is WaypointEvent.Skipped -> dispatch(TripEventType.WAYPOINT_SKIPPED)
        }
    }

    fun startNavigation(lat: Double, lon: Double, label: String?) {
        scope.launch {
            dispatch(TripEventType.NAVIGATION_REQUESTED)
            try {
                dispatch(TripEventType.NAVIGATION_STARTED)
            } catch (e: Exception) {
                dispatch(TripEventType.NAVIGATION_FAILED)
            }
        }
    }

    fun pauseTrip() {
        scope.launch {
            trackingJob?.cancel()
            tripLocationRecorder.stopRecording()
            stateMachine?.pause()
        }
    }

    fun resumeTrip() {
        scope.launch {
            activeTripId?.let {
                tripLocationRecorder.startRecording(it)
                startPipeline()
            }
            dispatch(TripEventType.TRIP_RESUMED)
        }
    }

    fun stopTrip() {
        scope.launch {
            dispatch(TripEventType.TRIP_STOPPED)
            // Clear active flag in DB so observation emits null and stops the session
            tripRepository.setActiveTrip(null)

            activeTripId?.let { summaryRepository.generateSummary(it, "PAUSED_MANUAL") }
        }
    }

    fun markArrived() {
        scope.launch {
            dispatch(TripEventType.DESTINATION_ARRIVED)
        }
    }

    private suspend fun dispatch(event: TripEventType) {
        stateMachine?.handleEvent(event)
    }

    fun activeTripId(): Long? = activeTripId
    fun isSessionActive(): Boolean = activeTripId != null
}
