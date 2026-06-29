package com.example.travelcopilot.infra.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log

/**
 * Handles ALL navigation delegation to external apps (Google Maps, etc.)
 * This app does NOT render routes — only launches navigation intents.
 */
class NavigationHandoffManager(
    private val context: Context
) {

    companion object {
        private const val TAG = "NavigationHandoff"
    }

    /**
     * Launch navigation to a single destination (lat/lng)
     */
    fun navigateToLatLng(
        latitude: Double,
        longitude: Double,
        label: String? = null,
        preferGoogleMaps: Boolean = true
    ): Boolean {

        return try {
            val uri = Uri.parse(
                "google.navigation:q=$latitude,$longitude"
            )

            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

                if (preferGoogleMaps) {
                    setPackage("com.google.android.apps.maps")
                }
            }

            context.startActivity(intent)

            Log.d(TAG, "Navigation launched to $latitude,$longitude")
            true

        } catch (e: Exception) {
            Log.e(TAG, "Primary navigation failed, falling back", e)
            launchFallbackMaps(latitude, longitude)
        }
    }

    /**
     * Launch navigation using a searchable address string
     */
    fun navigateToAddress(
        address: String,
        preferGoogleMaps: Boolean = true
    ): Boolean {

        return try {
            val uri = Uri.parse("google.navigation:q=${Uri.encode(address)}")

            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

                if (preferGoogleMaps) {
                    setPackage("com.google.android.apps.maps")
                }
            }

            context.startActivity(intent)

            Log.d(TAG, "Navigation launched to address: $address")
            true

        } catch (e: Exception) {
            Log.e(TAG, "Address navigation failed", e)
            launchFallbackMaps(address)
        }
    }

    /**
     * Fallback when Google Maps is unavailable or intent fails
     */
    private fun launchFallbackMaps(
        latitude: Double,
        longitude: Double
    ): Boolean {
        return try {
            val uri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude")

            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)

            Log.d(TAG, "Fallback navigation launched")
            true

        } catch (e: Exception) {
            Log.e(TAG, "Fallback navigation also failed", e)
            false
        }
    }

    private fun launchFallbackMaps(address: String): Boolean {
        return try {
            val uri = Uri.parse("geo:0,0?q=${Uri.encode(address)}")

            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)

            Log.d(TAG, "Fallback address navigation launched")
            true

        } catch (e: Exception) {
            Log.e(TAG, "Fallback address navigation failed", e)
            false
        }
    }
}