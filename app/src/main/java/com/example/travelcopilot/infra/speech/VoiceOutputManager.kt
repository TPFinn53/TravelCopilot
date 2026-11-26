package com.example.travelcopilot.infra.speech

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.travelcopilot.core.voice.VoiceState
import com.example.travelcopilot.core.voice.VoiceStateHolder
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "OfflineTTS"

@Singleton
class VoiceOutputManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioManager: AudioManager,
    private val voiceStateHolder: VoiceStateHolder
) {

    private val mainHandler = Handler(Looper.getMainLooper())

    private var tts: TextToSpeech? = null
    private var isReady = false
    private var offlineVoice: Voice? = null
    private var pendingText: String? = null
    private var initializationFinished = false

    private var focusRequest: AudioFocusRequest? = null
    private var activeUtteranceId: String? = null

    private val playbackAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

    init {
        mainHandler.post {
            initializeTts()
        }
    }

    private fun initializeTts() {
        Log.i(TAG, "Initializing engine")
        tts = TextToSpeech(context) { status ->
            mainHandler.post {
                handleInitialization(status)
            }
        }
    }

    private fun handleInitialization(status: Int) {
        initializationFinished = true
        if (status != TextToSpeech.SUCCESS) {
            Log.e(TAG, "Initialization failed: $status")
            pendingText = null
            return
        }

        val engine = tts ?: return
        Log.i(TAG, "Engine initialized")

        val selectedVoice = selectOfflineVoice(engine)
        if (selectedVoice == null) {
            Log.e(TAG, "No suitable installed offline voice")
            pendingText = null
            return
        }

        val result = engine.setVoice(selectedVoice)
        if (result != TextToSpeech.SUCCESS) {
            Log.e(TAG, "Unable to select offline voice")
            pendingText = null
            return
        }

        val actualVoice = engine.voice
        if (actualVoice == null ||
            actualVoice.isNetworkConnectionRequired ||
            actualVoice.name != selectedVoice.name
        ) {
            Log.e(TAG, "Offline voice verification failed")
            pendingText = null
            return
        }

        offlineVoice = actualVoice
        engine.setAudioAttributes(playbackAttributes)
        setupProgressListener(engine)
        isReady = true

        Log.i(TAG, "Selected voice = ${actualVoice.name}")
        Log.i(TAG, "Locale = ${actualVoice.locale}")
        Log.i(TAG, "Network required = ${actualVoice.isNetworkConnectionRequired}")
        Log.i(TAG, "Ready for offline speech")

        // TEMPORARY OFFLINE TTS TEST
        speak("Hello. I am Scout, your offline road trip companion.")

        val text = pendingText
        pendingText = null
        if (text != null) {
            speakInternal(text)
        }
    }

    private fun selectOfflineVoice(engine: TextToSpeech): Voice? {
        val preferredLocale = Locale.getDefault()
        val voices = engine.voices.orEmpty()
        val offlineVoices = voices.filter { voice ->
            !voice.isNetworkConnectionRequired &&
                    voice.locale.language == preferredLocale.language &&
                    !voice.features.orEmpty().contains(
                        TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED
                    )
        }

        Log.i(TAG, "Offline voices found = ${offlineVoices.size}")
        offlineVoices.forEach { voice ->
            Log.d(TAG, "Voice=${voice.name}, locale=${voice.locale}, quality=${voice.quality}, latency=${voice.latency}")
        }

        return offlineVoices.sortedWith(
            compareByDescending<Voice> {
                it.locale == preferredLocale
            }.thenByDescending {
                it.quality
            }.thenBy {
                it.latency
            }.thenBy {
                it.name
            }
        ).firstOrNull()
    }

    private fun setupProgressListener(engine: TextToSpeech) {
        engine.setOnUtteranceProgressListener(
            object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    mainHandler.post {
                        if (utteranceId != null && utteranceId == activeUtteranceId) {
                            voiceStateHolder.setState(VoiceState.SPEAKING)
                            Log.i(TAG, "Speech started")
                        }
                    }
                }

                override fun onDone(utteranceId: String?) {
                    mainHandler.post {
                        finishUtterance(utteranceId)
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    mainHandler.post {
                        Log.e(TAG, "Speech error")
                        finishUtterance(utteranceId)
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    mainHandler.post {
                        Log.e(TAG, "Error code = $errorCode")
                        finishUtterance(utteranceId)
                    }
                }

                override fun onStop(utteranceId: String?, interrupted: Boolean) {
                    mainHandler.post {
                        finishUtterance(utteranceId)
                    }
                }
            }
        )
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        mainHandler.post {
            if (!isReady) {
                if (!initializationFinished) {
                    pendingText = text
                    Log.w(TAG, "Waiting for initialization")
                } else {
                    Log.e(TAG, "Offline speech unavailable")
                }
                return@post
            }
            speakInternal(text)
        }
    }

    private fun speakInternal(text: String) {
        val engine = tts ?: return
        val selectedVoice = offlineVoice ?: return

        if (engine.setVoice(selectedVoice) != TextToSpeech.SUCCESS) {
            Log.e(TAG, "Unable to restore offline voice")
            return
        }

        val actualVoice = engine.voice
        if (actualVoice == null ||
            actualVoice.isNetworkConnectionRequired ||
            actualVoice.name != selectedVoice.name
        ) {
            Log.e(TAG, "Speech blocked: offline voice verification failed")
            return
        }

        if (!requestAudioFocus()) {
            Log.w(TAG, "Speech blocked: audio focus denied")
            return
        }

        val utteranceId = "COPILOT_TTS_${UUID.randomUUID()}"
        activeUtteranceId = utteranceId
        voiceStateHolder.setState(VoiceState.SPEAKING)

        Log.i(TAG, "Speaking with ${actualVoice.name}")
        val result = engine.speak(
            text,
            TextToSpeech.QUEUE_FLUSH,
            null,
            utteranceId
        )

        if (result != TextToSpeech.SUCCESS) {
            Log.e(TAG, "speak() failed: $result")
            finishUtterance(utteranceId)
        }
    }

    private fun finishUtterance(utteranceId: String?) {
        if (utteranceId == null || utteranceId != activeUtteranceId) return
        activeUtteranceId = null
        voiceStateHolder.setState(VoiceState.IDLE)
        abandonAudioFocus()
        Log.i(TAG, "Speech session completed")
    }

    private fun requestAudioFocus(): Boolean {
        if (focusRequest != null) return true
        val request = AudioFocusRequest.Builder(
            AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
        )
            .setAudioAttributes(playbackAttributes)
            .setAcceptsDelayedFocusGain(false)
            .setOnAudioFocusChangeListener(
                { focusChange ->
                    when (focusChange) {
                        AudioManager.AUDIOFOCUS_LOSS,
                        AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                            stopInternal()
                        }
                    }
                },
                mainHandler
            )
            .build()

        val result = audioManager.requestAudioFocus(request)
        if (result != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            return false
        }
        focusRequest = request
        return true
    }

    private fun abandonAudioFocus() {
        focusRequest?.let {
            audioManager.abandonAudioFocusRequest(it)
        }
        focusRequest = null
    }

    fun stop() {
        mainHandler.post {
            stopInternal()
        }
    }

    private fun stopInternal() {
        pendingText = null
        val wasSpeaking = activeUtteranceId != null
        activeUtteranceId = null
        tts?.stop()
        if (wasSpeaking) {
            voiceStateHolder.setState(VoiceState.IDLE)
        }
        abandonAudioFocus()
        Log.d(TAG, "Speech stopped")
    }
}
