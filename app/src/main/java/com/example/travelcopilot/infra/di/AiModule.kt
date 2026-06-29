package com.example.travelcopilot.infra.di

import com.example.travelcopilot.core.context.ContextProvider
import com.example.travelcopilot.core.engine.CopilotEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    // =========================================================
    // COPILOT ENGINE
    // =========================================================

    @Provides
    @Singleton
    fun provideCopilotEngine(): CopilotEngine {
        return CopilotEngine()
    }
}