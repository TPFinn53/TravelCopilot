
package com.example.travelcopilot.infra.speech

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.speech.RecognizerIntent
import android.speech.RecognitionListener
import android.speech.SpeechRecognizer
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import timber.log.Timber

class VoiceInputManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var recognizer: SpeechRecognizer? = null
    private var isListening = false
    private var generation = 0

    private fun requireMainThread() {
        check(Looper.myLooper() == Looper.getMainLooper()) {
            "SpeechRecognizer must be accessed on the main thread"
        }
    }

    fun startSingleShotRecognition(
        onSpeechStart: () -> Unit,
        onResult: (String) -> Unit,
        onError: (Int) -> Unit
    ) {
        requireMainThread()

        if (isListening) return

        // On-device recognition requires Android 12 or newer.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            Timber.e(
                "OfflineSTT: Android 12 or newer required"
            )
            onError(SpeechRecognizer.ERROR_CLIENT)
            return
        }

        // Verify that on-device recognition is available.
        val available =
            SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

        Timber.i(
            "OfflineSTT: On-device recognition available = $available"
        )

        if (!available) {
            Timber.e(
                "OfflineSTT: On-device recognition unavailable"
            )
            onError(SpeechRecognizer.ERROR_CLIENT)
            return
        }

        // Destroy any previous recognizer.
        recognizer?.destroy()
        recognizer = null

        // Create an explicitly on-device recognizer.
        // No fallback to online recognition is permitted.
        val r = try {
            SpeechRecognizer
                .createOnDeviceSpeechRecognizer(context)
                .also {
                    Timber.i(
                        "OfflineSTT: On-device recognizer created"
                    )
                }
        } catch (e: Exception) {
            Timber.e(
                e,
                "OfflineSTT: Unable to create on-device recognizer"
            )
            onError(SpeechRecognizer.ERROR_CLIENT)
            return
        }

        recognizer = r
        isListening = true

        val token = ++generation

        // Complete the current recognition session.
        fun finish(): Boolean {
            if (token != generation || !isListening) {
                return false
            }

            isListening = false
            recognizer = null

            r.destroy()

            Timber.d(
                "OfflineSTT: Recognition session released"
            )

            return true
        }

        r.setRecognitionListener(object : RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {
                if (token == generation && isListening) {
                    Timber.i(
                        "OfflineSTT: Ready for speech"
                    )
                }
            }

            override fun onBeginningOfSpeech() {
                if (token == generation && isListening) {
                    Timber.i(
                        "OfflineSTT: Speech detected"
                    )
                    onSpeechStart()
                }
            }

            override fun onRmsChanged(rmsdB: Float) = Unit

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() = Unit

            override fun onPartialResults(
                partialResults: Bundle?
            ) = Unit

            override fun onEvent(
                eventType: Int,
                params: Bundle?
            ) = Unit

            override fun onResults(results: Bundle?) {
                if (!finish()) return

                val text = results
                    ?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION
                    )
                    ?.firstOrNull()

                if (text.isNullOrBlank()) {
                    Timber.w(
                        "OfflineSTT: No recognition result"
                    )
                    onError(SpeechRecognizer.ERROR_NO_MATCH)
                } else {
                    Timber.i(
                        "OfflineSTT: Recognition SUCCESS: \"$text\""
                    )
                    onResult(text)
                }
            }

            override fun onError(error: Int) {
                if (!finish()) return

                Timber.w(
                    "OfflineSTT: Recognition error: %d",
                    error
                )

                onError(error)
            }
        })

        // Configure single-shot speech recognition.
        val intent = Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        ).apply {

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )

            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                Locale.getDefault().toLanguageTag()
            )

            putExtra(
                RecognizerIntent.EXTRA_MAX_RESULTS,
                1
            )
        }

        try {
            Timber.i(
                "OfflineSTT: Starting on-device recognition"
            )

            r.startListening(intent)

        } catch (e: Exception) {
            Timber.e(
                e,
                "OfflineSTT: startListening failed"
            )

            if (finish()) {
                onError(SpeechRecognizer.ERROR_CLIENT)
            }
        }
    }

    fun stopListening() {
        requireMainThread()

        // Invalidate callbacks from previous sessions.
        ++generation

        isListening = false

        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null

        Timber.d(
            "OfflineSTT: Recognition stopped"
        )
    }

    fun destroy() = stopListening()
}
