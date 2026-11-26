package com.example.travelcopilot.infra.di

import com.example.travelcopilot.data.repository.WaypointRepository
import com.example.travelcopilot.domain.waypoints.IWaypointRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WaypointModule {

    @Binds
    @Singleton
    abstract fun bindWaypointRepository(
        repository: WaypointRepository
    ): IWaypointRepository
}