package com.example.travelcopilot.domain.event

enum class TripEventType {
    // lifecycle
    TRIP_CREATED,
    TRIP_STARTED,
    TRIP_PAUSED,
    TRIP_RESUMED,
    TRIP_STOPPED,
    TRIP_COMPLETED,

    // movement
    DRIVING_DETECTED,
    IDLE_DETECTED,
    PARKED_DETECTED,

    // stops
    SUGGESTED_STOP,
    FOOD_STOP,
    FUEL_STOP,
    REST_STOP,
    SCENIC_STOP,

    // navigation
    NAVIGATION_REQUESTED,
    NAVIGATION_STARTED,
    NAVIGATION_FAILED,
    DESTINATION_ARRIVED,

    // interaction
    USER_MESSAGE,
    AI_MESSAGE,
    VOICE_TRANSCRIPT,
    USER_NOTE,

    // system
    WARNING,
    ERROR,

    STATE_TRANSITION_ACCEPTED,
    STATE_TRANSITION_REJECTED
}