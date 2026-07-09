package com.example.travelcopilot.infra.session

import android.util.Log
import com.example.travelcopilot.core.state.TripStateMachine
import com.example.travelcopilot.core.state.TripStateMachineFactory
import com.example.travelcopilot.core.trip.pipeline.TripEventPipeline
import com.example.travelcopilot.core.trip.tracking.WaypointEvent
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.infra.location.TripLocationRecorder
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripSessionController @Inject constructor(
    private val tripRepository: ITripRepository,
    private val stateMachineFactory: TripStateMachineFactory,
    private val tripLocationRecorder: TripLocationRecorder,
    private val tripEventPipeline: TripEventPipeline
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var activeTripId: Long? = null
    private var stateMachine: TripStateMachine? = null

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

        stopSession()

        activeTripId = tripId

        stateMachine = stateMachineFactory.create(tripId)
        stateMachine?.initialize()

        tripLocationRecorder.startRecording(tripId)

        startPipeline()

        dispatch(TripEventType.TRIP_STARTED)

        Log.d("TripSession", "Started session: $tripId")
    }

    private fun stopSession() {

        if (activeTripId == null && stateMachine == null) return

        trackingJob?.cancel()
        trackingJob = null

        tripLocationRecorder.stopRecording()

        scope.launch {
            dispatch(TripEventType.TRIP_STOPPED)
        }

        activeTripId = null
        stateMachine = null

        Log.d("TripSession", "Stopped session")
    }

    // =========================================================
    // SINGLE PIPELINE CONSUMER (FIXED)
    // =========================================================

    private fun startPipeline() {

        trackingJob?.cancel()

        trackingJob = scope.launch {

            tripLocationRecorder.locationStream.collectLatest { location ->

                val events = tripEventPipeline.process(location)

                handlePipelineEvents(events)
            }
        }
    }

    // =========================================================
    // EVENT DISPATCHER (NEW CORE PIECE)
    // =========================================================

    private suspend fun handlePipelineEvents(events: List<Any>) {

        for (event in events) {
            when (event) {

                is WaypointEvent ->
                    handleWaypointEvent(event)

                is TripEventType ->
                    dispatch(event)
            }
        }
    }

    // =========================================================
    // WAYPOINT EVENTS
    // =========================================================

    private suspend fun handleWaypointEvent(event: WaypointEvent) {
        when (event) {
            is WaypointEvent.Arrived ->
                dispatch(TripEventType.WAYPOINT_ARRIVED)

            is WaypointEvent.Left ->
                dispatch(TripEventType.WAYPOINT_LEFT)

            is WaypointEvent.Skipped ->
                dispatch(TripEventType.WAYPOINT_SKIPPED)
        }
    }

    // =========================================================
    // NAVIGATION (USER ONLY)
    // =========================================================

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

    // =========================================================
    // USER ACTIONS
    // =========================================================

    fun pauseTrip() {
        scope.launch {
            trackingJob?.cancel()
            tripLocationRecorder.stopRecording()
            dispatch(TripEventType.TRIP_PAUSED)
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
        }
    }

    fun markArrived() {
        scope.launch {
            dispatch(TripEventType.DESTINATION_ARRIVED)
        }
    }

    // =========================================================
    // STATE MACHINE
    // =========================================================

    private suspend fun dispatch(event: TripEventType) {
        stateMachine?.dispatch(event)
    }

    // =========================================================
    // STATE
    // =========================================================

    fun activeTripId(): Long? = activeTripId
    fun isSessionActive(): Boolean = activeTripId != null
}