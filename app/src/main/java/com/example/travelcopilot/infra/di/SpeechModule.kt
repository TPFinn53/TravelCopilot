package com.example.travelcopilot.infra.di

import com.example.travelcopilot.infra.speech.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SpeechModule {

    @Binds
    @Singleton
    abstract fun bindWakeWordDetector(
        impl: SherpaOnnxWakeWordDetector
    ): WakeWordDetector
}
