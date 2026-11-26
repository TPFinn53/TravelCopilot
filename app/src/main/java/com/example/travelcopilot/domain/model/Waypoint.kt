package com.example.travelcopilot.domain.model

/**
 * Domain waypoint model.
 *
 * This is the single waypoint representation used by:
 * - trip planning
 * - waypoint tracking
 * - navigation resolution
 * - AI trip context
 *
 * Room uses WaypointEntity.
 * This class contains no persistence concerns.
 */
data class Waypoint(

    /**
     * Database identifier
     */
    val id: Long = 0,

    /**
     * Owning trip
     */
    val tripId: Long,

    /**
     * Search/resolution query.
     *
     * Examples:
     * "Anytime Fitness Halifax"
     * "Acadia National Park"
     */
    val query: String,

    /**
     * User-visible display name.
     */
    val name: String = "",
    val description: String? = null,


    /**
     * Optional fixed coordinates.
     *
     * If present, resolver does not need external lookup.
     */
    val latitude: Double? = null,

    val longitude: Double? = null,

    /**
     * Optional Google Place identifier.
     */
    val placeId: String? = null,

    /**
     * Optional classification.
     */
    val category: WaypointCategory? = null,

    /**
     * Ordering inside trip route plan.
     */
    val orderIndex: Int = 0,

    /**
     * User marked as important.
     */
    val isPinned: Boolean = false

)