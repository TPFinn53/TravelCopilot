package com.example.travelcopilot.domain.navigation

import com.example.travelcopilot.domain.model.Waypoint

interface INavigationCoordinator {

    suspend fun navigateTo(
        latitude: Double,
        longitude: Double,
        label: String? = null
    )

    suspend fun navigateToWaypoint(waypoint: Waypoint)

    /**
     * Navigates using a search query (e.g., "Starbucks", "Gas Station").
     */
    suspend fun navigateToSearch(query: String)
}
