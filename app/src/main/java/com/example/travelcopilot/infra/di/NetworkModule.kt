package com.example.travelcopilot.infra.di

import android.content.Context
import android.net.ConnectivityManager
import com.example.travelcopilot.core.network.AndroidNetworkMonitor
import com.example.travelcopilot.core.network.INetworkMonitor
import com.example.travelcopilot.infra.network.directions.DirectionsApi
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val GOOGLE_BASE_URL =
        "https://maps.googleapis.com/"

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {

        return Retrofit.Builder()
            .baseUrl(GOOGLE_BASE_URL)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideDirectionsApi(
        retrofit: Retrofit
    ): DirectionsApi {

        return retrofit.create(
            DirectionsApi::class.java
        )
    }

    @Provides
    @Singleton
    fun provideConnectivityManager(
        @ApplicationContext context: Context
    ): ConnectivityManager {
        return context.getSystemService(Context.CONNECTIVITY_SERVICE)
                as ConnectivityManager
    }

    @Provides
    @Singleton
    fun provideNetworkMonitor(
        connectivityManager: ConnectivityManager,
        @ApplicationContext context: Context
    ): INetworkMonitor {
        return AndroidNetworkMonitor(
            context = context
        )
    }
}
