package com.example.travelcopilot.domain.waypoint

import com.example.travelcopilot.domain.model.Waypoint

/**
 * Business rules for waypoint handling.
 *
 * Domain-only.
 *
 * Does not:
 * - access Room
 * - call Google Maps
 * - resolve locations
 * - perform navigation
 *
 * Responsibilities:
 * - validate waypoint data
 * - enforce waypoint constraints
 * - provide domain decisions
 */
object WaypointRules {
    const val MAX_ROUTE_WAYPOINTS = 8

    fun canAddWaypoint(
        count: Int
    ): Boolean =
        count < MAX_ROUTE_WAYPOINTS
}