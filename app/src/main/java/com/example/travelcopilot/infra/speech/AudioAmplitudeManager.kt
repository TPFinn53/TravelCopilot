package com.example.travelcopilot.infra.speech

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs

@Singleton
class AudioAmplitudeManager @Inject constructor(
    private val audioCaptureManager: AudioCaptureManager
) {
    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude

    private var job: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    fun start() {
        if (job != null) return

        job = scope.launch {
            audioCaptureManager.audioBufferFlow.collect { (buffer, readSize) ->
                if (readSize > 0) {
                    var sum = 0.0
                    for (i in 0 until readSize) {
                        sum += abs(buffer[i].toInt())
                    }
                    val avg = sum / readSize
                    _amplitude.value = (avg / 32767.0).toFloat()
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
