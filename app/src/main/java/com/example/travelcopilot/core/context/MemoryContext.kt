package com.example.travelcopilot.core.context

import com.example.travelcopilot.domain.model.ChatMessage
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.data.local.MemoryItem

data class MemoryContext(
    val recentEvents: List<TripEvent>,
    val recentMessages: List<ChatMessage>,
    val relevantMemories: List<MemoryItem>,
    val lastAiResponseTime: Long?
)
