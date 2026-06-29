package com.example.travelcopilot.infra.copilot

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.travelcopilot.R
import com.example.travelcopilot.infra.session.TripSessionController
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CopilotService : Service() {

    @Inject
    lateinit var sessionController: TripSessionController

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel()

        startForeground(
            NOTIFICATION_ID,
            buildNotification("TravelCopilot active")
        )

        // Begin observing the active trip.
        sessionController.bindIfNeeded()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_START -> {
                // No-op.
                // TripSessionController automatically reacts to the
                // active-trip Flow from the repository.
            }

            ACTION_STOP -> {
                sessionController.stopTrip()

                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }

        return START_STICKY
    }

    override fun onDestroy() {

        sessionController.stopTrip()

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    // =========================================================
    // Notification
    // =========================================================

    private fun createNotificationChannel() {

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "TravelCopilot foreground service"
        }

        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("TravelCopilot")
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_notification)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()

    companion object {

        const val ACTION_START =
            "com.example.travelcopilot.action.START"

        const val ACTION_STOP =
            "com.example.travelcopilot.action.STOP"

        private const val CHANNEL_ID =
            "travelcopilot_foreground"

        private const val CHANNEL_NAME =
            "TravelCopilot"

        private const val NOTIFICATION_ID = 1001
    }
}