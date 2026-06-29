package com.example.travelcopilot.domain.navigation

interface INavigationProvider {

    suspend fun navigate(
        latitude: Double,
        longitude: Double,
        label: String
    ): Boolean
}