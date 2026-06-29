package com.example.travelcopilot.ai.memory

data class TripAIContext(
    val tripId: Long,

    val lifecycleState: String,

    val locationSummary: String?,

    val recentEvents: List<String>,

    val recentConversation: List<TripConversationTurn>,

    val totalDistanceMeters: Double,

    val lastUpdatedAt: Long
)