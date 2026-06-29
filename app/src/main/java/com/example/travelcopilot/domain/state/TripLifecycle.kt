package com.example.travelcopilot.domain.state

sealed class TripLifecycle {
    data object Idle : TripLifecycle()
    data object Active : TripLifecycle()
    data object Paused : TripLifecycle()
    data object Completed : TripLifecycle()
    data object Error : TripLifecycle()
}