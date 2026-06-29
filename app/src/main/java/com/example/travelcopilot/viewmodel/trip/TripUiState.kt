package com.example.travelcopilot.viewmodel.trip

import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.domain.model.Trip

data class TripUiState(

    /**
     * Persisted trip list.
     */
    val trips: List<Trip> = emptyList(),

    /**
     * Currently active authoritative trip.
     */
    val activeTrip: Trip? = null,

    /**
     * Current lifecycle state.
     */
    val activeTripState: TripState? = null,

    /**
     * Loading state.
     */
    val isLoading: Boolean = false,

    /**
     * User-visible error message.
     */
    val errorMessage: String? = null,

    /**
     * Create-trip form state.
     */
    val tripNameInput: String = "",

    val destinationInput: String = "",

    /**
     * Runtime orchestration state.
     */
    val followModeEnabled: Boolean = true,

    /**
     * Empty-state helpers.
     */
    val hasTrips: Boolean = false,

    val hasActiveTrip: Boolean = false
)