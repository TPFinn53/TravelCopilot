package com.example.travelcopilot.ui.navigation

object Routes {

    const val HOME = "home"
    const val MAP = "map"
    const val WORLD_MAP = "world_map"
    const val STORAGE = "storage"
    const val TRIPS = "trips"
    const val CREATE_TRIP = "create_trip"
    const val SETTINGS = "settings"

    // parameterized routes
    const val TRIP_DETAIL = "trip/{tripId}"
    const val CHAT = "chat/{tripId}"
    
    // map with optional location
    const val MAP_WITH_LOCATION = "map?lat={lat}&lng={lng}"

    fun tripDetail(tripId: Long) = "trip/$tripId"
    fun chat(tripId: Long) = "chat/$tripId"
    
    fun map(lat: Double? = null, lng: Double? = null): String {
        return if (lat != null && lng != null) {
            "map?lat=$lat&lng=$lng"
        } else {
            "map"
        }
    }
}
