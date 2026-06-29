package com.example.travelcopilot.infra.di

import android.content.Context
import android.speech.tts.TextToSpeech
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.Locale
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object VoiceModule {

    // =========================================================
    // TEXT TO SPEECH (ONLY THING NEEDED HERE)
    // =========================================================

    @Provides
    @Singleton
    fun provideTextToSpeech(
        @ApplicationContext context: Context
    ): TextToSpeech {

        return TextToSpeech(context) { status ->
            // no-op init callback
        }.apply {
            language = Locale.US
        }
    }
}