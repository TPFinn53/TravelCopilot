package com.example.travelcopilot.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.infra.session.TripSessionController
import com.example.travelcopilot.domain.state.TripState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val tripRepository: ITripRepository,
    private val tripSessionController: TripSessionController
) : ViewModel() {

    // ---------------------------------------------------------
    // Navigation
    // ---------------------------------------------------------

    private val _navigation = MutableSharedFlow<HomeNavigation>()
    val navigation: SharedFlow<HomeNavigation> =
        _navigation.asSharedFlow()

    // ---------------------------------------------------------
    // Active Trip
    // ---------------------------------------------------------

    private val activeTrip =
        tripRepository.observeActiveTrip()

    // ---------------------------------------------------------
    // UI State
    // ---------------------------------------------------------

    val uiState: StateFlow<HomeUiState> =
        activeTrip
            .map { trip ->

                val state = trip?.state ?: TripState.Idle

                HomeUiState(
                    statusText = when (state) {
                        is TripState.Idle -> "Ready"
                        is TripState.Starting -> "Starting trip..."
                        is TripState.Active -> "Driving..."
                        is TripState.Pausing -> "Pausing..."
                        is TripState.Paused -> "Paused"
                        is TripState.Resuming -> "Resuming..."
                        is TripState.Stopping -> "Stopping..."
                        is TripState.Completed -> "Trip completed"
                        is TripState.Error -> "Error"
                    },

                    isTracking = state is TripState.Active,
                    isVoiceActive = state is TripState.Active,
                    isPaused = state is TripState.Paused
                )
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                HomeUiState()
            )

    // ---------------------------------------------------------
    // UI Events
    // ---------------------------------------------------------

    fun onEvent(event: HomeEvent) {

        when (event) {

            HomeEvent.StartTrip ->
                viewModelScope.launch {
                    // Start logic belongs wherever trips are created/started.
                }

            HomeEvent.PauseTrip ->
                tripSessionController.pauseTrip()

            HomeEvent.ResumeTrip ->
                tripSessionController.resumeTrip()

            HomeEvent.CompleteTrip ->
                tripSessionController.stopTrip()

            is HomeEvent.CreateTrip -> {
                // TODO
            }

            HomeEvent.ToggleFollowMode -> {
                // TODO
            }

            is HomeEvent.AddWaypoint -> {
                // TODO
            }

            is HomeEvent.RemoveWaypoint -> {
                // TODO
            }
        }
    }
}

data class HomeUiState(
    val statusText: String = "",
    val isTracking: Boolean = false,
    val isVoiceActive: Boolean = false,
    val isPaused: Boolean = false
)