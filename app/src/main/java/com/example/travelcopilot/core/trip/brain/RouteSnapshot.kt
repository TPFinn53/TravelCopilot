package com.example.travelcopilot.core.trip.brain

data class RouteSnapshot(
    val distanceToRouteMeters: Double,
    val currentSegmentIndex: Int = 0
)