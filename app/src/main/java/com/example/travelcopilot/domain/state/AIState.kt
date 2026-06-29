package com.example.travelcopilot.domain.state

sealed class AIState {

    data object Idle : AIState()

    data object Thinking : AIState()

    data object Responding : AIState()

    data object Error : AIState()
}
