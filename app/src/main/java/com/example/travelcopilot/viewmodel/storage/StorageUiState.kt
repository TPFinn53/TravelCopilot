package com.example.travelcopilot.viewmodel.storage

import android.net.Uri

data class StorageUiStateEx(

    val selectedUri: Uri? = null,

    val isLoading: Boolean = false,

    val message: String? = null
)
data class StorageUiState(

    /*That does NOT belong in this UI anymore if you're fully using this dashboard model.
    👉 If you're using SAF export, that should be a separate feature OR removed from this screen.*/
    val selectedUri: Uri? = null,

    val cacheSizeBytes: Long = 0,
    val routesSizeBytes: Long = 0,
    val tripsSizeBytes: Long = 0,

    val totalUsedBytes: Long = 0,
    val totalAvailableBytes: Long = 0,

    val usagePercent: Float = 0f,

    val isLoading: Boolean = false,
    val message: String? = null
) {

    val cacheSizeFormatted: String
        get() = formatBytes(cacheSizeBytes)

    val routesSizeFormatted: String
        get() = formatBytes(routesSizeBytes)

    val tripsSizeFormatted: String
        get() = formatBytes(tripsSizeBytes)

    val totalUsedFormatted: String
        get() = formatBytes(totalUsedBytes)

    val totalAvailableFormatted: String
        get() = formatBytes(totalAvailableBytes)

    fun formatBytes(bytes: Long): String {
        val kb = 1024
        val mb = kb * 1024
        val gb = mb * 1024

        return when {
            bytes >= gb -> "%.2f GB".format(bytes.toDouble() / gb)
            bytes >= mb -> "%.2f MB".format(bytes.toDouble() / mb)
            bytes >= kb -> "%.2f KB".format(bytes.toDouble() / kb)
            else -> "$bytes B"
        }
    }
}

