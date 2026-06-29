package com.example.travelcopilot.domain.state

sealed class TripState {
    data object Idle : TripState()
    data object Starting : TripState()
    data object Active : TripState()
    data object Pausing : TripState()
    data object Paused : TripState()
    data object Resuming : TripState()
    data object Stopping : TripState()
    data object Completed : TripState()
    data object Error : TripState()
}
