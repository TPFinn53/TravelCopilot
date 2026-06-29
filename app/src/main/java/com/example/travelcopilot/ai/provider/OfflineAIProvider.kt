package com.example.travelcopilot.ai.provider

import com.example.travelcopilot.ai.prompt.PromptBundle
import javax.inject.Inject

class OfflineAIProvider @Inject constructor() : IAIProvider {

    override suspend fun complete(prompt: PromptBundle): String {
        return when {
            prompt.systemPrompt.contains("navigation") ->
                "Offline mode: navigation assistance limited"

            else ->
                "Offline mode: AI unavailable. Using cached guidance."
        }
    }
}