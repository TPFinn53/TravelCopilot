package com.example.travelcopilot.infra.speech

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber

@Singleton
class AudioCaptureManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val wakeWordDetector: WakeWordDetector
) {
    private val _audioBufferFlow = MutableSharedFlow<Pair<ShortArray, Int>>(extraBufferCapacity = 10)
    val audioBufferFlow: SharedFlow<Pair<ShortArray, Int>> = _audioBufferFlow

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lifecycleMutex = Mutex()
    private var captureJob: Job? = null
    private val sampleRate = 16000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    // Compatibility entry point. For voice handoffs use startCaptureAndAwait().
    fun startCapture() {
        scope.launch { startCaptureAndAwait() }
    }

    suspend fun startCaptureAndAwait() {
        lifecycleMutex.withLock {
            val old = captureJob
            if (old?.isActive == true) return@withLock
            old?.join() // Ensure an earlier finally block has completed.
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
                Timber.e("AudioCaptureManager: RECORD_AUDIO permission denied")
                captureJob = null
                return@withLock
            }
            (wakeWordDetector as? SherpaOnnxWakeWordDetector)?.resetForNextCapture()
            captureJob = scope.launch { captureLoop() }
        }
    }

    // Compatibility entry point. For voice handoffs use stopCaptureAndAwait().
    fun stopCapture() {
        scope.launch { stopCaptureAndAwait() }
    }

    suspend fun stopCaptureAndAwait() {
        lifecycleMutex.withLock {
            val old = captureJob
            old?.cancelAndJoin()
            if (captureJob === old) captureJob = null
        }
    }

    private suspend fun captureLoop() {
        var record: AudioRecord? = null
        var recordingStarted = false
        try {
            val minimum = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
            if (minimum <= 0) {
                Timber.e("AudioCaptureManager: invalid minimum buffer size: %d", minimum)
                return
            }
            val r = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                minimum.coerceAtLeast(sampleRate * 2)
            )
            record = r
            if (r.state != AudioRecord.STATE_INITIALIZED) {
                Timber.e("AudioCaptureManager: AudioRecord initialization failed")
                return
            }
            r.startRecording()
            recordingStarted = true
            val buffer = ShortArray(1024)
            while (currentCoroutineContext().isActive) {
                val readSize = r.read(buffer, 0, buffer.size)
                if (readSize > 0) {
                    val frame = buffer.copyOf(readSize)
                    wakeWordDetector.processAudio(frame, readSize)
                    _audioBufferFlow.tryEmit(frame to readSize)
                } else if (readSize < 0) {
                    Timber.w("AudioCaptureManager: AudioRecord.read error %d", readSize)
                    break
                }
            }
        } catch (e: Exception) {
            if (e !is CancellationException) Timber.e(e, "AudioCaptureManager: capture failed")
        } finally {
            if (recordingStarted) {
                try { record?.stop() } catch (e: IllegalStateException) {
                    Timber.w(e, "AudioCaptureManager: stop failed")
                }
            }
            record?.release()
            // Do not release the singleton wake-word detector during handoff.
            Timber.i("AudioCaptureManager: microphone released")
        }
    }

    // Call after stopCaptureAndAwait(), when permanently shutting down voice capture.
    suspend fun releaseDetectorAndAwait() {
        lifecycleMutex.withLock {
            captureJob?.cancelAndJoin()
            captureJob = null
            wakeWordDetector.release()
        }
    }
}
