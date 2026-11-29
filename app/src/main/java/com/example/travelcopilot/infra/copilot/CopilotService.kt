package com.example.travelcopilot.infra.copilot

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.travelcopilot.R
import com.example.travelcopilot.core.conversation.ConversationManager
import com.example.travelcopilot.core.proactive.ProactiveManager
import com.example.travelcopilot.domain.model.CopilotEvent
import com.example.travelcopilot.domain.navigation.INavigationCoordinator
import com.example.travelcopilot.infra.session.TripSessionController
import com.example.travelcopilot.infra.speech.AudioAmplitudeManager
import com.example.travelcopilot.infra.voice.VoiceSessionManager
import com.example.travelcopilot.domain.event.TripEventType
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class CopilotService : Service() {

    @Inject
    lateinit var sessionController: TripSessionController

    @Inject
    lateinit var audioAmplitudeManager: AudioAmplitudeManager

    @Inject
    lateinit var proactiveManager: ProactiveManager

    @Inject
    lateinit var voiceSessionManager: VoiceSessionManager

    @Inject
    lateinit var conversationManager: ConversationManager

    @Inject
    lateinit var navigationCoordinator: INavigationCoordinator

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var isVoiceSystemActive = false

    override fun onCreate() {
        super.onCreate()
        Log.i("TravelCopilotVoice", "CopilotService: onCreate() called")
        createNotificationChannel()
        startServiceForeground()
        proactiveManager.startMonitoring()

        voiceSessionManager.onSpeechRecognized = { text ->
            Log.i("TravelCopilotVoice", "CopilotService: Voice Input Recognized: \"$text\"")
            handleUserVoiceInput(text)
        }

        sessionController.bindIfNeeded()

        // Attempt to start voice system immediately if permissions allow
        checkAndEnableVoiceSystem()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.i("TravelCopilotVoice", "CopilotService: onStartCommand() action=${intent?.action}")
        when (intent?.action) {
            ACTION_START -> {
                startServiceForeground()
                checkAndEnableVoiceSystem()
            }
            ACTION_STOP -> {
                Log.i("TravelCopilotVoice", "CopilotService: ACTION_STOP received")
                sessionController.stopTrip()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun startServiceForeground() {
        val notification = buildNotification("TravelCopilot is listening...")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            var type = 0
            val hasLocationPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (hasLocationPermission) type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION

            val hasMicrophonePermission = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && hasMicrophonePermission) {
                type = type or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            }

            try {
                ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
            } catch (e: Exception) {
                startForeground(NOTIFICATION_ID, notification)
            }
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun checkAndEnableVoiceSystem() {
        val hasMicPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

        if (!isVoiceSystemActive && hasMicPermission) {
            Log.i("TravelCopilotVoice", "CopilotService: Activating voice system components...")
            voiceSessionManager.startListening()
            audioAmplitudeManager.start()
            isVoiceSystemActive = true
        } else if (!hasMicPermission) {
            Log.e("TravelCopilotVoice", "CopilotService: Activation FAILED - Permission RECORD_AUDIO not granted")
        } else {
            Log.d("TravelCopilotVoice", "CopilotService: Voice system already active")
        }
    }

    private fun handleUserVoiceInput(text: String) {
        val conversationId = voiceSessionManager.currentConversationId() ?: return
        serviceScope.launch {
            try {
                conversationManager.processUserInput(text, isVoice = true).collect { event ->
                    if (!voiceSessionManager.isConversationCurrent(conversationId)) {
                        throw CancellationException("Conversation no longer active")
                    }
                    handleCopilotEvent(event, conversationId)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Voice conversation failed")
            } finally {
                voiceSessionManager.completeConversation(conversationId)
            }
        }
    }

    private suspend fun handleCopilotEvent(event: CopilotEvent, conversationId: Long) {
        when (event) {
            is CopilotEvent.NavigateTo -> {
                navigationCoordinator.navigateToSearch(event.destination)
            }
            is CopilotEvent.Speak -> {
                Log.i("TravelCopilotVoice", "CopilotService: AI is responding: \"${event.text}\"")
                val success = voiceSessionManager.speakAndAwait(event.text, conversationId)
                if (!success) {
                    Log.w("TravelCopilotVoice", "Speech playback did not complete successfully")
                }
            }
            is CopilotEvent.TripAction -> handleTripLifecycleAction(event.type)
            else -> {}
        }
    }

    private fun handleTripLifecycleAction(type: TripEventType) {
        when (type) {
            TripEventType.TRIP_STARTED -> sessionController.resumeTrip()
            TripEventType.TRIP_PAUSED -> sessionController.pauseTrip()
            TripEventType.TRIP_RESUMED -> sessionController.resumeTrip()
            TripEventType.TRIP_STOPPED -> sessionController.stopTrip()
            else -> {}
        }
    }

    override fun onDestroy() {
        Log.i("TravelCopilotVoice", "CopilotService: onDestroy() called")
        voiceSessionManager.onSpeechRecognized = null
        if (isVoiceSystemActive) {
            voiceSessionManager.stopListening()
            audioAmplitudeManager.stop()
            isVoiceSystemActive = false
        }
        serviceScope.cancel()
        proactiveManager.stopMonitoring()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("TravelCopilot")
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_notification)
            .setOngoing(true)
            .build()

    companion object {
        const val ACTION_START = "com.example.travelcopilot.action.START"
        const val ACTION_STOP = "com.example.travelcopilot.action.STOP"
        private const val CHANNEL_ID = "travelcopilot_foreground"
        private const val CHANNEL_NAME = "TravelCopilot"
        private const val NOTIFICATION_ID = 1001
    }
}
