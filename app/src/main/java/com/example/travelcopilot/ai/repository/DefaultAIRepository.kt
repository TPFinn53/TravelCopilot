package com.example.travelcopilot.ai.repository

import com.example.travelcopilot.ai.prompt.PromptBundle
import com.example.travelcopilot.ai.provider.IAIProvider
import com.example.travelcopilot.ai.provider.IAIStreamingProvider
import com.example.travelcopilot.ai.provider.OfflineAIProvider
import com.example.travelcopilot.core.network.INetworkMonitor
import com.example.travelcopilot.domain.ai.CopilotResponseChunk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OnlineAI

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OfflineAI

@Singleton
class DefaultAIRepository @Inject constructor(

    private val streamingProvider: IAIStreamingProvider,

    private val offlineProvider: OfflineAIProvider,

    private val networkMonitor: INetworkMonitor

) : IAIRepository {

    override fun execute(
        prompt: PromptBundle
    ): Flow<CopilotResponseChunk> = flow {

        if (!networkMonitor.isOnline.value) {

            emit(
                CopilotResponseChunk.Complete(
                    offlineProvider.complete(prompt)
                )
            )

            return@flow
        }

        streamingProvider
            .stream(prompt)
            .collect(::emit)
    }
}