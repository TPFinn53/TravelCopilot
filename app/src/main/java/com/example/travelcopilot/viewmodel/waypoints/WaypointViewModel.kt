package com.example.travelcopilot.viewmodel.waypoints

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.core.state.TripStateMachine
import com.example.travelcopilot.core.state.TripStateMachineFactory
import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.model.TripWaypoint
import com.example.travelcopilot.domain.model.CatalogWaypoint
import com.example.travelcopilot.domain.model.WaypointCategory
import com.example.travelcopilot.domain.repository.ITripWaypointRepository
import com.example.travelcopilot.domain.repository.IWaypointCatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WaypointViewModel @Inject constructor(
    private val tripStateMachineFactory: TripStateMachineFactory,
    private val tripRepository: com.example.travelcopilot.data.repository.TripRepository,
    private val tripWaypointRepository: ITripWaypointRepository,
    private val catalogRepository: IWaypointCatalogRepository
) : ViewModel() {

    private var tripStateMachine: TripStateMachine? = null
    private var activeTripId: Long? = null

    // ---------------------------------------------------------
    // TRIP STATE BRIDGE
    // ---------------------------------------------------------
    private val tripStateFlow =
        MutableStateFlow<TripState>(TripState.Idle)

    val activeTrip: StateFlow<Trip?> =
        combine(
            tripRepository.observeActiveTrip(),
            tripStateFlow
        ) { trip, state ->

            val isActive =
                state == TripState.Active ||
                        state == TripState.Paused ||
                        state == TripState.Resuming

            if (trip != null && isActive) trip else null
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            null
        )

    // ---------------------------------------------------------
    // TRIP WAYPOINTS (ITINERARY)
    // ---------------------------------------------------------
    private val _tripWaypoints =
        MutableStateFlow<List<TripWaypoint>>(emptyList())

    val tripWaypoints: StateFlow<List<TripWaypoint>> =
        _tripWaypoints.asStateFlow()

    // ---------------------------------------------------------
    // CATALOG WAYPOINTS (DISCOVERY / AI / SEARCH)
    // ---------------------------------------------------------
    private val _catalogWaypoints =
        MutableStateFlow<List<CatalogWaypoint>>(emptyList())

    val catalogWaypoints: StateFlow<List<CatalogWaypoint>> =
        _catalogWaypoints.asStateFlow()

    // ---------------------------------------------------------
    // INIT
    // ---------------------------------------------------------
    fun attachTrip(tripId: Long) {

        activeTripId = tripId

        tripStateMachine =
            tripStateMachineFactory.create(tripId)

        viewModelScope.launch {
            tripStateMachine?.state?.collect { state ->
                tripStateFlow.value = state
            }
        }

        refreshTripWaypoints()
    }

    // ---------------------------------------------------------
    // TRIP WAYPOINTS
    // ---------------------------------------------------------
    fun refreshTripWaypoints() {
        val tripId = activeTripId ?: return

        viewModelScope.launch {
            _tripWaypoints.value =
                tripWaypointRepository.getTripWaypoints(tripId)
        }
    }

    fun addTripWaypoint(
        name: String,
        lat: Double,
        lng: Double
    ) {
        val tripId = activeTripId ?: return

        viewModelScope.launch {

            val now = System.currentTimeMillis()

            tripWaypointRepository.addWaypoint(
                TripWaypoint(
                    id = 0L,
                    tripId = tripId,
                    catalogId = null,
                    orderIndex = _tripWaypoints.value.size,
                    customName = name,
                    customLat = lat,
                    customLng = lng,
                    notes = null,
                    isPinned = false,
                    createdAt = now,
                    updatedAt = now
                )
            )

            refreshTripWaypoints()
        }
    }

    fun removeTripWaypoint(waypointId: Long) {
        viewModelScope.launch {
            tripWaypointRepository.removeWaypoint(waypointId)
            refreshTripWaypoints()
        }
    }

    // ---------------------------------------------------------
    // CATALOG SEARCH (AI / NEARBY / DISCOVERY)
    // ---------------------------------------------------------
    fun refreshNearbyWaypoints(lat: Double, lng: Double) {
        viewModelScope.launch {
            _catalogWaypoints.value =
                catalogRepository.findNearby(lat, lng)
        }
    }

    fun refreshNearbyByCategory(
        lat: Double,
        lng: Double,
        category: WaypointCategory
    ) {
        viewModelScope.launch {
            _catalogWaypoints.value =
                catalogRepository.findNearbyByCategory(
                    lat = lat,
                    lng = lng,
                    category = category
                )
        }
    }
}