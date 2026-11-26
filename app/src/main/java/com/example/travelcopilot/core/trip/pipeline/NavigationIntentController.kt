package com.example.travelcopilot.core.trip.pipeline

class NavigationIntentController {

    private var state = NavigationIntentState()

    fun setNavigating(value: Boolean) {
        state = state.copy(isNavigating = value)
    }

    fun enterManeuverWindow() {
        state = state.copy(
            inManeuverWindow = true,
            lastManeuverTime = System.currentTimeMillis()
        )
    }

    fun exitManeuverWindow() {
        state = state.copy(inManeuverWindow = false)
    }

    fun shouldAllowReplan(reason: String): Boolean {

        if (!state.isNavigating) return false

        if (state.inManeuverWindow) return false

        // prevent repeat identical corrections
        if (state.lastReplanReason == reason) return false

        state = state.copy(lastReplanReason = reason)

        return true
    }

    fun state(): NavigationIntentState = state
}