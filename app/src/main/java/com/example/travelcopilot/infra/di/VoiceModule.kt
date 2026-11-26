package com.example.travelcopilot.infra.di

import com.example.travelcopilot.domain.voice.IVoiceSessionManager
import com.example.travelcopilot.infra.voice.VoiceSessionManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class VoiceBindingModule {

    @Binds
    @Singleton
    abstract fun bindVoiceSessionManager(
        manager: VoiceSessionManager
    ): IVoiceSessionManager
}