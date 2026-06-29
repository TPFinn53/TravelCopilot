package com.example.travelcopilot.ai.prompt

data class PromptBundle(
    val systemPrompt: String,
    val messages: List<PromptMessage>
)
data class PromptMessage(
    val role: PromptRole,
    val content: String
)

enum class PromptRole {
    SYSTEM,
    USER,
    ASSISTANT
}
