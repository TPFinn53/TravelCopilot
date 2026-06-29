package com.example.travelcopilot.infra.copilot

import com.example.travelcopilot.domain.ai.CopilotRequest
import com.example.travelcopilot.domain.ai.CopilotResponseChunk
import kotlinx.coroutines.flow.Flow

interface CopilotEngine {

    suspend fun ask(
        request: CopilotRequest
    ): Flow<CopilotResponseChunk>

    fun cancel()
}