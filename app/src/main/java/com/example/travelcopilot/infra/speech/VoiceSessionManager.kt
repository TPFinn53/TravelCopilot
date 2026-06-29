package com.example.travelcopilot.infra.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import java.util.Locale

@Singleton
class VoiceSessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val textToSpeech: TextToSpeech
) {

    private val scope =
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var speechRecognizer: SpeechRecognizer? = null

    private var isListening = false
    private var isPaused = false

    /**
     * Callback for recognized speech text.
     */
    var onSpeechRecognized: ((String) -> Unit)? = null

    /**
     * Start continuous speech recognition.
     */
    fun startContinuousListening() {

        if (isListening) return
        if (!SpeechRecognizer.isRecognitionAvailable(context)) return

        isListening = true
        isPaused = false

        createSpeechRecognizer()
        startListeningSession()
    }

    /**
     * Pause listening without destroying session.
     */
    fun pauseContinuousListening() {
        isPaused = true
        speechRecognizer?.stopListening()
    }

    /**
     * Stop and fully release resources.
     */
    fun stopContinuousListening() {

        isListening = false
        isPaused = false

        speechRecognizer?.apply {
            stopListening()
            cancel()
            destroy()
        }

        speechRecognizer = null
    }

    // =========================================================
    // SPEECH RECOGNIZER SETUP
    // =========================================================

    private fun createSpeechRecognizer() {

        speechRecognizer?.destroy()

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)

        speechRecognizer?.setRecognitionListener(
            object : RecognitionListener {

                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit
                override fun onPartialResults(partialResults: Bundle?) = Unit
                override fun onEvent(eventType: Int, params: Bundle?) = Unit

                override fun onError(error: Int) {
                    if (!isListening || isPaused) return
                    restartListening()
                }

                override fun onResults(results: Bundle?) {

                    val matches =
                        results?.getStringArrayList(
                            SpeechRecognizer.RESULTS_RECOGNITION
                        )

                    val text = matches?.firstOrNull()

                    if (!text.isNullOrBlank()) {
                        onSpeechRecognized?.invoke(text)
                    }

                    if (isListening && !isPaused) {
                        restartListening()
                    }
                }
            }
        )
    }

    private fun startListeningSession() {

        val recognizer = speechRecognizer ?: return

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            putExtra(
                RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                true
            )

            putExtra(
                RecognizerIntent.EXTRA_CALLING_PACKAGE,
                context.packageName
            )

            putExtra(
                RecognizerIntent.EXTRA_MAX_RESULTS,
                3
            )

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault()
            )
        }

        recognizer.startListening(intent)
    }

    private fun restartListening() {

        scope.launch {
            speechRecognizer?.cancel()
            startListeningSession()
        }
    }

    // =========================================================
    // TEXT TO SPEECH (OPTIONAL USAGE)
    // =========================================================

    fun speak(text: String) {
        textToSpeech.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            "travelcopilot_tts"
        )
    }

    fun shutdown() {

        stopContinuousListening()
        scope.cancel()

        textToSpeech.stop()
        textToSpeech.shutdown()
    }
}