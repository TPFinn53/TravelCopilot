package com.example.travelcopilot.viewmodel.home

sealed class HomeNavigation {

    data class OpenMapScreen(val lat: Double? = null, val lng: Double? = null) : HomeNavigation()
    data object OpenStorageScreen : HomeNavigation()
    data object OpenChatScreen : HomeNavigation()
    data object OpenCreateTripScreen : HomeNavigation()
    data object OpenTripsScreen : HomeNavigation()
    data class OpenTripScreen(val tripId: Long) : HomeNavigation()
    data object OpenSettingsScreen : HomeNavigation()
}