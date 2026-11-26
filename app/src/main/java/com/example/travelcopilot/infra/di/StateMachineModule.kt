package com.example.travelcopilot.infra.di

import com.example.travelcopilot.core.state.TripStateMachineFactory
import com.example.travelcopilot.domain.state.ITripStateMachineFactory
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class StateMachineModule {

    @Binds
    @Singleton
    abstract fun bindTripStateMachineFactory(
        factory: TripStateMachineFactory
    ): ITripStateMachineFactory
}