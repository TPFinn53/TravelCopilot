package com.example.travelcopilot.infra.network

import com.example.travelcopilot.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleApiKeyProvider @Inject constructor() {

    fun mapsApiKey(): String {
        return BuildConfig.GOOGLE_MAPS_API_KEY
    }
}