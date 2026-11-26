package com.example.travelcopilot.infra.speech

import kotlinx.coroutines.flow.SharedFlow

/**
 * Interface for components that listen for a wake word in an audio stream.
 */
interface WakeWordDetector {
    /**
     * Processes a frame of audio data.
     * @param buffer The audio samples (PCM 16-bit).
     * @param readSize The number of valid samples in the buffer.
     */
    fun processAudio(buffer: ShortArray, readSize: Int)

    /**
     * A flow that emits a signal whenever the wake word is detected.
     */
    val wakeWordDetected: SharedFlow<Unit>

    /**
     * Releases any native or hardware resources used by the detector.
     */
    fun release()
}
