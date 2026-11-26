package com.example.travelcopilot.viewmodel.auto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.navigation.INavigationCoordinator
import com.example.travelcopilot.domain.waypoints.IWaypointRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoWaypointViewModel @Inject constructor(
    val waypointRepository: IWaypointRepository,
    val navigationCoordinator: INavigationCoordinator
) : ViewModel() {

    private val tripId = MutableStateFlow<Long?>(null)

    val waypoints: StateFlow<List<Waypoint>> =
        tripId
            .filterNotNull()
            .flatMapLatest { id ->
                waypointRepository.observeWaypoints(id)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    fun attachTrip(id: Long) {
        tripId.value = id
    }

    fun navigateTo(waypoint: Waypoint) {
        viewModelScope.launch {
            navigationCoordinator.navigateToWaypoint(waypoint)
        }
    }
}