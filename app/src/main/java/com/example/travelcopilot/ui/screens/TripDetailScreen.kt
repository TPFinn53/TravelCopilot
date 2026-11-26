package com.example.travelcopilot.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.viewmodel.trip.TripViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    navController: NavController,
    tripId: Long,
    modifier: Modifier = Modifier,
    viewModel: TripViewModel = hiltViewModel()
) {
    val trip by viewModel.observeTrip(tripId).collectAsState(initial = null)
    val events by viewModel.observeEvents(tripId).collectAsState(initial = emptyList())
    
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(trip?.name ?: "Trip Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        floatingActionButton = {
            if (trip?.state is TripState.Active || trip?.state is TripState.Paused) {
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate("chat/${tripId}") },
                    icon = { Icon(Icons.Default.Chat, contentDescription = null) },
                    text = { Text("Open Copilot") }
                )
            }
        }
    ) { padding ->
        val currentTrip = trip
        if (currentTrip == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            TripTimelineContent(
                trip = currentTrip,
                events = events,
                padding = padding,
                onAction = { action ->
                    when (action) {
                        "START" -> viewModel.startTrip()
                        "PAUSE" -> viewModel.pauseTrip()
                        "RESUME" -> viewModel.resumeTrip()
                        "COMPLETE" -> viewModel.completeTrip()
                    }
                }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Delete Trip") },
                text = { Text("Are you sure you want to delete this trip and all its recorded steps?") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.deleteTrip(tripId)
                        navController.popBackStack()
                    }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
private fun TripTimelineContent(
    trip: Trip,
    events: List<TripEvent>,
    padding: PaddingValues,
    onAction: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp)
    ) {
        // 1. Stats Header
        item {
            TripStatsHeader(trip)
            Spacer(modifier = Modifier.height(24.dp))
            Text("JOURNEY TIMELINE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // 2. Timeline Events
        itemsIndexed(events) { index, event ->
            TimelineItem(
                event = event,
                isLast = index == events.size - 1
            )
        }

        // 3. Lifecycle Controls at the bottom
        item {
            Spacer(modifier = Modifier.height(32.dp))
            TripLifecycleControls(trip.state, onAction)
            Spacer(modifier = Modifier.height(80.dp)) // FAB spacing
        }
    }
}

@Composable
private fun TripStatsHeader(trip: Trip) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            label = "Distance",
            value = "%.1f".format(trip.totalDistanceMeters / 1000.0),
            unit = "KM",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Duration",
            value = "${trip.driveTimeMs / 60000}",
            unit = "MIN",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StatCard(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(4.dp))
                Text(unit, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(bottom = 4.dp))
            }
        }
    }
}

@Composable
private fun TimelineItem(event: TripEvent, isLast: Boolean) {
    val timelineColor = MaterialTheme.colorScheme.outlineVariant
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .drawBehind {
                if (!isLast) {
                    drawLine(
                        color = timelineColor,
                        start = Offset(24.dp.toPx(), 40.dp.toPx()),
                        end = Offset(24.dp.toPx(), size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
    ) {
        // Icon Circle
        Surface(
            modifier = Modifier.size(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = getEventIcon(event),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        // Content
        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Text(
                text = getEventTitle(event),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            getEventSubtitle(event)?.let {
                Text(text = it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(event.timestamp)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@Composable
private fun TripLifecycleControls(state: TripState, onAction: (String) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Trip Status: ${state::class.simpleName}", style = MaterialTheme.typography.labelLarge)
            when (state) {
                is TripState.Idle -> Button(onClick = { onAction("START") }, Modifier.fillMaxWidth()) { Text("Start Journey") }
                is TripState.Active -> Button(onClick = { onAction("PAUSE") }, Modifier.fillMaxWidth()) { Text("Pause Recording") }
                is TripState.Paused -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onAction("RESUME") }, Modifier.weight(1f)) { Text("Resume") }
                    OutlinedButton(onClick = { onAction("COMPLETE") }, Modifier.weight(1f)) { Text("End Trip") }
                }
                is TripState.Completed -> Text("This journey is preserved in your history.", style = MaterialTheme.typography.bodySmall)
                else -> CircularProgressIndicator(Modifier.size(24.dp).align(Alignment.CenterHorizontally))
            }
        }
    }
}

private fun getEventIcon(event: TripEvent): ImageVector = when (event) {
    is TripEvent.TripStarted -> Icons.Default.PlayArrow
    is TripEvent.TripCompleted -> Icons.Default.Flag
    is TripEvent.FuelStop -> Icons.Default.LocalGasStation
    is TripEvent.RestStop -> Icons.Default.Coffee
    is TripEvent.ScenicStop -> Icons.Default.Landscape
    is TripEvent.FoodStop -> Icons.Default.Restaurant
    is TripEvent.UserNote -> Icons.Default.EditNote
    is TripEvent.DestinationArrived -> Icons.Default.CheckCircle
    is TripEvent.WaypointArrived -> Icons.Default.LocationOn
    is TripEvent.UserMessage -> Icons.Default.Mic
    is TripEvent.AiMessage -> Icons.Default.Assistant
    else -> Icons.Default.Circle
}

private fun getEventTitle(event: TripEvent): String = when (event) {
    is TripEvent.TripStarted -> "Started Journey"
    is TripEvent.TripCompleted -> "Reached Final Destination"
    is TripEvent.FuelStop -> "Fuel Stop"
    is TripEvent.RestStop -> "Rest Stop"
    is TripEvent.ScenicStop -> "Scenic Point"
    is TripEvent.FoodStop -> "Food Break"
    is TripEvent.UserNote -> "Note Logged"
    is TripEvent.DestinationArrived -> "Arrived at Destination"
    is TripEvent.WaypointArrived -> "Reached Waypoint"
    is TripEvent.UserMessage -> "Asked Copilot"
    is TripEvent.AiMessage -> "Copilot Responded"
    else -> event::class.simpleName ?: "Event"
}

private fun getEventSubtitle(event: TripEvent): String? = when (event) {
    is TripEvent.FuelStop -> event.locationName
    is TripEvent.RestStop -> event.locationName
    is TripEvent.ScenicStop -> event.locationName
    is TripEvent.FoodStop -> event.locationName
    is TripEvent.UserNote -> event.text
    is TripEvent.WaypointArrived -> event.waypointName
    is TripEvent.UserMessage -> event.text
    is TripEvent.AiMessage -> event.text
    else -> null
}
