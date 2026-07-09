package com.example.travelcopilot.viewmodel.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.infra.session.TripSessionController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripMapUiState(
    val tripName: String = "",
    val destinationName: String? = null,
    val tripState: TripState = TripState.Idle,
    val hasActiveTrip: Boolean = false
)

@HiltViewModel
class TripMapViewModel @Inject constructor(
    private val tripRepository: ITripRepository,
    private val sessionController: TripSessionController
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripMapUiState())
    val uiState: StateFlow<TripMapUiState> = _uiState

    init {
        observeTrip()
    }

    private fun observeTrip() {
        viewModelScope.launch {
            tripRepository.observeActiveTrip().collect { trip ->

                if (trip == null) {
                    _uiState.value = TripMapUiState()
                    return@collect
                }

                _uiState.value = TripMapUiState(
                    tripName = trip.name,
                    destinationName = trip.destination?.name,
                    tripState = trip.state,
                    hasActiveTrip = true
                )
            }
        }
    }

    fun launchNavigation() {
        viewModelScope.launch {
            val trip = tripRepository.getActiveTrip() ?: return@launch

            val dest = trip.destination ?: return@launch

            sessionController.startNavigation(
                lat = dest.latitude ?: return@launch,
                lon = dest.longitude ?: return@launch,
                label = dest.name
            )
        }
    }

    fun endTrip() {
        viewModelScope.launch {
            sessionController.stopTrip()
        }
    }
}