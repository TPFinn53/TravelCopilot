package com.example.travelcopilot.infra.di

import com.example.travelcopilot.ai.provider.IAIProvider
import com.example.travelcopilot.ai.provider.OfflineAIProvider
import com.example.travelcopilot.ai.provider.OpenAIProvider
import com.example.travelcopilot.ai.repository.OfflineAI
import com.example.travelcopilot.ai.repository.OnlineAI
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AIProviderModule {

    @Provides
    @Singleton
    @OnlineAI
    fun provideOnlineAI(
        provider: OpenAIProvider
    ): IAIProvider = provider

    @Provides
    @Singleton
    @OfflineAI
    fun provideOfflineAI(
        provider: OfflineAIProvider
    ): IAIProvider = provider
}