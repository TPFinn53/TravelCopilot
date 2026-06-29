package com.example.travelcopilot.domain.navigation

interface IWaypointResolver {
    suspend fun resolve(waypoint: Waypoint): ResolvedWaypoint?
}