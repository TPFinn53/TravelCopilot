package com.example.travelcopilot.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.viewmodel.trip.TripViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripScreen(
    onOpenChat: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TripViewModel = hiltViewModel()
) {

    val trips by viewModel.trips.collectAsState()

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

            EmptyTripContent(padding)

        } else {

            TripListContent(
                trips = trips,
                padding = padding,

                onStartTrip = {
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

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Create a trip to begin your journey."
        )
    }
}

@Composable
private fun TripListContent(
    trips: List<Trip>,
    padding: PaddingValues,

    onStartTrip: () -> Unit,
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

                onStartTrip = onStartTrip,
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
fun TripItem(
    trip: Trip,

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

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Destination: ${trip.destinationName ?: "Unknown"}"
            )

            Text(
                text = "State: ${trip.state::class.simpleName}"
            )

            Text(
                text = "Distance: ${trip.totalDistanceMeters / 1000.0} km"
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (trip.state) {

                // =====================================================
                // READY
                // =====================================================

                is TripState.Idle -> {

                    Button(
                        onClick = onStartTrip
                    ) {
                        Text("Start Trip")
                    }
                }

                // =====================================================
                // TRANSITIONAL
                // =====================================================

                is TripState.Starting,
                is TripState.Pausing,
                is TripState.Resuming,
                is TripState.Stopping -> {

                    Text("Updating trip status...")
                }

                // =====================================================
                // ACTIVE
                // =====================================================

                is TripState.Active -> {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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

                // =====================================================
                // PAUSED
                // =====================================================

                is TripState.Paused -> {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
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

                // =====================================================
                // COMPLETED
                // =====================================================

                is TripState.Completed -> {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text("Trip completed")

                        Button(
                            onClick = onOpenChat
                        ) {
                            Text("View Chat")
                        }
                    }
                }

                // =====================================================
                // ERROR
                // =====================================================

                is TripState.Error -> {

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text("Something went wrong")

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