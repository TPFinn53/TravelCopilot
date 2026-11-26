package com.example.travelcopilot.ui.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.travelcopilot.infra.copilot.CopilotService
import com.example.travelcopilot.ui.screens.main.MainScreen
import com.example.travelcopilot.ui.theme.TravelCopilotTheme
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.OnMapsSdkInitializedCallback
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity(), OnMapsSdkInitializedCallback {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Notification permission granted
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🌍 Initialize the Latest Renderer to support 3D Globe view
        MapsInitializer.initialize(applicationContext, MapsInitializer.Renderer.LATEST, this)

        checkAndRequestNotificationPermission()

        setContent {
            TravelCopilotTheme {
                // MainScreen handles microphone permission and service startup
                MainScreen()
            }
        }
    }

    override fun onMapsSdkInitialized(renderer: MapsInitializer.Renderer) {
        when (renderer) {
            MapsInitializer.Renderer.LATEST -> {
                // Latest renderer is used, Globe view is supported
            }
            MapsInitializer.Renderer.LEGACY -> {
                // Legacy renderer is used
            }
        }
    }

    private fun checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
