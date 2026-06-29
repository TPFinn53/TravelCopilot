package com.example.travelcopilot.infra.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.travelcopilot.domain.navigation.INavigationCoordinator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleMapsNavigationCoordinator @Inject constructor(
    @ApplicationContext private val context: Context
) : INavigationCoordinator {

    override suspend fun navigateTo(
        latitude: Double,
        longitude: Double,
        label: String?
    ) {

        val uri = Uri.parse("google.navigation:q=$latitude,$longitude")

        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        context.startActivity(intent)
    }
}