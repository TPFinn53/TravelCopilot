package com.example.travelcopilot.viewmodel.storage

import android.net.Uri

sealed interface StorageEvent {

    data object ClearCache : StorageEvent
    data object ClearRoutes : StorageEvent
    data object ClearAllTrips : StorageEvent

    data object ExportCurrentTrip : StorageEvent
    data object BackupAllTrips : StorageEvent

    data class FolderSelected(val uri: android.net.Uri) : StorageEvent
    data object ClearMessage : StorageEvent
}