package com.example.travelcopilot.domain.ai

sealed interface CopilotResponseChunk {

    data class Token(
        val text: String
    ) : CopilotResponseChunk

    data class Complete(
        val response: String
    ) : CopilotResponseChunk

    data class Error(
        val message: String
    ) : CopilotResponseChunk
}