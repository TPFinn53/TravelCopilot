package com.example.travelcopilot.domain.navigation

interface INavigationCoordinator {

    suspend fun navigateTo(
        latitude: Double,
        longitude: Double,
        label: String? = null
    )
}