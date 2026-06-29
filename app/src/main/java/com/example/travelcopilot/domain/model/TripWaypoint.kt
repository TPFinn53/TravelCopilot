package com.example.travelcopilot.domain.model

data class TripWaypoint(

    // Trip waypoint identity
    val id: Long,

    // Owning trip
    val tripId: Long,

    // Reference to catalog waypoint
    // Null when user creates a completely custom stop.
    val catalogId: Long?,

    // Ordering within itinerary
    val orderIndex: Int,

    // Optional overrides
    // If null, resolver uses catalog values.
    val customName: String? = null,
    val customLat: Double? = null,
    val customLng: Double? = null,

    // Metadata
    val notes: String? = null,
    val isPinned: Boolean = false,

    val createdAt: Long,
    val updatedAt: Long
)
