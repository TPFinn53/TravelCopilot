package com.example.travelcopilot.infra.speech

import android.content.Context
import com.k2fsa.sherpa.onnx.*
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import timber.log.Timber

@Singleton
class SherpaOnnxWakeWordDetector @Inject constructor(
    @ApplicationContext private val context: Context
) : WakeWordDetector {
    private val nativeLock = Any()
    private val _wakeWordDetected = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val wakeWordDetected: SharedFlow<Unit> = _wakeWordDetected

    private var spotter: KeywordSpotter? = null
    private var stream: OnlineStream? = null
    private var detectionLatched = false

    // Do not create native objects in the constructor: initialize on first audio frame.
    private fun initializeLocked() {
        if (spotter != null && stream != null) return
        // Dispose any incomplete previous initialization before retrying.
        releaseLocked()
        val modelDir = "sherpa-onnx-kws"
        val config = KeywordSpotterConfig(
            featConfig = FeatureConfig(sampleRate = 16000, featureDim = 80),
            modelConfig = OnlineModelConfig(
                transducer = OnlineTransducerModelConfig(
                    encoder = "$modelDir/encoder-epoch-12-avg-2-chunk-16-left-64.onnx",
                    decoder = "$modelDir/decoder-epoch-12-avg-2-chunk-16-left-64.onnx",
                    joiner = "$modelDir/joiner-epoch-12-avg-2-chunk-16-left-64.onnx"
                ),
                tokens = "$modelDir/tokens.txt",
                numThreads = 2,
                debug = false
            ),
            keywordsFile = "$modelDir/keywords.txt"
        )
        var newSpotter: KeywordSpotter? = null
        var newStream: OnlineStream? = null
        try {
            newSpotter = KeywordSpotter(assetManager = context.assets, config = config)
            newStream = newSpotter.createStream()
            spotter = newSpotter
            stream = newStream
            Timber.i("SherpaOnnx: KeywordSpotter initialized")
        } catch (t: Exception) {
            newStream?.release()
            newSpotter?.release()
            Timber.e(t, "SherpaOnnx: initialization failed")
        }
    }

    override fun processAudio(buffer: ShortArray, readSize: Int) {
        if (readSize <= 0 || readSize > buffer.size) return
        synchronized(nativeLock) {
            if (detectionLatched) return
            initializeLocked()
            val s = spotter ?: return
            val st = stream ?: return
            val samples = FloatArray(readSize) { i -> buffer[i] / 32768.0f }
            st.acceptWaveform(samples, 16000)
            while (s.isReady(st)) {
                s.decode(st)
                val result = s.getResult(st)
                if (result.keyword.isNotBlank()) {
                    detectionLatched = true
                    Timber.i("SherpaOnnx: Detected keyword: %s", result.keyword)
                    _wakeWordDetected.tryEmit(Unit)
                    break
                }
            }
        }
    }

    // Called only after the previous AudioRecord capture job has fully stopped.
    // A fresh stream avoids carrying decoding state from the prior wake word.
    fun resetForNextCapture() {
        synchronized(nativeLock) {
            if (spotter == null) {
                detectionLatched = false
                return
            }
            val oldStream = stream
            stream = null
            oldStream?.release()
            try {
                stream = spotter!!.createStream()
                detectionLatched = false
            } catch (e: Exception) {
                Timber.e(e, "SherpaOnnx: failed to reset stream")
                releaseLocked()
            }
        }
    }

    override fun release() {
        synchronized(nativeLock) { releaseLocked() }
    }

    private fun releaseLocked() {
        stream?.release()
        stream = null
        spotter?.release()
        spotter = null
        detectionLatched = false
    }
}
