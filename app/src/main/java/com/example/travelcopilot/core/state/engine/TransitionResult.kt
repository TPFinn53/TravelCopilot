package com.example.travelcopilot.core.state.engine

import com.example.travelcopilot.domain.state.TripState

/**
 * ============================================================
 * TRANSITION RESULT
 * ============================================================
 */

sealed class TransitionResult {

    data class Success(
        val newState: TripState
    ) : TransitionResult()

    data class Rejected(
        val reason: String
    ) : TransitionResult()
}