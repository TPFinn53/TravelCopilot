package com.example.travelcopilot.ui.navigation

sealed class TripMapAction {
    object EndTrip : TripMapAction()
    object OpenGoogleMaps : TripMapAction()
}