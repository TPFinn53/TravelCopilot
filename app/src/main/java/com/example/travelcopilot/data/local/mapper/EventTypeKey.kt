package com.example.travelcopilot.data.local.mapper

internal enum class EventTypeKey {
    TRIP_CREATED,
    TRIP_STARTED,
    TRIP_STOPPED,
    TRIP_COMPLETED,
    DRIVING_DETECTED,
    IDLE_DETECTED,
    PARKED,
    NAVIGATION_STARTED,
    DESTINATION_ARRIVED,
    FUEL_STOP,
    REST_STOP,
    SCENIC_STOP,
    FOOD_STOP,
    USER_NOTE,
    VOICE_NOTE,
    PHOTO_CAPTURED,
    USER_MESSAGE,
    AI_MESSAGE,
    WARNING,
    ERROR
}