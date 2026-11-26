package com.example.travelcopilot.domain.model

import com.example.travelcopilot.domain.event.TripEventType

sealed class CopilotEvent {

    // 🔊 Voice
    data class Speak(val text: String) : CopilotEvent()
    data class SpeakPartial(val text: String) : CopilotEvent()
    object StopSpeaking : CopilotEvent()

    // 💬 Conversation
    data class UserMessage(val text: String) : CopilotEvent()
    data class AssistantPartial(val text: String) : CopilotEvent()
    data class AssistantMessage(val text: String) : CopilotEvent()
    
    // 🗺️ Navigation & Actions
    data class NavigateTo(val destination: String) : CopilotEvent()
    data class TripAction(val type: TripEventType) : CopilotEvent()
    data class TripLog(val tripId: Long, val type: String, val data: String?) : CopilotEvent()
    
    object Cancel : CopilotEvent()
}
