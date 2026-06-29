package com.example.travelcopilot.infra.di

import com.example.travelcopilot.core.engine.tracking.ITripTrackingStateProvider
import com.example.travelcopilot.core.engine.tracking.TripTrackingEngine
import com.example.travelcopilot.core.state.ActiveTripGuard
import com.example.travelcopilot.core.state.TripStateMachineFactory
import com.example.travelcopilot.core.state.engine.TripTransitionEngine
import com.example.travelcopilot.core.transaction.TripTransactionManager
import com.example.travelcopilot.domain.repository.ITripEventRepository
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.repository.ITripSnapshotRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StateModule {

    @Provides
    @Singleton
    fun provideTripStateMachineFactory(
        tripRepository: ITripRepository,
        transitionEngine: TripTransitionEngine,
        activeTripGuard: ActiveTripGuard,
        tripTransactionManager: TripTransactionManager,
        snapshotRepository: ITripSnapshotRepository,
        eventRepository: ITripEventRepository,
        trackingEngine: TripTrackingEngine
    ): TripStateMachineFactory {

        return TripStateMachineFactory(
            tripRepository = tripRepository,
            transitionEngine = transitionEngine,
            activeTripGuard = activeTripGuard,
            tripTransactionManager = tripTransactionManager,
            snapshotRepository = snapshotRepository,
            eventRepository = eventRepository,
            trackingStateProvider = trackingEngine
        )
    }
}