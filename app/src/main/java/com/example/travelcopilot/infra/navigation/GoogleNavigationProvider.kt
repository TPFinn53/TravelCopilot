package com.example.travelcopilot.infra.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.travelcopilot.domain.navigation.INavigationProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class GoogleNavigationProvider @Inject constructor(
    @ApplicationContext
    private val context: Context
) : INavigationProvider {

    override suspend fun navigate(
        latitude: Double,
        longitude: Double,
        label: String
    ): Boolean {

        return try {

            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse(
                    "google.navigation:q=$latitude,$longitude"
                )
            )

            intent.setPackage(
                "com.google.android.apps.maps"
            )

            intent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
            )

            context.startActivity(intent)

            true

        } catch (_: Exception) {
            false
        }
    }
}