package com.example.travelcopilot.infra.di

import com.example.travelcopilot.domain.navigation.INavigationProvider
import com.example.travelcopilot.infra.navigation.GoogleNavigationProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NavigationProviderModule {

    @Binds
    @Singleton
    abstract fun bindNavigationProvider(
        impl: GoogleNavigationProvider
    ): INavigationProvider

}
