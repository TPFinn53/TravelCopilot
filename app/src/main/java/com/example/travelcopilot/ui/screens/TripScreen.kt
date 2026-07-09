package com.example.travelcopilot.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.viewmodel.trip.TripViewModel
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.example.travelcopilot.domain.state.TripState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripScreen(
    onOpenChat: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TripViewModel = hiltViewModel()
) {

    val trips by viewModel.trips.collectAsState()

    val activeTripId by viewModel.activeTripId.collectAsState()


    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text("Trips")
                }
            )
        }
    ) { padding ->

        if (trips.isEmpty()) {

            EmptyTripContent(
                padding
            )

        } else {

            TripListContent(
                trips = trips,
                activeTripId = activeTripId,
                padding = padding,

                onStartTrip = { tripId ->
                    viewModel.attachTrip(tripId)
                    viewModel.startTrip()
                },

                onPauseTrip = {
                    viewModel.pauseTrip()
                },

                onResumeTrip = {
                    viewModel.resumeTrip()
                },

                onCompleteTrip = {
                    viewModel.completeTrip()
                },

                onOpenChat = onOpenChat
            )
        }
    }
}


@Composable
private fun TripListContent(
    trips: List<Trip>,
    activeTripId: Long?,
    padding: PaddingValues,

    onStartTrip: (Long) -> Unit,
    onPauseTrip: () -> Unit,
    onResumeTrip: () -> Unit,
    onCompleteTrip: () -> Unit,

    onOpenChat: (Long) -> Unit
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

                onStartTrip = {
                    onStartTrip(trip.id)
                },

                onPauseTrip = onPauseTrip,
                onResumeTrip = onResumeTrip,
                onCompleteTrip = onCompleteTrip,

                onOpenChat = {
                    onOpenChat(trip.id)
                }
            )
        }
    }
}
@Composable
private fun EmptyTripContent(
    padding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "No trips yet",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = "Create a trip to begin your journey."
        )
    }
}
@Composable
private fun TripItem(
    trip: Trip,
    isActiveTrip: Boolean,

    onStartTrip: () -> Unit,
    onPauseTrip: () -> Unit,
    onResumeTrip: () -> Unit,
    onCompleteTrip: () -> Unit,

    onOpenChat: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = trip.name,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Destination: ${
                    trip.destination?.name ?: "Unknown"
                }"
            )

            Text(
                text = "State: ${trip.state::class.simpleName}"
            )

            if (isActiveTrip) {
                Text(
                    text = "ACTIVE TRIP",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Text(
                text = "Distance: %.2f km"
                    .format(
                        trip.totalDistanceMeters / 1000.0
                    )
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            when (trip.state) {

                // =================================================
                // IDLE
                // =================================================

                is TripState.Idle -> {

                    Button(
                        onClick = onStartTrip
                    ) {
                        Text("Start Trip")
                    }
                }


                // =================================================
                // TRANSITION STATES
                // =================================================

                is TripState.Starting,
                is TripState.Pausing,
                is TripState.Resuming,
                is TripState.Stopping -> {

                    Text(
                        text = "Updating trip status..."
                    )
                }


                // =================================================
                // ACTIVE
                // =================================================

                is TripState.Active -> {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Button(
                            onClick = onPauseTrip
                        ) {
                            Text("Pause")
                        }

                        Button(
                            onClick = onOpenChat
                        ) {
                            Text("Open Chat")
                        }
                    }
                }


                // =================================================
                // PAUSED
                // =================================================

                is TripState.Paused -> {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Button(
                            onClick = onResumeTrip
                        ) {
                            Text("Resume")
                        }

                        Button(
                            onClick = onCompleteTrip
                        ) {
                            Text("Complete Trip")
                        }

                        Button(
                            onClick = onOpenChat
                        ) {
                            Text("Open Chat")
                        }
                    }
                }


                // =================================================
                // COMPLETED
                // =================================================

                is TripState.Completed -> {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Trip completed"
                        )

                        Button(
                            onClick = onOpenChat
                        ) {
                            Text("View Chat")
                        }
                    }
                }


                // =================================================
                // ERROR
                // =================================================

                is TripState.Error -> {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Something went wrong",
                            color = MaterialTheme.colorScheme.error
                        )

                        Button(
                            onClick = onStartTrip
                        ) {
                            Text("Retry")
                        }

                        Button(
                            onClick = onOpenChat
                        ) {
                            Text("Open Chat")
                        }
                    }
                }
            }
        }
    }
}