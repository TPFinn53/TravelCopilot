package com.example.travelcopilot.infra.speech

import android.os.Bundle
import android.speech.RecognitionListener
import android.util.Log

open class SimpleRecognitionListener : RecognitionListener {

    override fun onResults(results: Bundle?) {
        // To be overridden
    }

    override fun onError(error: Int) {
        Log.e("Speech", "Error: $error")
    }

    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}
}
