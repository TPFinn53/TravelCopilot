package com.example.travelcopilot.core.proactive

import com.example.travelcopilot.core.context.ContextProvider
import com.example.travelcopilot.core.engine.CopilotEngine
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.infra.speech.VoiceOutputManager
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProactiveManager @Inject constructor(
    private val tripRepository: ITripRepository,
    private val contextProvider: ContextProvider,
    private val copilotEngine: CopilotEngine,
    private val voiceOutputManager: VoiceOutputManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitoringJob: Job? = null

    fun startMonitoring() {
        if (monitoringJob != null) return

        monitoringJob = scope.launch {
            tripRepository.observeActiveTrip().collectLatest { trip ->
                if (trip != null) {
                    runMonitoringLoop(trip.id)
                }
            }
        }
    }

    private suspend fun runMonitoringLoop(tripId: Long) {
        while (true) {
            delay(30_000)

            try {
                val context = contextProvider.getSnapshot(tripId)
                
                if (copilotEngine.shouldGenerateProactiveResponse(context)) {
                    val response = copilotEngine.generateProactiveResponse(context)
                    Timber.d("Proactive trigger matched: ${response.message}")
                    voiceOutputManager.speak(response.message)
                    delay(300_000)
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Timber.e(e, "Error in proactive monitoring loop")
            }
        }
    }

    fun stopMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = null
    }
}
