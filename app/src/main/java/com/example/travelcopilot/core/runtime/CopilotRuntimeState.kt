package com.example.travelcopilot.core.runtime

import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.domain.model.Trip

data class CopilotRuntimeState(
    val trip: Trip? = null,
    val state: TripState = TripState.Idle,
    val isTrackingEnabled: Boolean = false,
    val voiceMode: VoiceMode = VoiceMode.OFF,
    val notification: String = "Idle"
)
