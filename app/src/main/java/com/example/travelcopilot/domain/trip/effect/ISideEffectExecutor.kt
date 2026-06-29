package com.example.travelcopilot.domain.trip.effect

import com.example.travelcopilot.domain.trip.effect.SideEffect

interface ISideEffectExecutor {

    suspend fun execute(
        effect: SideEffect
    )
}