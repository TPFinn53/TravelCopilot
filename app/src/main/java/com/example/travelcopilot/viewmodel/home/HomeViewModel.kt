package com.example.travelcopilot.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.model.TripLocation
import com.example.travelcopilot.domain.repository.ILocationRepository
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.infra.location.LocationProvider
import com.example.travelcopilot.infra.session.TripSessionController
import com.example.travelcopilot.domain.state.TripState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val tripRepository: ITripRepository,
    private val locationRepository: ILocationRepository,
    private val tripSessionController: TripSessionController,
    private val locationProvider: LocationProvider
) : ViewModel() {

    private val _navigation = MutableSharedFlow<HomeNavigation>()
    val navigation: SharedFlow<HomeNavigation> = _navigation.asSharedFlow()

    private val activeTrip = tripRepository.observeActiveTrip()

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
                    // Voice is active whenever the app is ready, not just during a trip
                    isVoiceActive = true, 
                    isPaused = state is TripState.Paused
                )
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                HomeUiState(isVoiceActive = true)
            )

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.StartTrip ->
                viewModelScope.launch {
                    val allTrips = tripRepository.getAllTrips()
                    allTrips.filter { it.state != TripState.Completed }.forEach { activeTrip ->
                        tripRepository.updateTrip(activeTrip.copy(
                            state = TripState.Completed,
                            completedAt = System.currentTimeMillis()
                        ))
                    }

                    val location = locationProvider.getCurrentLocation()
                    val timestamp = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date())
                    val newTrip = Trip(
                        name = "Trip $timestamp",
                        state = TripState.Active,
                        createdAt = System.currentTimeMillis(),
                        startedAt = System.currentTimeMillis(),
                        currentLat = location?.latitude,
                        currentLng = location?.longitude,
                        currentLocationName = location?.placeName
                    )
                    
                    val tripId = tripRepository.createTrip(newTrip)
                    tripRepository.setActiveTrip(tripId)
                    
                    if (location != null) {
                        locationRepository.addLocationPoint(
                            TripLocation(
                                tripId = tripId,
                                latitude = location.latitude,
                                longitude = location.longitude,
                                accuracyMeters = 0f,
                                speedMps = location.speed,
                                bearing = 0f,
                                altitudeMeters = null,
                                timestamp = System.currentTimeMillis()
                            )
                        )
                    }
                    
                    _navigation.emit(HomeNavigation.OpenMapScreen(
                        lat = location?.latitude,
                        lng = location?.longitude
                    ))
                }

            HomeEvent.PauseTrip -> tripSessionController.pauseTrip()
            HomeEvent.ResumeTrip -> tripSessionController.resumeTrip()
            HomeEvent.CompleteTrip -> tripSessionController.stopTrip()
            HomeEvent.CreateTrip -> {
                viewModelScope.launch {
                    _navigation.emit(HomeNavigation.OpenTripsScreen)
                }
            }
            HomeEvent.ShowCurrentLocation -> {
                viewModelScope.launch {
                    val location = locationProvider.getCurrentLocation()
                    _navigation.emit(
                        HomeNavigation.OpenMapScreen(
                            lat = location?.latitude,
                            lng = location?.longitude
                        )
                    )
                }
            }
            HomeEvent.OpenSettings -> {
                viewModelScope.launch {
                    _navigation.emit(HomeNavigation.OpenSettingsScreen)
                }
            }
            else -> {}
        }
    }
}

data class HomeUiState(
    val statusText: String = "",
    val isTracking: Boolean = false,
    val isVoiceActive: Boolean = false,
    val isPaused: Boolean = false
)
