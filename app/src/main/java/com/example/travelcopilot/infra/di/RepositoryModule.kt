package com.example.travelcopilot.infra.di

import com.example.travelcopilot.data.repository.*
import com.example.travelcopilot.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTripRepository(
        impl: TripRepository
    ): ITripRepository

    @Binds
    @Singleton
    abstract fun bindTripEventRepository(
        impl: TripEventRepository
    ): ITripEventRepository

    @Binds
    @Singleton
    abstract fun bindTripSnapshotRepository(
        impl: TripSnapshotRepository
    ): ITripSnapshotRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        impl: ChatRepository
    ): IChatRepository

    @Binds
    @Singleton
    abstract fun bindWaypointCatalogRepository(
        impl: WaypointCatalogRepository
    ): IWaypointCatalogRepository

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        impl: LocationRepository
    ): ILocationRepository

    @Binds
    @Singleton
    abstract fun bindMemoryRepository(
        impl: MemoryRepository
    ): IMemoryRepository

    @Binds
    @Singleton
    abstract fun bindTripSummaryRepository(
        impl: TripSummaryRepository
    ): ITripSummaryRepository
}
