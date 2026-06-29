package com.example.travelcopilot.core.state

import com.example.travelcopilot.core.engine.tracking.ITripTrackingStateProvider
import com.example.travelcopilot.core.state.engine.TripTransitionEngine
import com.example.travelcopilot.core.transaction.TripTransactionManager
import com.example.travelcopilot.domain.repository.ITripEventRepository
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.repository.ITripSnapshotRepository
import com.example.travelcopilot.domain.repository.ITripStateMachineFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripStateMachineFactory @Inject constructor(
    private val tripRepository: ITripRepository,
    private val transitionEngine: TripTransitionEngine,
    private val activeTripGuard: ActiveTripGuard,
    private val tripTransactionManager: TripTransactionManager,
    private val snapshotRepository: ITripSnapshotRepository,
    private val eventRepository: ITripEventRepository,
    private val trackingStateProvider: ITripTrackingStateProvider
) : ITripStateMachineFactory {

    override fun create(
        tripId: Long
    ): TripStateMachine {

        return TripStateMachine(
            tripRepository = tripRepository,
            transitionEngine = transitionEngine,
            activeTripGuard = activeTripGuard,
            tripTransactionManager = tripTransactionManager,
            snapshotRepository = snapshotRepository,
            eventRepository = eventRepository,
            trackingStateProvider = trackingStateProvider,
            tripId = tripId
        )
    }
}