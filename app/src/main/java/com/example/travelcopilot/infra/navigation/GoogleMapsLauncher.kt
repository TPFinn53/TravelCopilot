package com.example.travelcopilot.infra.navigation

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleMapsLauncher @Inject constructor(
    @ApplicationContext
    private val context: Context
) {

    fun launch(
        latitude: Double,
        longitude: Double,
        label: String = ""
    ): Boolean {

        if (!isGoogleMapsInstalled()) {
            return false
        }

        val query = if (label.isBlank()) {
            "$latitude,$longitude"
        } else {
            "$latitude,$longitude($label)"
        }

        val uri = Uri.parse(
            "google.navigation:q=$query"
        )

        val intent = Intent(
            Intent.ACTION_VIEW,
            uri
        ).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        context.startActivity(intent)

        return true
    }

    private fun isGoogleMapsInstalled(): Boolean {

        return try {

            context.packageManager.getPackageInfo(
                "com.google.android.apps.maps",
                PackageManager.GET_ACTIVITIES
            )

            true

        } catch (_: Exception) {

            false
        }
    }
}