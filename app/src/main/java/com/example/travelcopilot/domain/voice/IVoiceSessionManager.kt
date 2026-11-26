package com.example.travelcopilot.domain.voice

interface IVoiceSessionManager {
    var onSpeechRecognized: ((String) -> Unit)?

    fun startListening()

    fun stopListening()

    fun pauseListening()

    fun speak(text: String)
}