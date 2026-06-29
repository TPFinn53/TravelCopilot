package com.example.travelcopilot.domain.ai

data class CopilotRequest(

    val tripId: String,

    val userInput: String,

    val locationSummary: String?,

    val activeWaypoint: String?,

    val isDriving: Boolean,

    val timestamp: Long
)
