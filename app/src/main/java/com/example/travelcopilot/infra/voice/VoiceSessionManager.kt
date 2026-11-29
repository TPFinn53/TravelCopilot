package com.example.travelcopilot.infra.voice

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import com.example.travelcopilot.core.voice.VoiceState
import com.example.travelcopilot.core.voice.VoiceStateHolder
import com.example.travelcopilot.domain.voice.IVoiceSessionManager
import com.example.travelcopilot.infra.speech.AudioCaptureManager
import com.example.travelcopilot.infra.speech.VoiceInputManager
import com.example.travelcopilot.infra.speech.VoiceOutputManager
import com.example.travelcopilot.infra.speech.WakeWordDetector
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class VoiceSessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val voiceOutputManager: VoiceOutputManager,
    private val audioCaptureManager: AudioCaptureManager,
    private val wakeWordDetector: WakeWordDetector,
    private val voiceInputManager: VoiceInputManager,
    private val voiceStateHolder: VoiceStateHolder
) : IVoiceSessionManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val transitionMutex = Mutex()
    private var isActive = false
    private var isPaused = false
    private var recognitionInProgress = false
    private var conversationInProgress = false
    private var conversationCounter = 0L
    private var activeConversationId: Long? = null
    private var generation = 0
    private var shutdownRequested = false
    override var onSpeechRecognized: ((String) -> Unit)? = null

    init {
        Log.i("TravelCopilotVoice", "VoiceSessionManager: Initialized")
        scope.launch {
            wakeWordDetector.wakeWordDetected.collect {
                if (!isActive || isPaused || recognitionInProgress || conversationInProgress || shutdownRequested) return@collect
                recognitionInProgress = true
                val token = generation
                launch { handleWakeWordDetected(token) }
            }
        }
    }

    private suspend fun handleWakeWordDetected(token: Int) {
        transitionMutex.withLock {
            if (!sessionValid(token)) {
                recognitionInProgress = false
                return@withLock
            }
            try {
                // Wait for AudioRecord.stop() and release() before using SpeechRecognizer.
                audioCaptureManager.stopCaptureAndAwait()
                if (!sessionValid(token)) {
                    recognitionInProgress = false
                    return@withLock
                }
                Log.i("TravelCopilotVoice", "Wake word DETECTED - Starting recording session")
                playAcknowledgmentBeep()
                voiceStateHolder.setState(VoiceState.LISTENING)
                voiceInputManager.startSingleShotRecognition(
                    onSpeechStart = {
                        Log.i("TravelCopilotVoice", "Speech recognition started")
                    },
                    onResult = { text ->
                        scope.launch { finishRecognition(token, text, null) }
                    },
                    onError = { error ->
                        scope.launch { finishRecognition(token, null, error) }
                    }
                )
            } catch (e: Exception) {
                if (e !is CancellationException) {
                    Timber.e(e, "VoiceSessionManager: failed to start recognition")
                    recognitionInProgress = false
                    voiceStateHolder.setState(VoiceState.IDLE)
                    if (sessionValid(token)) audioCaptureManager.startCaptureAndAwait()
                } else throw e
            }
        }
    }

    private suspend fun finishRecognition(token: Int, text: String?, error: Int?) {
        transitionMutex.withLock {
            if (!sessionValid(token) || !recognitionInProgress) return@withLock
            recognitionInProgress = false
            if (!text.isNullOrBlank()) {
                Log.i("TravelCopilotVoice", "Recognition SUCCESS: \"$text\"")
                val callback = onSpeechRecognized
                if (callback != null) {
                    conversationInProgress = true
                    activeConversationId = ++conversationCounter
                    voiceStateHolder.setState(VoiceState.PROCESSING)
                    try {
                        Log.i("TravelCopilotVoice", "Microphone suspended for conversation")
                        callback.invoke(text)
                        return@withLock
                    } catch (e: Exception) {
                        conversationInProgress = false
                        activeConversationId = null
                        if (e is CancellationException) throw e
                        Timber.e(e, "Command callback failed")
                    }
                }
            } else {
                Log.i("TravelCopilotVoice", "Recognition ERROR or SILENCE (code: $error)")
            }
            if (sessionValid(token)) {
                voiceStateHolder.setState(VoiceState.IDLE)
                audioCaptureManager.startCaptureAndAwait()
            }
        }
    }

    fun currentConversationId(): Long? = activeConversationId

    fun isConversationCurrent(conversationId: Long): Boolean =
        isActive && !isPaused && !shutdownRequested &&
                conversationInProgress && activeConversationId == conversationId

    fun completeConversation(conversationId: Long) {
        scope.launch {
            transitionMutex.withLock {
                if (!isConversationCurrent(conversationId)) return@withLock
                conversationInProgress = false
                activeConversationId = null
                voiceStateHolder.setState(VoiceState.IDLE)
                try {
                    audioCaptureManager.startCaptureAndAwait()
                    Log.i("TravelCopilotVoice", "Conversation completed - microphone resumed")
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    Timber.e(e, "Failed to resume microphone")
                }
            }
        }
    }

    private fun sessionValid(token: Int) =
        token == generation && isActive && !isPaused && !shutdownRequested

    private fun playAcknowledgmentBeep() {
        try {
            val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
            tone.startTone(ToneGenerator.TONE_PROP_ACK, 150)
            scope.launch(Dispatchers.IO) {
                delay(500)
                tone.release()
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to play wake-word beep")
        }
    }

    override fun startListening() {
        if (shutdownRequested || (isActive && !isPaused)) return
        Log.i("TravelCopilotVoice", "Voice system START")
        isActive = true
        isPaused = false
        ++generation
        val token = generation
        scope.launch {
            transitionMutex.withLock {
                if (sessionValid(token) && !recognitionInProgress && !conversationInProgress) {
                    audioCaptureManager.startCaptureAndAwait()
                }
            }
        }
    }

    override fun stopListening() {
        Log.i("TravelCopilotVoice", "Voice system STOP")
        isActive = false
        isPaused = false
        ++generation
        recognitionInProgress = false
        conversationInProgress = false
        activeConversationId = null
        voiceOutputManager.stop()
        voiceInputManager.stopListening()
        voiceStateHolder.setState(VoiceState.IDLE)
        scope.launch {
            transitionMutex.withLock { audioCaptureManager.stopCaptureAndAwait() }
        }
    }

    override fun pauseListening() {
        Log.i("TravelCopilotVoice", "Voice system PAUSE")
        isPaused = true
        ++generation
        recognitionInProgress = false
        conversationInProgress = false
        activeConversationId = null
        voiceOutputManager.stop()
        voiceInputManager.stopListening()
        scope.launch {
            transitionMutex.withLock { audioCaptureManager.stopCaptureAndAwait() }
        }
    }

    override fun speak(text: String) {
        Log.i("TravelCopilotVoice", "Assistant SPEAKING: \"$text\"")
        voiceOutputManager.speak(text)
    }

    suspend fun speakAndAwait(text: String, conversationId: Long): Boolean {
        if (!isConversationCurrent(conversationId)) return false
        return suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation {
                voiceOutputManager.stop()
            }
            voiceOutputManager.speak(text) { success ->
                if (continuation.isActive) continuation.resume(success)
            }
        }
    }

    fun shutdown() {
        if (shutdownRequested) return
        shutdownRequested = true
        isActive = false
        ++generation
        recognitionInProgress = false
        conversationInProgress = false
        activeConversationId = null
        voiceOutputManager.stop()
        voiceInputManager.destroy()
        voiceStateHolder.setState(VoiceState.IDLE)
        scope.launch {
            transitionMutex.withLock {
                audioCaptureManager.releaseDetectorAndAwait()
                voiceOutputManager.stop()
            }
            scope.cancel()
        }
    }
}
