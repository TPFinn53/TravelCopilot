package com.example.travelcopilot.ai.provider

import com.example.travelcopilot.ai.prompt.PromptBundle
import com.example.travelcopilot.core.network.INetworkMonitor
import javax.inject.Inject

class AIProviderRouter @Inject constructor(
    private val online: OpenAIProvider,
    private val offline: OfflineAIProvider,
    private val networkMonitor: INetworkMonitor
) : IAIProvider {

    override suspend fun complete(prompt: PromptBundle): String {
        return if (networkMonitor.isOnline.value) {
            online.complete(prompt)
        } else {
            offline.complete(prompt)
        }
    }
}