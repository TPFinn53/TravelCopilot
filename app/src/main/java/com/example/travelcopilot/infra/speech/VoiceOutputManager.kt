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
import com.github.csukuangfj.piper.phonemize.piperPhonemizeInitialize
import com.github.csukuangfj.piper.phonemize.piperPhonemizeText

import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsKittenModelConfig
import com.k2fsa.sherpa.onnx.GenerationConfig
import com.k2fsa.sherpa.onnx.GeneratedAudio

import java.util.concurrent.Executors
import android.media.MediaPlayer
import java.io.File

private const val TAG = "OfflineTTS"

@Singleton
class VoiceOutputManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioManager: AudioManager,
    private val voiceStateHolder: VoiceStateHolder
) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val neuralExecutor =
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "ScoutNeuralTTS")
        }

    // Access the native model only from neuralExecutor.
    private var neuralTts: OfflineTts? = null

    @Volatile
    private var neuralReady = false

    @Volatile
    private var neuralInitializationFinished = false

    private companion object {
        const val MODEL_DIR = "kitten-mini-en-v0_8"
        const val SPEAKER_ID = 4
        const val SPEECH_SPEED = 0.90f
        const val SILENCE_SCALE = 1.10f
        const val NUM_THREADS = 3
        const val SAMPLE_RATE = 24000
        const val LEADING_SILENCE_MS = 250
        const val TRAILING_SILENCE_MS = 500
        const val LANGUAGE = "en-us"
        const val NEURAL_TAG = "ScoutNeuralTTS"
    }
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var offlineVoice: Voice? = null
    private var pendingText: String? = null
    @Volatile private var requestId = 0L
    private var completion: ((Boolean) -> Unit)? = null
    private var busy = false
    private var initializationFinished = false

    private var focusRequest: AudioFocusRequest? = null
    private var activeUtteranceId: String? = null

    private val playbackAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

    private var neuralPlayer: MediaPlayer? = null
    private var neuralPlaybackFile: File? = null

    init {
        mainHandler.post {
            initializeTts()
        }

        neuralExecutor.execute {
            initializeNeuralTts()
        }
    }
    private fun initializeNeuralTts() {
        val startTime = System.nanoTime()

        try {
            Log.i(NEURAL_TAG, "Initializing Piper phonemizer")

            val piperResult =
                piperPhonemizeInitialize(context)

            check(piperResult > 0) {
                "Piper initialization failed: $piperResult"
            }

            Log.i(NEURAL_TAG, "Piper initialized")

            val config = OfflineTtsConfig(
                model = OfflineTtsModelConfig(
                    kitten = OfflineTtsKittenModelConfig(
                        model = "$MODEL_DIR/model.onnx",
                        voices = "$MODEL_DIR/voices.bin",
                        tokens = "$MODEL_DIR/tokens.txt"
                    ),
                    numThreads = NUM_THREADS,
                    provider = "cpu",
                    debug = false
                ),
                maxNumSentences = 1
            )

            Log.i(NEURAL_TAG, "Loading KittenTTS Mini")

            val engine = OfflineTts(
                assetManager = context.assets,
                config = config
            )

            neuralTts = engine

            check(engine.sampleRate() == SAMPLE_RATE) {
                "Unexpected sample rate: ${engine.sampleRate()}"
            }

            check(SPEAKER_ID in 0 until engine.numSpeakers()) {
                "Invalid speaker ID: $SPEAKER_ID"
            }

            neuralReady = true

            val elapsed =
                (System.nanoTime() - startTime) / 1e6

            Log.i(NEURAL_TAG, "Neural TTS READY")
            Log.i(NEURAL_TAG, "Initialization: $elapsed ms")
            Log.i(NEURAL_TAG, "Sample rate: ${engine.sampleRate()}")
            Log.i(NEURAL_TAG, "Available speakers: ${engine.numSpeakers()}")
            Log.i(NEURAL_TAG, "Selected speaker: $SPEAKER_ID")
            Log.i(NEURAL_TAG, "Speech speed: $SPEECH_SPEED")
            Log.i(NEURAL_TAG, "Silence scale: $SILENCE_SCALE")
            Log.i(NEURAL_TAG, "CPU threads: $NUM_THREADS")
            Log.i(NEURAL_TAG, "Model retained in memory")

        } catch (e: Exception) {
            neuralReady = false

            Log.e(
                NEURAL_TAG,
                "Neural TTS initialization failed",
                e
            )

            releaseNeuralTts()

        } catch (e: LinkageError) {
            neuralReady = false

            Log.e(
                NEURAL_TAG,
                "Neural native library unavailable",
                e
            )

            releaseNeuralTts()

        } finally {
            neuralInitializationFinished = true
        }
    }

    private fun releaseNeuralTts() {
        neuralReady = false

        val engine = neuralTts
        neuralTts = null

        try {
            engine?.release()
        } catch (e: Exception) {
            Log.e(NEURAL_TAG, "Neural model release failed", e)
        } catch (e: LinkageError) {
            Log.e(NEURAL_TAG, "Native release unavailable", e)
        }
    }
    private fun synthesize(text: String, id: Long) {
        neuralExecutor.execute {
            if (id != requestId) return@execute
            var file: File? = null
            try {
                val engine = neuralTts ?: error("Neural model unavailable")
                val start = System.nanoTime()
                val result = piperPhonemizeText(text, LANGUAGE)
                    ?: error("Phonemization failed")
                val phonemes = try {
                    Array(result.numSentences) { result.getPhonemes(it) }
                } finally { result.close() }
                check(phonemes.isNotEmpty())
                if (id != requestId) return@execute
                val config = GenerationConfig().apply {
                    sid = SPEAKER_ID
                    speed = SPEECH_SPEED
                    silenceScale = SILENCE_SCALE
                    phonemeCodepoints = phonemes
                }
                val audio = engine.generateWithConfig("", config)
                if (id != requestId) return@execute
                check(audio.samples.isNotEmpty() && audio.sampleRate == SAMPLE_RATE)
                val wav = File.createTempFile("scout_neural_", ".wav", context.cacheDir)
                file = wav
                val leading = audio.sampleRate * LEADING_SILENCE_MS / 1000
                val trailing = audio.sampleRate * TRAILING_SILENCE_MS / 1000
                val paddedSamples = FloatArray(leading + audio.samples.size + trailing)
                audio.samples.copyInto(paddedSamples, destinationOffset = leading)
                val paddedAudio = GeneratedAudio(paddedSamples, audio.sampleRate)
                check(paddedAudio.save(wav.absolutePath))
                Log.i(NEURAL_TAG, "Audio padding: $LEADING_SILENCE_MS ms leading, $TRAILING_SILENCE_MS ms trailing")
                Log.i(NEURAL_TAG, "Synthesis: ${(System.nanoTime() - start) / 1e9} seconds")
                if (mainHandler.post {
                        if (id == requestId && busy) playNeuralFile(wav, text, id)
                        else wav.delete()
                    }) file = null
            } catch (e: Exception) {
                Log.e(NEURAL_TAG, "Neural synthesis failed", e)
                mainHandler.post { fallback(text, id) }
            } catch (e: LinkageError) {
                Log.e(NEURAL_TAG, "Native synthesis unavailable", e)
                mainHandler.post { fallback(text, id) }
            } finally { file?.delete() }
        }
    }

    private fun playNeuralFile(file: File, text: String, id: Long) {
        neuralPlaybackFile = file
        try {
            if (!requestAudioFocus()) {
                finish(false)
                return
            }
            val player = MediaPlayer()
            neuralPlayer = player
            player.setAudioAttributes(playbackAttributes)
            player.setDataSource(file.absolutePath)
            player.setOnPreparedListener {
                if (id == requestId && neuralPlayer === it) {
                    try {
                        voiceStateHolder.setState(VoiceState.SPEAKING)
                        it.start()
                        Log.i(NEURAL_TAG, "Neural playback STARTED")
                    } catch (e: Exception) {
                        Log.e(NEURAL_TAG, "Playback start failed", e)
                        fallback(text, id)
                    }
                }
            }
            player.setOnCompletionListener {
                if (id == requestId && neuralPlayer === it) {
                    Log.i(NEURAL_TAG, "Neural playback COMPLETED")
                    finish(true)
                }
            }
            player.setOnErrorListener { failed, what, extra ->
                if (id == requestId && neuralPlayer === failed) {
                    Log.e(NEURAL_TAG, "Playback error: $what, $extra")
                    fallback(text, id)
                }
                true
            }
            player.prepareAsync()
        } catch (e: Exception) {
            Log.e(NEURAL_TAG, "Playback failed", e)
            fallback(text, id)
        }
    }

    private fun releaseNeuralPlayer() {
        val player = neuralPlayer
        neuralPlayer = null
        try { player?.release() } catch (e: Exception) {
            Log.w(NEURAL_TAG, "Player release failed", e)
        }
        neuralPlaybackFile?.delete()
        neuralPlaybackFile = null
    }

    private fun fallback(text: String, id: Long) {
        if (id != requestId || !busy) return
        releaseNeuralPlayer()
        abandonAudioFocus()
        Log.w(TAG, "Using Android offline fallback")
        if (isReady) speakInternal(text)
        else if (!initializationFinished) pendingText = text
        else finish(false)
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
            if (pendingText != null) finish(false)
            return
        }

        val engine = tts ?: run { if (pendingText != null) finish(false); return }
        Log.i(TAG, "Engine initialized")

        val selectedVoice = selectOfflineVoice(engine)
        if (selectedVoice == null) {
            Log.e(TAG, "No suitable installed offline voice")
            if (pendingText != null) finish(false)
            return
        }

        val result = engine.setVoice(selectedVoice)
        if (result != TextToSpeech.SUCCESS) {
            Log.e(TAG, "Unable to select offline voice")
            if (pendingText != null) finish(false)
            return
        }

        val actualVoice = engine.voice
        if (actualVoice == null ||
            actualVoice.isNetworkConnectionRequired ||
            actualVoice.name != selectedVoice.name
        ) {
            Log.e(TAG, "Offline voice verification failed")
            if (pendingText != null) finish(false)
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
                        finishUtterance(utteranceId, true)
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    mainHandler.post {
                        Log.e(TAG, "Speech error")
                        finishUtterance(utteranceId, false)
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    mainHandler.post {
                        Log.e(TAG, "Error code = $errorCode")
                        finishUtterance(utteranceId, false)
                    }
                }

                override fun onStop(utteranceId: String?, interrupted: Boolean) {
                    mainHandler.post {
                        finishUtterance(utteranceId, false)
                    }
                }
            }
        )
    }

    fun speak(text: String) = speak(text, null)

    fun speak(text: String, onComplete: ((Boolean) -> Unit)?) {
        mainHandler.post {
            stopInternal()
            if (text.isBlank()) {
                onComplete?.invoke(false)
                return@post
            }
            busy = true
            completion = onComplete
            val id = requestId
            voiceStateHolder.setState(VoiceState.PROCESSING)
            // Initialization is queued before synthesis on the same executor.
            synthesize(text, id)
        }
    }

    private fun speakInternal(text: String) {
        try {
            val engine = tts ?: error("Offline TTS unavailable")
            val selected = offlineVoice ?: error("Offline voice unavailable")
            check(engine.setVoice(selected) == TextToSpeech.SUCCESS)
            val actual = engine.voice
            check(actual != null && !actual.isNetworkConnectionRequired && actual.name == selected.name)
            if (!requestAudioFocus()) {
                finish(false)
                return
            }
            val id = "COPILOT_TTS_${UUID.randomUUID()}"
            activeUtteranceId = id
            voiceStateHolder.setState(VoiceState.SPEAKING)
            check(engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, id) == TextToSpeech.SUCCESS)
        } catch (e: Exception) {
            Log.e(TAG, "Offline fallback failed", e)
            finish(false)
        }
    }

    private fun finishUtterance(utteranceId: String?, success: Boolean) {
        if (utteranceId == null || utteranceId != activeUtteranceId) return
        finish(success)
    }

    private fun finish(success: Boolean) {
        requestId++
        val wasBusy = busy
        busy = false
        val callback = completion
        completion = null
        pendingText = null
        activeUtteranceId = null
        releaseNeuralPlayer()
        tts?.stop()
        abandonAudioFocus()
        if (wasBusy) voiceStateHolder.setState(VoiceState.IDLE)
        if (callback != null) mainHandler.post { callback(success) }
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
        finish(false)
        Log.d(TAG, "Speech stopped")
    }
}

