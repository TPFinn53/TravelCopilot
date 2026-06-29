package com.example.travelcopilot.ui.screens.storage

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.travelcopilot.viewmodel.storage.StorageUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageScreen(
    uiState: StorageUiState,
    onClearCache: () -> Unit,
    onClearRoutes: () -> Unit,
    onClearAllTrips: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Storage") }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                StorageSummaryCard(uiState)
            }

            item {
                StorageActionCard(
                    title = "Cache",
                    description = "Temporary map tiles, API responses, GPS buffers",
                    usage = uiState.cacheSizeFormatted,
                    actionLabel = "Clear Cache",
                    onAction = onClearCache
                )
            }

            item {
                StorageActionCard(
                    title = "Saved Routes",
                    description = "Stored trip paths and waypoints",
                    usage = uiState.routesSizeFormatted,
                    actionLabel = "Clear Routes",
                    onAction = onClearRoutes
                )
            }

            item {
                StorageActionCard(
                    title = "Trips Database",
                    description = "All trips, events, and state history",
                    usage = uiState.tripsSizeFormatted,
                    actionLabel = "Delete All Trips",
                    onAction = onClearAllTrips,
                    isDestructive = true
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Tip: Clearing routes does not affect trip history.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
@Composable
fun StorageSummaryCard(uiState: StorageUiState) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Storage Usage",
                style = MaterialTheme.typography.titleMedium
            )

            LinearProgressIndicator(
                progress = { uiState.usagePercent },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "${uiState.totalUsedFormatted} / ${uiState.totalAvailableFormatted}",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
@Composable
fun StorageActionCard(
    title: String,
    description: String,
    usage: String,
    actionLabel: String,
    onAction: () -> Unit,
    isDestructive: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = usage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onAction,
                colors = if (isDestructive)
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                else ButtonDefaults.buttonColors()
            ) {
                Text(actionLabel)
            }
        }
    }
}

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