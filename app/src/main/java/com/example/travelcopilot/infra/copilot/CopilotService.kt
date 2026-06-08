package com.example.travelcopilot.infra.copilot

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.travelcopilot.R
import com.example.travelcopilot.infra.session.TripSessionController
import com.example.travelcopilot.trips.TripLocationRecorder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CopilotService : Service() {

    @Inject
    lateinit var sessionController: TripSessionController
    @Inject
    lateinit var tripLocationRecorder: TripLocationRecorder
    @Inject
    lateinit var applicationScope: CoroutineScope

    private var activeTripId: Long? = null

    fun onActiveTripDetected(tripId: Long) {
        activeTripId = tripId
        tripLocationRecorder.start( tripId, applicationScope)
    }
    override fun onCreate() {

        super.onCreate()

        createNotificationChannel()

        startForeground(
            NOTIFICATION_ID,
            buildNotification(
                "TravelCopilot ready"
            )
        )
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_START -> {

                val tripId =
                    intent.getLongExtra(
                        EXTRA_TRIP_ID,
                        INVALID_TRIP_ID
                    )

                if (tripId != INVALID_TRIP_ID) {
                    applicationScope.launch {
                        sessionController.startTrip(tripId)
                    }
                } else {

                    stopSelf()
                }
            }

            ACTION_STOP -> {
                applicationScope.launch {
                    sessionController.stop()
                }

                stopForeground(
                    STOP_FOREGROUND_REMOVE
                )

                stopSelf()
            }

            else -> {

                // Recover active session safely
                sessionController.startFromRepository()
            }
        }

        return START_STICKY
    }

    // =========================================================
    // NOTIFICATION CHANNEL
    // =========================================================

    private fun createNotificationChannel() {

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW
        ).apply {

            description =
                "TravelCopilot foreground service"
        }

        getSystemService(
            NotificationManager::class.java
        ).createNotificationChannel(channel)
    }

    private fun buildNotification(
        text: String
    ): Notification {

        return NotificationCompat.Builder(
            this,
            CHANNEL_ID
        )
            .setContentTitle(
                "TravelCopilot"
            )
            .setContentText(text)
            .setSmallIcon(
                R.drawable.ic_notification
            )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()
    }

    override fun onDestroy() {

        applicationScope.launch {
            sessionController.stop()
        }


        super.onDestroy()
    }

    override fun onBind(
        intent: Intent?
    ): IBinder? = null

    companion object {

        const val ACTION_START =
            "com.example.travelcopilot.action.START"

        const val ACTION_STOP =
            "com.example.travelcopilot.action.STOP"

        const val EXTRA_TRIP_ID =
            "extra_trip_id"

        private const val CHANNEL_ID =
            "travelcopilot_foreground"

        private const val CHANNEL_NAME =
            "TravelCopilot"

        private const val NOTIFICATION_ID =
            1001

        private const val INVALID_TRIP_ID =
            -1L
    }
}