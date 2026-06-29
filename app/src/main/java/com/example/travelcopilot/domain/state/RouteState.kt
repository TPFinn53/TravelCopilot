package com.example.travelcopilot.domain.state

import com.example.travelcopilot.domain.route.Route

data class RouteState(
    val activeRoute: Route? = null,
    val currentLegIndex: Int = 0,
    val etaSeconds: Long = 0,
    val distanceRemainingMeters: Float = 0f
) {
    companion object {
        val Empty = RouteState()
    }
}