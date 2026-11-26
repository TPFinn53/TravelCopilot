package com.example.travelcopilot.viewmodel.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.repository.ITripEventRepository
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.state.ITripStateMachine
import com.example.travelcopilot.domain.state.ITripStateMachineFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripViewModel @Inject constructor(
    private val tripRepository: ITripRepository,
    private val eventRepository: ITripEventRepository,
    private val tripStateMachineFactory: ITripStateMachineFactory
) : ViewModel() {

    private var tripStateMachine: ITripStateMachine? = null

    val trips: StateFlow<List<Trip>> =
        tripRepository.observeTrips()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    val activeTrip: StateFlow<Trip?> =
        tripRepository.observeActiveTrip()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    fun observeTrip(tripId: Long): Flow<Trip?> =
        trips.map { trips ->
            trips.firstOrNull { it.id == tripId }
        }

    /**
     * Streams events for the timeline view.
     */
    fun observeEvents(tripId: Long): Flow<List<TripEvent>> =
        eventRepository.observeEventsForTrip(tripId)
            .map { events -> 
                events.sortedByDescending { it.timestamp } 
            }

    private fun machine(): ITripStateMachine? {
        val trip = activeTrip.value ?: return null
        if (tripStateMachine == null) {
            tripStateMachine = tripStateMachineFactory.create(trip.id)
        }
        return tripStateMachine
    }

    fun startTrip() {
        viewModelScope.launch { machine()?.start() }
    }

    fun pauseTrip() {
        viewModelScope.launch { machine()?.pause() }
    }

    fun resumeTrip() {
        viewModelScope.launch { machine()?.resume() }
    }

    fun stopTrip() {
        viewModelScope.launch { machine()?.stop() }
    }

    fun completeTrip() {
        viewModelScope.launch { machine()?.completed() }
    }

    fun deleteTrip(tripId: Long) {
        viewModelScope.launch { tripRepository.deleteTrip(tripId) }
    }

    override fun onCleared() {
        tripStateMachine = null
        super.onCleared()
    }
}
