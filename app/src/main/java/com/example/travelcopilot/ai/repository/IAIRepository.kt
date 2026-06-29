package com.example.travelcopilot.ai.repository

import com.example.travelcopilot.ai.prompt.PromptBundle
import com.example.travelcopilot.domain.ai.CopilotResponseChunk
import kotlinx.coroutines.flow.Flow

interface IAIRepository {

    fun execute(
        prompt: PromptBundle
    ): Flow<CopilotResponseChunk>
}