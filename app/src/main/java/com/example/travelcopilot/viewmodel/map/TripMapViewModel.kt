package com.example.travelcopilot.viewmodel.map

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.data.repository.LocationRepository
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.infra.session.TripSessionController
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripMapUiState(
    val tripId: Long? = null,
    val tripName: String = "",
    val destinationName: String? = null,
    val tripState: TripState = TripState.Idle,
    val hasActiveTrip: Boolean = false,
    val path: List<LatLng> = emptyList(),
    val waypoints: List<Waypoint> = emptyList(),
    val initialCenter: LatLng? = null
)

@HiltViewModel
class TripMapViewModel @Inject constructor(
    private val tripRepository: ITripRepository,
    private val locationRepository: LocationRepository,
    private val sessionController: TripSessionController,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(TripMapUiState())
    val uiState: StateFlow<TripMapUiState> = _uiState

    init {
        val lat = savedStateHandle.get<String>("lat")?.toDoubleOrNull()
        val lng = savedStateHandle.get<String>("lng")?.toDoubleOrNull()
        
        if (lat != null && lng != null) {
            _uiState.update { it.copy(initialCenter = LatLng(lat, lng)) }
        }
        
        observeTripData()
    }

    private fun observeTripData() {
        viewModelScope.launch {
            tripRepository.observeActiveTrip().collectLatest { trip ->
                if (trip == null) {
                    _uiState.update { 
                        it.copy(
                            tripId = null,
                            tripName = "",
                            destinationName = null,
                            tripState = TripState.Idle,
                            hasActiveTrip = false,
                            path = emptyList(),
                            waypoints = emptyList()
                        )
                    }
                    return@collectLatest
                }

                Log.i("TripFlow", "UI | ViewModel: Observing reactive path updates for trip: ${trip.id}")

                val pathFlow: Flow<List<LatLng>> = locationRepository.observeTripPath(trip.id)
                val tripFlow: Flow<Trip?> = tripRepository.observeTrip(trip.id)

                combine(pathFlow, tripFlow) { path, updatedTrip ->
                    Log.i("TripFlow", "UI | ViewModel: Received path update: ${path.size} points. Updating UI state.")
                    _uiState.value.copy(
                        tripId = trip.id,
                        tripName = updatedTrip?.name ?: trip.name,
                        destinationName = updatedTrip?.destination?.name,
                        tripState = updatedTrip?.state ?: trip.state,
                        hasActiveTrip = true,
                        path = path,
                        waypoints = updatedTrip?.waypoints ?: emptyList()
                    )
                }.collect { newState ->
                    _uiState.value = newState
                }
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
