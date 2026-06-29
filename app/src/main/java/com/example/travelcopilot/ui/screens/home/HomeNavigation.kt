package com.example.travelcopilot.ui.screens.home

sealed class HomeNavigation {
    data object OpenMapScreen : HomeNavigation()
    data object OpenStorageScreen : HomeNavigation()
    data object OpenChatScreen : HomeNavigation()

    data class OpenTripScreen(val tripId: Long) : HomeNavigation()
}