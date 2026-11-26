package com.example.travelcopilot.viewmodel.waypoints

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.domain.model.CatalogWaypoint
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.model.WaypointCategory
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.repository.IWaypointCatalogRepository
import com.example.travelcopilot.domain.waypoints.IWaypointRepository
import com.example.travelcopilot.domain.state.ITripStateMachine
import com.example.travelcopilot.domain.state.ITripStateMachineFactory
import com.example.travelcopilot.domain.state.TripState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WaypointViewModel @Inject constructor(
    private val tripStateMachineFactory: ITripStateMachineFactory,
    private val tripRepository: ITripRepository,
    private val waypointRepository: IWaypointRepository,
    private val catalogRepository: IWaypointCatalogRepository
) : ViewModel() {


    private var tripStateMachine: ITripStateMachine? = null

    private var activeTripId: Long? = null


    // =========================================================
    // TRIP STATE
    // =========================================================
    private val _tripState =
        MutableStateFlow<TripState>(TripState.Idle)

    val tripState: StateFlow<TripState> =
        _tripState.asStateFlow()

    // =========================================================
    // ACTIVE TRIP
    // =========================================================
    val activeTrip: StateFlow<Trip?> =
        tripRepository.observeActiveTrip()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                null
            )


    // =========================================================
    // UNIFIED WAYPOINTS
    // =========================================================

    private val _waypoints =
        MutableStateFlow<List<Waypoint>>(emptyList())

    val waypoints: StateFlow<List<Waypoint>> =
        _waypoints.asStateFlow()



    // =========================================================
    // CATALOG DISCOVERY
    // =========================================================

    private val _catalogWaypoints =
        MutableStateFlow<List<CatalogWaypoint>>(emptyList())

    val catalogWaypoints: StateFlow<List<CatalogWaypoint>> =
        _catalogWaypoints.asStateFlow()

    // =========================================================
    // ATTACH TRIP
    // =========================================================

    fun attachTrip(tripId: Long) {

        activeTripId = tripId

        tripStateMachine =
            tripStateMachineFactory.create(tripId)

        viewModelScope.launch {

            tripStateMachine!!
                .state
                .collect { state ->
                    _tripState.value = state
                }
        }

        refreshWaypoints()
    }


    // =========================================================
    // LOAD WAYPOINTS
    // =========================================================

    fun refreshWaypoints() {

        val tripId = activeTripId ?: return

        viewModelScope.launch {

            _waypoints.value =
                waypointRepository.getWaypoints(tripId)
        }
    }



    // =========================================================
    // ADD WAYPOINT
    // =========================================================

    fun addWaypoint(
        query: String,
        name: String = "",
        latitude: Double? = null,
        longitude: Double? = null
    ) {

        val tripId = activeTripId ?: return

        viewModelScope.launch {

            waypointRepository.insert(

                Waypoint(
                    id = 0,
                    tripId = tripId,
                    query = query,
                    name = name,
                    latitude = latitude,
                    longitude = longitude,
                    category = null,
                    orderIndex = _waypoints.value.size,
                    isPinned = false
                )
            )

            refreshWaypoints()
        }
    }



    // =========================================================
    // REMOVE WAYPOINT
    // =========================================================

    fun removeWaypoint(
        waypointId: Long
    ) {

        viewModelScope.launch {

            waypointRepository.delete(
                waypointId
            )

            refreshWaypoints()
        }
    }



    // =========================================================
    // CATALOG SEARCH
    // =========================================================

    fun refreshNearbyWaypoints(
        lat: Double,
        lng: Double
    ) {

        viewModelScope.launch {

            _catalogWaypoints.value =
                catalogRepository.findNearby(
                    lat,
                    lng
                )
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