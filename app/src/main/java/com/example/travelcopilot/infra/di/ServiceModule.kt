package com.example.travelcopilot.infra.di

import android.app.NotificationManager
import android.content.Context
import android.location.Geocoder
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {

    // =========================================================
    // ANDROID SYSTEM SERVICES
    // =========================================================

    @Provides
    @Singleton
    fun provideNotificationManager(
        @ApplicationContext context: Context
    ): NotificationManager {

        return context.getSystemService(
            NotificationManager::class.java
        )
    }

    @Provides
    @Singleton
    fun provideLocationManager(
        @ApplicationContext context: Context
    ): LocationManager {

        return context.getSystemService(
            LocationManager::class.java
        )
    }

    @Provides
    @Singleton
    fun provideConnectivityManager(
        @ApplicationContext context: Context
    ): ConnectivityManager {

        return context.getSystemService(
            ConnectivityManager::class.java
        )
    }

    @Provides
    @Singleton
    fun provideAudioManager(
        @ApplicationContext context: Context
    ): AudioManager {

        return context.getSystemService(
            AudioManager::class.java
        )
    }

    // =========================================================
    // LOCATION SERVICES
    // =========================================================

    @Provides
    @Singleton
    fun provideGeocoder(
        @ApplicationContext context: Context
    ): Geocoder {

        return Geocoder(context)
    }
}