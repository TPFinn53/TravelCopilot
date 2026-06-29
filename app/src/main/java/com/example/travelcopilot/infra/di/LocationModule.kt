package com.example.travelcopilot.infra.di

import android.content.Context
import android.location.Geocoder
import com.example.travelcopilot.infra.location.ILocationTracker
import com.example.travelcopilot.infra.location.LocationTracker
import com.example.travelcopilot.infra.location.geocoding.AndroidGeoCoderService
import com.example.travelcopilot.infra.location.geocoding.GeoCoderService
import com.example.travelcopilot.infra.location.places.GooglePlacesService
import com.example.travelcopilot.infra.location.places.IPlacesService
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.Locale
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocationModule {

    // =========================================================
    // GOOGLE LOCATION CLIENT
    // =========================================================

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(
        @ApplicationContext context: Context
    ): FusedLocationProviderClient {
        return LocationServices.getFusedLocationProviderClient(context)
    }

    // =========================================================
    // GEOCODER (OPTIONAL - NOT USED BY TRACKER)
    // =========================================================

    @Provides
    @Singleton
    fun provideGeocoder(
        @ApplicationContext context: Context
    ): Geocoder {
        return Geocoder(context, Locale.getDefault())
    }

    @Provides
    fun provideLocationTracker(
        fusedLocationClient: FusedLocationProviderClient
    ): ILocationTracker {
        return LocationTracker(fusedLocationClient)
    }
    @Provides
    fun providePlacesService(
        impl: GooglePlacesService
    ): IPlacesService = impl

    @Provides
    fun provideGeoCoderService(
        impl: AndroidGeoCoderService
    ): GeoCoderService = impl
}