package com.example.travelcopilot.core.trip.pipeline

import com.example.travelcopilot.core.location.GpsSmoother
import com.example.travelcopilot.core.trip.tracking.NavigationReplanManager
import com.example.travelcopilot.core.trip.tracking.WaypointResolver
import com.example.travelcopilot.core.trip.tracking.WaypointSliceBuilder
import com.example.travelcopilot.domain.navigation.INavigationCoordinator
import com.example.travelcopilot.domain.repository.ITripRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TripPipelineModule {

    // =========================================================
    // CORE WAYPOINT SYSTEM
    // =========================================================

    @Provides
    @Singleton
    fun provideWaypointSliceBuilder(
        resolver: WaypointResolver
    ): WaypointSliceBuilder {
        return WaypointSliceBuilder(resolver)
    }

    // =========================================================
    // REPLAN SYSTEM (NEW GATED ARCHITECTURE)
    // =========================================================

    @Provides
    @Singleton
    fun provideReplanGate(): ReplanGate {
        return ReplanGate()
    }

    @Provides
    @Singleton
    fun provideNavigationReplanManager(
        sliceBuilder: WaypointSliceBuilder,
        navigationCoordinator: INavigationCoordinator,
        tripRepository: ITripRepository,
        replanGate: ReplanGate
    ): NavigationReplanManager {
        return NavigationReplanManager(
            sliceBuilder = sliceBuilder,
            navigationCoordinator = navigationCoordinator,
            tripRepository = tripRepository,
            replanGate = replanGate
        )
    }

    // =========================================================
    // OPTIONAL PIPELINE COMPONENTS
    // =========================================================

    @Provides
    @Singleton
    fun provideGpsSmoother(): GpsSmoother {
        return GpsSmoother()
    }
}