package com.example.travelcopilot.ui.navigation

sealed class NavigationAction {
    object OpenHome : NavigationAction()
    object OpenTripMap : NavigationAction()
    object Back : NavigationAction()
}