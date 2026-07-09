package com.example.travelcopilot.ui.storage

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.travelcopilot.viewmodel.storage.StorageEvent
import com.example.travelcopilot.viewmodel.storage.StorageViewModel

@Composable
fun StorageSettingsScreen(
    viewModel: StorageViewModel = hiltViewModel()
) {

    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value

    val snackbarHostState = remember { SnackbarHostState() }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        uri?.let {
            viewModel.onEvent(StorageEvent.FolderSelected(it))
        }
    }

    // Snackbar (one-shot)
    LaunchedEffect(uiState.message) {
        uiState.message?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.onEvent(StorageEvent.ClearMessage)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .padding(padding)
        ) {

            Text(
                text = "Storage Settings",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Selected Folder",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = uiState.selectedUri?.toString() ?: "No folder selected",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { launcher.launch(null) }
            ) {
                Text("Choose Folder")
            }

            Spacer(modifier = Modifier.height(24.dp))

            HorizontalDivider()

            Spacer(modifier = Modifier.height(16.dp))

            val enabled = uiState.selectedUri != null && !uiState.isLoading

            Button(
                onClick = {
                    viewModel.onEvent(StorageEvent.ExportCurrentTrip)
                },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Export Current Trip")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    viewModel.onEvent(StorageEvent.BackupAllTrips)
                },
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Backup All Trips (JSON)")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}