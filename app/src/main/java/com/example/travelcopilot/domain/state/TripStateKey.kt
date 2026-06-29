package com.example.travelcopilot.domain.state

enum class TripStateKey {
    Idle,
    Starting,
    Active,
    Pausing,
    Paused,
    Resuming,
    Stopping,
    Completed,
    Error
}