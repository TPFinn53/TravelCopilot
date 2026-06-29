package com.example.travelcopilot.viewmodel.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.core.state.TripStateMachine
import com.example.travelcopilot.core.state.TripStateMachineFactory
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.data.repository.TripRepository
import com.example.travelcopilot.domain.model.Trip
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripViewModel @Inject constructor(
    private val tripStateMachineFactory: TripStateMachineFactory,
    private val tripRepository: TripRepository
) : ViewModel() {

    // Runtime-created state machine (per trip session)
    private var tripStateMachine: TripStateMachine? = null

    /**
     * All trips
     */
    val trips: StateFlow<List<Trip>> =
        tripRepository.observeTrips()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    /**
     * Single trip (clean version)
     */
    fun observeTrip(tripId: Long): Flow<Trip?> =
        trips.map { list ->
            list.firstOrNull { it.id == tripId }
        }

    // ---------------------------------------------------------
    // INIT (if this ViewModel drives a session)
    // ---------------------------------------------------------
    fun attachTrip(tripId: Long) {
        tripStateMachine = tripStateMachineFactory.create(tripId)
    }

    // ---------------------------------------------------------
    // LIFECYCLE ACTIONS
    // ---------------------------------------------------------
    fun startTrip() {
        val machine = tripStateMachine ?: return

        viewModelScope.launch {
            machine.dispatch(TripEventType.TRIP_STARTED)
        }
    }

    fun pauseTrip() {
        val machine = tripStateMachine ?: return

        viewModelScope.launch {
            machine.dispatch(TripEventType.IDLE_DETECTED)
        }
    }

    fun resumeTrip() {
        val machine = tripStateMachine ?: return

        viewModelScope.launch {
            machine.dispatch(TripEventType.TRIP_STARTED)
        }
    }

    fun completeTrip() {
        val machine = tripStateMachine ?: return

        viewModelScope.launch {
            machine.dispatch(TripEventType.TRIP_COMPLETED)
        }
    }
}