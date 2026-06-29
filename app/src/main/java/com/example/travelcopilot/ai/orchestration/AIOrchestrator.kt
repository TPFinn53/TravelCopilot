package com.example.travelcopilot.ai.orchestration

import com.example.travelcopilot.ai.memory.TripAIContextBuilder
import com.example.travelcopilot.ai.provider.IAIProvider
import com.example.travelcopilot.ai.prompt.PromptAssembler

class AIOrchestrator(
    private val contextBuilder: TripAIContextBuilder,
    private val provider: IAIProvider
) {

    suspend fun respond(
        tripId: Long,
        userMessage: String
    ): String {

        val context =
            contextBuilder.build(tripId)

        val prompt =
            PromptAssembler.assemble(
                context,
                userMessage
            )

        return provider.complete(prompt)
    }
}