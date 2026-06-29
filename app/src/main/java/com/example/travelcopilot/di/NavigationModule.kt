package com.example.travelcopilot.di

import android.content.Context
import com.example.travelcopilot.domain.navigation.INavigationCoordinator
import com.example.travelcopilot.infra.navigation.GoogleMapsNavigationCoordinator
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NavigationModule {

    @Provides
    @Singleton
    fun provideNavigationCoordinator(
        @ApplicationContext context: Context
    ): INavigationCoordinator {
        return GoogleMapsNavigationCoordinator(context)
    }
}