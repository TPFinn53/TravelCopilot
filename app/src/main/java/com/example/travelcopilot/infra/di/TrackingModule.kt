package com.example.travelcopilot.infra.di

import com.example.travelcopilot.core.engine.tracking.TripTrackingEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TrackingModule {

    @Provides
    @Singleton
    fun provideTripTrackingEngine(): TripTrackingEngine {
        return TripTrackingEngine()
    }
}