package com.example.travelcopilot.data.local.mapper

import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.domain.state.TripStateKey

fun TripState.toKey(): TripStateKey = when (this) {
    TripState.Idle -> TripStateKey.Idle
    TripState.Starting -> TripStateKey.Starting
    TripState.Active -> TripStateKey.Active
    TripState.Pausing -> TripStateKey.Pausing
    TripState.Paused -> TripStateKey.Paused
    TripState.Resuming -> TripStateKey.Resuming
    TripState.Stopping -> TripStateKey.Stopping
    TripState.Completed -> TripStateKey.Completed
    TripState.Error -> TripStateKey.Error
}

fun TripStateKey.toTripState(): TripState = when (this) {
    TripStateKey.Idle -> TripState.Idle
    TripStateKey.Starting -> TripState.Starting
    TripStateKey.Active -> TripState.Active
    TripStateKey.Pausing -> TripState.Pausing
    TripStateKey.Paused -> TripState.Paused
    TripStateKey.Resuming -> TripState.Resuming
    TripStateKey.Stopping -> TripState.Stopping
    TripStateKey.Completed -> TripState.Completed
    TripStateKey.Error -> TripState.Error
}