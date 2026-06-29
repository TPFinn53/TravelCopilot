package com.example.travelcopilot.ai.provider

import com.example.travelcopilot.ai.prompt.PromptBundle
import com.example.travelcopilot.domain.ai.CopilotResponseChunk
import kotlinx.coroutines.flow.Flow

interface IAIProvider {

    suspend fun complete(
        prompt: PromptBundle
    ): String
}
interface IAIStreamingProvider {

    fun stream(
        prompt: PromptBundle
    ): Flow<CopilotResponseChunk>
}