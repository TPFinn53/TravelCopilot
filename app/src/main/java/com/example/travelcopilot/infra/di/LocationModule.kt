package com.example.travelcopilot.infra.di

import android.content.Context
import android.location.Geocoder
import com.example.travelcopilot.infra.location.ILocationTracker
import com.example.travelcopilot.infra.location.LocationProvider
import com.example.travelcopilot.infra.location.LocationTracker
import com.example.travelcopilot.infra.location.geocoding.AndroidGeoCoderService
import com.example.travelcopilot.infra.location.geocoding.GeoCoderService
import com.example.travelcopilot.infra.location.places.GooglePlacesService
import com.example.travelcopilot.infra.location.places.IPlacesService
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.Locale
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LocationModule {

    @Binds
    @Singleton
    abstract fun bindLocationTracker(impl: LocationTracker): ILocationTracker

    @Binds
    @Singleton
    abstract fun bindPlacesService(impl: GooglePlacesService): IPlacesService

    @Binds
    @Singleton
    abstract fun bindGeoCoderService(impl: AndroidGeoCoderService): GeoCoderService

    companion object {
        @Provides
        @Singleton
        fun provideFusedLocationProviderClient(
            @ApplicationContext context: Context
        ): FusedLocationProviderClient {
            return LocationServices.getFusedLocationProviderClient(context)
        }

        @Provides
        @Singleton
        fun provideLocationProvider(
            fusedClient: FusedLocationProviderClient,
            @ApplicationContext context: Context
        ): LocationProvider {
            return LocationProvider(fusedClient, context)
        }

        @Provides
        @Singleton
        fun provideGeocoder(
            @ApplicationContext context: Context
        ): Geocoder {
            return Geocoder(context, Locale.getDefault())
        }
    }
}