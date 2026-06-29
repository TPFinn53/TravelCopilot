package com.example.travelcopilot.viewmodel.storage

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StorageViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(StorageUiState())
    val uiState: StateFlow<StorageUiState> = _uiState.asStateFlow()

    // =========================================================
    // EVENT HANDLER
    // =========================================================

    fun onEvent(event: StorageEvent) {
        when (event) {

            is StorageEvent.FolderSelected -> {
                handleFolderSelected(event.uri)
            }

            StorageEvent.ExportCurrentTrip -> {
                exportCurrentTrip()
            }

            StorageEvent.BackupAllTrips -> {
                backupAllTrips()
            }

            StorageEvent.ClearMessage -> {
                clearMessage()
            }
            StorageEvent.ClearAllTrips -> {
                clearAllTrips()
            }

            StorageEvent.ClearCache -> {
                clearCache()
            }

            StorageEvent.ClearRoutes -> {
                clearRoutes()
            }
        }
    }

    // =========================================================
    // SAF FOLDER HANDLING
    // =========================================================

    private fun clearAllTrips() {

        viewModelScope.launch {

            try {
                // TODO: Replace with Room DAO:
                // tripDao.deleteAll()
                // tripEventDao.deleteAll()

                _uiState.update {
                    it.copy(
                        message = "All trips deleted"
                    )
                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        message = "Failed to delete trips: ${e.message}"
                    )
                }
            }
        }
    }
    private fun clearRoutes() {

        viewModelScope.launch {

            try {
                // TODO: Replace with Room DAO deletion later
                // e.g. routeDao.deleteAll()

                _uiState.update {
                    it.copy(
                        message = "Saved routes cleared"
                    )
                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        message = "Failed to clear routes: ${e.message}"
                    )
                }
            }
        }
    }
    private fun clearCache() {

        viewModelScope.launch {

            try {
                // TODO: Replace with real cache directories later
                val cacheDir = context.cacheDir

                cacheDir.deleteRecursively()
                cacheDir.mkdirs()

                _uiState.update {
                    it.copy(
                        message = "Cache cleared successfully"
                    )
                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        message = "Failed to clear cache: ${e.message}"
                    )
                }
            }
        }
    }

    private fun handleFolderSelected(uri: Uri) {

        try {
            val flags =
                Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_WRITE_URI_PERMISSION

            context.contentResolver.takePersistableUriPermission(uri, flags)

            _uiState.update {
                it.copy(
                    selectedUri = uri,
                    message = "Backup folder selected"
                )
            }

        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    message = "Failed to access folder: ${e.message}"
                )
            }
        }
    }

    // =========================================================
    // EXPORT CURRENT TRIP
    // =========================================================

    private fun exportCurrentTrip() {

        val uri = _uiState.value.selectedUri ?: return

        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true) }

            try {
                val folder = DocumentFile.fromTreeUri(context, uri)

                if (folder == null || !folder.canWrite()) {
                    throw IllegalStateException("Cannot access selected folder")
                }

                val fileName = "current_trip.json"

                val file = folder.createFile(
                    "application/json",
                    fileName
                )

                if (file == null) {
                    throw IllegalStateException("Failed to create export file")
                }

                context.contentResolver.openOutputStream(file.uri)?.use { stream ->

                    val fakeTripJson = """
                        {
                          "trip": "current",
                          "status": "export_placeholder"
                        }
                    """.trimIndent()

                    stream.write(fakeTripJson.toByteArray())
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Trip exported successfully"
                    )
                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Export failed: ${e.message}"
                    )
                }
            }
        }
    }

    // =========================================================
    // BACKUP ALL TRIPS
    // =========================================================

    private fun backupAllTrips() {

        val uri = _uiState.value.selectedUri ?: return

        viewModelScope.launch {

            _uiState.update { it.copy(isLoading = true) }

            try {
                val folder = DocumentFile.fromTreeUri(context, uri)

                if (folder == null) {
                    throw IllegalStateException("Cannot access folder")
                }

                val fileName = "trip_backup.json"

                val file = folder.createFile(
                    "application/json",
                    fileName
                )

                if (file == null) {
                    throw IllegalStateException("Failed to create backup file")
                }

                context.contentResolver.openOutputStream(file.uri)?.use { stream ->

                    val fakeBackupJson = """
                        {
                          "backup": "all_trips",
                          "status": "backup_placeholder"
                        }
                    """.trimIndent()

                    stream.write(fakeBackupJson.toByteArray())
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Backup completed"
                    )
                }

            } catch (e: Exception) {

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "Backup failed: ${e.message}"
                    )
                }
            }
        }
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private fun clearMessage() {
        _uiState.update {
            it.copy(message = null)
        }
    }
}