package com.example.travelcopilot.viewmodel.map

sealed class MapEvent {

    // =========================================================
    // Camera / Follow Mode
    // =========================================================

    data class ToggleFollowMode(
        val enabled: Boolean
    ) : MapEvent()

    data object CenterOnCurrentLocation : MapEvent()

    // =========================================================
    // Route Replay
    // =========================================================

    data object StartReplay : MapEvent()

    data object PauseReplay : MapEvent()

    data object StopReplay : MapEvent()

    data class SeekReplayPosition(
        val index: Int
    ) : MapEvent()

    // =========================================================
    // Waypoints
    // =========================================================

    data class AddWaypoint(
        val tripId: Long,
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val orderIndex: Int,
        val category: String? = null,
        val notes: String? = null
    ) : MapEvent()

    data class RemoveWaypoint(
        val waypointId: Long
    ) : MapEvent()

    data class SelectWaypoint(
        val waypointId: Long
    ) : MapEvent()

    // =========================================================
    // Map Interaction
    // =========================================================

    data class OnMapLongPress(
        val latitude: Double,
        val longitude: Double
    ) : MapEvent()

    data class OnMarkerSelected(
        val markerId: String
    ) : MapEvent()
}