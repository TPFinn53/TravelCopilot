package com.example.travelcopilot.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.viewmodel.trip.TripViewModel
import com.example.travelcopilot.domain.state.TripState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripScreen(
    onOpenChat: (Long) -> Unit,
    onNavigateToCreateTrip: () -> Unit,
    onNavigateToTripDetail: (Long) -> Unit,
    onNavigateToWorldMap: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TripViewModel = hiltViewModel()
) {

    val trips by viewModel.trips.collectAsState()
    val activeTrip by viewModel.activeTrip.collectAsState()
    val activeTripId = activeTrip?.id

    var tripToDelete by remember { mutableStateOf<Trip?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Trips") },
                actions = {
                    IconButton(onClick = onNavigateToWorldMap) {
                        Icon(Icons.Default.LocationOn, contentDescription = "World Map")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreateTrip) {
                Icon(Icons.Default.Add, contentDescription = "Add Trip")
            }
        }
    ) { padding ->

        if (trips.isEmpty()) {
            EmptyTripContent(padding)
        } else {
            TripListContent(
                trips = trips,
                activeTripId = activeTripId,
                padding = padding,
                onStartTrip = { viewModel.startTrip() },
                onPauseTrip = { viewModel.pauseTrip() },
                onResumeTrip = { viewModel.resumeTrip() },
                onCompleteTrip = { viewModel.completeTrip() },
                onOpenChat = onOpenChat,
                onTripClick = onNavigateToTripDetail,
                onDeleteClick = { tripToDelete = it }
            )
        }

        // Delete Confirmation Dialog
        tripToDelete?.let { trip ->
            AlertDialog(
                onDismissRequest = { tripToDelete = null },
                title = { Text("Delete Trip") },
                text = { Text("Are you sure you want to delete '${trip.name}'? This action cannot be undone.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.deleteTrip(trip.id)
                            tripToDelete = null
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { tripToDelete = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@Composable
private fun TripListContent(
    trips: List<Trip>,
    activeTripId: Long?,
    padding: PaddingValues,
    onStartTrip: () -> Unit,
    onPauseTrip: () -> Unit,
    onResumeTrip: () -> Unit,
    onCompleteTrip: () -> Unit,
    onOpenChat: (Long) -> Unit,
    onTripClick: (Long) -> Unit,
    onDeleteClick: (Trip) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
    ) {
        items(
            items = trips,
            key = { it.id }
        ) { trip ->
            TripItem(
                trip = trip,
                isActiveTrip = trip.id == activeTripId,
                onStartTrip = onStartTrip,
                onPauseTrip = onPauseTrip,
                onResumeTrip = onResumeTrip,
                onCompleteTrip = onCompleteTrip,
                onOpenChat = { onOpenChat(trip.id) },
                onClick = { onTripClick(trip.id) },
                onDelete = { onDeleteClick(trip) }
            )
        }
    }
}

@Composable
private fun EmptyTripContent(padding: PaddingValues) {
    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "No trips yet", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Create a trip to begin your journey.")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TripItem(
    trip: Trip,
    isActiveTrip: Boolean,
    onStartTrip: () -> Unit,
    onPauseTrip: () -> Unit,
    onResumeTrip: () -> Unit,
    onCompleteTrip: () -> Unit,
    onOpenChat: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = trip.name, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Destination: ${trip.destination?.name ?: "Exploring"}")
                }
                
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Trip",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (isActiveTrip) {
                Text(
                    text = "ACTIVE TRIP",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            TripLifecycleButtons(trip.state, onStartTrip, onPauseTrip, onResumeTrip, onCompleteTrip, onOpenChat)
        }
    }
}

@Composable
private fun TripLifecycleButtons(
    state: TripState,
    onStartTrip: () -> Unit,
    onPauseTrip: () -> Unit,
    onResumeTrip: () -> Unit,
    onCompleteTrip: () -> Unit,
    onOpenChat: () -> Unit
) {
    when (state) {
        is TripState.Idle -> Button(onClick = onStartTrip) { Text("Start Trip") }
        is TripState.Active -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onPauseTrip) { Text("Pause") }
            Button(onClick = onOpenChat) { Text("Chat") }
        }
        is TripState.Paused -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onResumeTrip) { Text("Resume") }
            Button(onClick = onCompleteTrip) { Text("Complete") }
        }
        is TripState.Completed -> Button(onClick = onOpenChat) { Text("View Chat") }
        else -> Text("Updating trip...")
    }
}
