package com.example.travelcopilot.viewmodel.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.core.state.TripStateMachine
import com.example.travelcopilot.core.state.TripStateMachineFactory
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.repository.ITripRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TripViewModel @Inject constructor(
    private val tripStateMachineFactory: TripStateMachineFactory,
    private val tripRepository: ITripRepository
) : ViewModel() {


    private var tripStateMachine: TripStateMachine? = null
    private var activeTripIdInternal: Long? = null

    /**
     * All trips.
     *
     * Room remains source of truth.
     */
    val trips: StateFlow<List<Trip>> =
        tripRepository
            .observeTrips()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )


    /**
     * Currently active trip.
     *
     * Only one active trip is allowed.
     */
    val activeTripId: StateFlow<Long?> =
        tripRepository
            .observeActiveTripId()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )


    /**
     * Single trip observation.
     */
    fun observeTrip(
        tripId: Long
    ): Flow<Trip?> =
        trips.map { list ->
            list.firstOrNull {
                it.id == tripId
            }
        }


    // =========================================================
    // STATE MACHINE BINDING
    // =========================================================

    fun attachTrip(
        tripId: Long
    ) {

        if (activeTripIdInternal == tripId &&
            tripStateMachine != null
        ) {
            return
        }


        activeTripIdInternal = tripId

        tripStateMachine =
            tripStateMachineFactory.create(
                tripId
            )
    }



    // =========================================================
    // ACTIONS
    // =========================================================

    fun startTrip() {

        val tripId =
            activeTripIdInternal
                ?: return

        attachTrip(tripId)

        viewModelScope.launch {

            tripStateMachine
                ?.dispatch(
                    TripEventType.TRIP_STARTED
                )
        }
    }



    fun pauseTrip() {

        viewModelScope.launch {

            tripStateMachine
                ?.dispatch(
                    TripEventType.TRIP_PAUSED
                )
        }
    }



    fun resumeTrip() {

        viewModelScope.launch {

            tripStateMachine
                ?.dispatch(
                    TripEventType.TRIP_RESUMED
                )
        }
    }



    fun completeTrip() {

        viewModelScope.launch {

            tripStateMachine
                ?.dispatch(
                    TripEventType.TRIP_COMPLETED
                )
        }
    }


    override fun onCleared() {
        tripStateMachine = null
        super.onCleared()
    }
}