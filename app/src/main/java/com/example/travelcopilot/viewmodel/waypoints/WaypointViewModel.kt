package com.example.travelcopilot.viewmodel.waypoints

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.core.state.TripStateMachine
import com.example.travelcopilot.core.state.TripStateMachineFactory
import com.example.travelcopilot.domain.model.CatalogWaypoint
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.model.WaypointCategory
import com.example.travelcopilot.domain.repository.IWaypointCatalogRepository
import com.example.travelcopilot.domain.repository.IWaypointRepository
import com.example.travelcopilot.domain.state.TripState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WaypointViewModel @Inject constructor(
    private val tripStateMachineFactory: TripStateMachineFactory,
    private val tripRepository: com.example.travelcopilot.data.repository.TripRepository,
    private val waypointRepository: IWaypointRepository,
    private val catalogRepository: IWaypointCatalogRepository
) : ViewModel() {


    private var tripStateMachine: TripStateMachine? = null

    private var activeTripId: Long? = null


    // =========================================================
    // TRIP STATE BRIDGE
    // =========================================================

    private val tripStateFlow =
        MutableStateFlow<TripState>(TripState.Idle)


    val activeTrip: StateFlow<Trip?> =
        combine(
            tripRepository.observeActiveTrip(),
            tripStateFlow
        ) { trip, state ->

            val active =
                state is TripState.Active ||
                        state is TripState.Paused ||
                        state is TripState.Resuming

            if (active) trip else null

        }.stateIn(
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

            tripStateMachine
                ?.state
                ?.collect { state ->

                    tripStateFlow.value = state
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