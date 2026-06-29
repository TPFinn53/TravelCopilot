package com.example.travelcopilot.ai.provider

import com.example.travelcopilot.ai.client.OpenAiClient
import com.example.travelcopilot.ai.prompt.PromptBundle
import com.example.travelcopilot.ai.prompt.PromptRole
import com.example.travelcopilot.ai.prompt.toMessages
import com.example.travelcopilot.core.util.retry
import com.example.travelcopilot.domain.ai.CopilotResponseChunk
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject

class OpenAIProvider @Inject constructor(
    private val client: OpenAiClient
) : IAIProvider, IAIStreamingProvider {

    override suspend fun complete(
        prompt: PromptBundle
    ): String {

        val messages = mutableListOf<Map<String, String>>()

        // =====================================================
        // System Prompt
        // =====================================================

        messages += mapOf(
            "role" to "system",
            "content" to prompt.systemPrompt
        )

        // =====================================================
        // Conversation History
        // =====================================================

        prompt.messages.forEach { message ->

            messages += mapOf(
                "role" to when (message.role) {

                    PromptRole.SYSTEM ->
                        "system"

                    PromptRole.USER ->
                        "user"

                    PromptRole.ASSISTANT ->
                        "assistant"
                },

                "content" to message.content
            )
        }

        // =====================================================
        // OpenAI Call (with retry + network safety)
        // =====================================================

        return retry {
            client.complete(messages)
        }
    }
    override fun stream(
        prompt: PromptBundle
    ): Flow<CopilotResponseChunk> = callbackFlow {

        client.streamCompletion(

            messages = prompt.toMessages(),

            onToken = { token ->

                trySend(
                    CopilotResponseChunk.Token(token)
                )
            },

            onDone = {

                trySend(
                    CopilotResponseChunk.Complete("")
                )

                close()
            },

            onError = { throwable ->

                trySend(
                    CopilotResponseChunk.Error(
                        throwable.message ?: "AI error"
                    )
                )

                close(throwable)
            }
        )

        awaitClose {}
    }
}