package com.example.travelcopilot.ai.memory

import com.example.travelcopilot.ai.prompt.PromptRole

data class TripConversationTurn(
    val role: PromptRole,
    val content: String,
    val timestamp: Long
)