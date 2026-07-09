package com.example.travelcopilot.domain.navigation

import com.example.travelcopilot.domain.model.Waypoint

interface IWaypointResolver {
    suspend fun resolve(waypoint: Waypoint): ResolvedWaypoint?
}