package com.example.travelcopilot.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.core.state.TripStateMachine
import com.example.travelcopilot.core.state.TripStateMachineFactory
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.domain.state.TripState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val tripStateMachineFactory: TripStateMachineFactory
) : ViewModel() {

    // Runtime-created state machine
    private var tripStateMachine: TripStateMachine? = null

    // Bridge state machine → ViewModel state
    private val tripStateFlow = MutableStateFlow<TripState>(TripState.Idle)

    /**
     * Exposed state
     */
    val tripState: StateFlow<TripState> =
        tripStateFlow.asStateFlow()

    /**
     * Navigation events (UI side effects only)
     */
    private val _navigation = MutableSharedFlow<HomeNavigation>()
    val navigation: SharedFlow<HomeNavigation> = _navigation.asSharedFlow()

    /**
     * UI state mapping
     */
    val uiState: StateFlow<HomeUiState> =
        tripState.map { state ->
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
                    is TripState.Error -> "Error state"
                },
                isTracking = state is TripState.Active,
                isVoiceActive = state is TripState.Active,
                isPaused = state is TripState.Paused
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState()
        )

    // =========================================================
    // INIT
    // =========================================================
    fun attachTrip(tripId: Long) {
        tripStateMachine = tripStateMachineFactory.create(tripId)

        viewModelScope.launch {
            tripStateMachine?.state?.collect { state ->
                tripStateFlow.value = state
            }
        }
    }

    // =========================================================
    // EVENTS
    // =========================================================
    fun onEvent(event: HomeEvent) {
        val machine = tripStateMachine ?: return

        when (event) {

            is HomeEvent.StartTrip -> {
                viewModelScope.launch {
                    machine.dispatch(TripEventType.TRIP_STARTED)
                }
            }

            is HomeEvent.PauseTrip -> {
                viewModelScope.launch {
                    machine.dispatch(TripEventType.IDLE_DETECTED)
                }
            }

            is HomeEvent.ResumeTrip -> {
                viewModelScope.launch {
                    machine.dispatch(TripEventType.TRIP_STARTED)
                }
            }

            is HomeEvent.CompleteTrip -> {
                viewModelScope.launch {
                    machine.dispatch(TripEventType.TRIP_COMPLETED)
                }
            }

            is HomeEvent.CreateTrip -> Unit
            is HomeEvent.ToggleFollowMode -> Unit
            is HomeEvent.AddWaypoint -> Unit
            is HomeEvent.RemoveWaypoint -> Unit
        }
    }
}
/**
 * UI-only model
 */
data class HomeUiState(
    val statusText: String = "",
    val isTracking: Boolean = false,
    val isVoiceActive: Boolean = false,
    val isPaused: Boolean = false
)