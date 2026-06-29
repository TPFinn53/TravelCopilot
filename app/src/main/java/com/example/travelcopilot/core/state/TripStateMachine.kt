package com.example.travelcopilot.core.state

import com.example.travelcopilot.core.state.engine.TripTransitionEngine
import com.example.travelcopilot.core.state.engine.TransitionResult
import com.example.travelcopilot.core.transaction.TripTransactionManager
import com.example.travelcopilot.core.trip.TripEventFactory
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.domain.model.TripSnapshot
import com.example.travelcopilot.domain.repository.ITripEventRepository
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.repository.ITripSnapshotRepository
import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.core.engine.tracking.ITripTrackingStateProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class TripStateMachine(
    private val tripRepository: ITripRepository,
    private val transitionEngine: TripTransitionEngine,
    private val activeTripGuard: ActiveTripGuard,
    private val tripTransactionManager: TripTransactionManager,
    private val snapshotRepository: ITripSnapshotRepository,
    private val eventRepository: ITripEventRepository,
    private val trackingStateProvider: ITripTrackingStateProvider,
    private val tripId: Long
) {

    private val mutex = Mutex()

    private val _state =
        MutableStateFlow<TripState>(TripState.Idle)

    val state: StateFlow<TripState> = _state

    // =========================================================
    // INIT
    // =========================================================

    suspend fun initialize() = mutex.withLock {

        if (!activeTripGuard.canStartTrip(tripId)) {
            _state.value = TripState.Error
            return
        }

        val restored =
            snapshotRepository
                .getLatestSnapshot(tripId)
                ?.state
                ?: TripState.Idle

        _state.value = sanitize(restored)
    }

    private fun sanitize(state: TripState): TripState {
        return when (state) {
            TripState.Starting,
            TripState.Pausing,
            TripState.Resuming,
            TripState.Stopping -> TripState.Error
            else -> state
        }
    }

    // =========================================================
    // STATE TRANSITIONS
    // =========================================================

    suspend fun dispatch(event: TripEventType) = mutex.withLock {

        val current = _state.value

        when (val result = transitionEngine.tryTransition(current, event)) {

            is TransitionResult.Success -> {
                commit(current, result.newState, event)
                _state.value = result.newState
            }

            is TransitionResult.Rejected -> {
                logRejected(current, event, result.reason)
            }
        }
    }

    // =========================================================
    // COMMIT
    // =========================================================

    private suspend fun commit(
        from: TripState,
        to: TripState,
        event: TripEventType
    ) {

        val now = System.currentTimeMillis()

        val trip =
            tripRepository.getTrip(tripId)
                ?: error("Trip not found: $tripId")

        val updated =
            trip.copy(
                state = to,
                lastUpdatedAt = now,
                startedAt =
                    if (to == TripState.Active && trip.startedAt == null) now
                    else trip.startedAt,
                completedAt =
                    if (to == TripState.Completed) now
                    else trip.completedAt,
                endedAt =
                    if (to == TripState.Completed) now
                    else trip.endedAt
            )

        tripTransactionManager.runTripTransaction {

            tripRepository.updateTrip(updated)

            eventRepository.addEvent(
                TripEventFactory.from(
                    type = event,
                    tripId = tripId,
                    timestamp = now
                )
            )

            eventRepository.addEvent(
                TripEvent.StateTransitionAccepted(
                    timestamp = now,
                    tripId = tripId,
                    eventType = event
                )
            )
        }

        persistSnapshot(to)
    }

    // =========================================================
    // SNAPSHOT (single source of truth)
    // =========================================================

    private suspend fun persistSnapshot(state: TripState) {

        val snapshot = TripSnapshot(
            tripId = tripId,
            state = state,
            latitude = trackingStateProvider.latitude(),
            longitude = trackingStateProvider.longitude(),
            totalDistanceMeters = trackingStateProvider.totalDistanceMeters(),
            timestamp = System.currentTimeMillis()
        )

        snapshotRepository.saveSnapshot(snapshot)
    }

    // =========================================================
    // REJECTED
    // =========================================================

    private suspend fun logRejected(
        current: TripState,
        event: TripEventType,
        reason: String
    ) {

        eventRepository.addEvent(
            TripEvent.StateTransitionRejected(
                timestamp = System.currentTimeMillis(),
                tripId = tripId,
                eventType = event,
                reason = reason
            )
        )
    }
    fun currentState(): TripState {

        return _state.value
    }
}