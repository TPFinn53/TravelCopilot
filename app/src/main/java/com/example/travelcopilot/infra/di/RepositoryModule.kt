package com.example.travelcopilot.infra.di

import com.example.travelcopilot.data.repository.ChatRepository
import com.example.travelcopilot.data.repository.LocationRepository
import com.example.travelcopilot.data.repository.StorageRepository
import com.example.travelcopilot.data.repository.TripEventRepository
import com.example.travelcopilot.data.repository.TripRepository
import com.example.travelcopilot.data.repository.TripSnapshotRepository
import com.example.travelcopilot.data.repository.WaypointCatalogRepository
import com.example.travelcopilot.data.repository.waypoint.TripWaypointRepository
import com.example.travelcopilot.domain.repository.IChatRepository
import com.example.travelcopilot.domain.repository.ILocationRepository
import com.example.travelcopilot.domain.repository.IStorageRepository
import com.example.travelcopilot.domain.repository.ITripEventRepository
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.repository.ITripSnapshotRepository
import com.example.travelcopilot.domain.repository.ITripWaypointRepository
import com.example.travelcopilot.domain.repository.IWaypointCatalogRepository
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
    abstract fun bindWaypointRepository(
        impl: TripWaypointRepository
    ): ITripWaypointRepository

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
    abstract fun bindStorageRepository(
        impl: StorageRepository
    ): IStorageRepository
}



