package com.example.travelcopilot.viewmodel.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.data.repository.LocationRepository
import com.example.travelcopilot.domain.repository.ITripRepository
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class TripPathData(
    val tripId: Long,
    val tripName: String,
    val path: List<LatLng>
)

data class WorldMapUiState(
    val paths: List<TripPathData> = emptyList(),
    val isSatelliteMode: Boolean = true // 🚀 Default back to true for the detailed photographic Globe view
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class WorldMapViewModel @Inject constructor(
    private val tripRepository: ITripRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _isSatelliteMode = MutableStateFlow(true) // 🚀 Initialize as true

    val uiState: StateFlow<WorldMapUiState> = combine(
        tripRepository.observeTrips().flatMapLatest { trips ->
            if (trips.isEmpty()) {
                flowOf(emptyList())
            } else {
                val pathFlows = trips.map { trip ->
                    locationRepository.observeTripPath(trip.id).map { path ->
                        TripPathData(
                            tripId = trip.id,
                            tripName = trip.name,
                            path = path
                        )
                    }
                }
                combine(pathFlows) { it.toList() }
            }
        },
        _isSatelliteMode
    ) { paths, isSatellite ->
        WorldMapUiState(paths = paths, isSatelliteMode = isSatellite)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorldMapUiState()
    )

    fun toggleMapType() {
        _isSatelliteMode.value = !_isSatelliteMode.value
    }
}
