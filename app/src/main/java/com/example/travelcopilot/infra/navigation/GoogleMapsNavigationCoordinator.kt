package com.example.travelcopilot.infra.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.navigation.INavigationCoordinator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleMapsNavigationCoordinator @Inject constructor(
    @ApplicationContext private val context: Context
) : INavigationCoordinator {

    override suspend fun navigateToWaypoint(waypoint: Waypoint) {
        val lat = waypoint.latitude
        val lon = waypoint.longitude
        
        if (lat != null && lon != null) {
            navigateTo(lat, lon, waypoint.name)
        } else {
            navigateToSearch(waypoint.name)
        }
    }

    override suspend fun navigateTo(
        latitude: Double,
        longitude: Double,
        label: String?
    ) {
        val uri = Uri.parse("google.navigation:q=$latitude,$longitude")
        launchIntent(uri)
    }

    override suspend fun navigateToSearch(query: String) {
        val uri = Uri.parse("google.navigation:q=${Uri.encode(query)}")
        launchIntent(uri)
    }

    private fun launchIntent(uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage("com.google.android.apps.maps")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            val fallbackIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallbackIntent)
        }
    }
}
