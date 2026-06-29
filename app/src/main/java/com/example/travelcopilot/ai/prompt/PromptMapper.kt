package com.example.travelcopilot.ai.prompt

fun PromptBundle.toMessages(): List<Map<String, String>> {

    val messages = mutableListOf<Map<String, String>>()

    // System prompt

    messages += mapOf(
        "role" to "system",
        "content" to systemPrompt
    )

    // Conversation history

    messages += this.messages.map {

        mapOf(

            "role" to when (it.role) {

                PromptRole.SYSTEM ->
                    "system"

                PromptRole.USER ->
                    "user"

                PromptRole.ASSISTANT ->
                    "assistant"
            },

            "content" to it.content
        )
    }

    return messages
}