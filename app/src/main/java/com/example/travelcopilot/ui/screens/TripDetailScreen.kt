package com.example.travelcopilot.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.viewmodel.trip.TripViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    navController: NavController,
    tripId: Long,
    modifier: Modifier = Modifier,
    viewModel: TripViewModel = hiltViewModel()
) {

    val trip by viewModel
        .observeTrip(tripId)
        .collectAsState(initial = null)

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(text = trip?.name ?: "Trip")
                }
            )
        }
    ) { padding ->

        val currentTrip = trip

        if (currentTrip == null) {
            LoadingTripContent(padding)
            return@Scaffold
        }

        TripDetailContent(
            trip = currentTrip,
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

            onOpenChat = {
                navController.navigate("chat/$tripId")
            }
        )
    }
}

@Composable
private fun LoadingTripContent(
    padding: PaddingValues
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentAlignment = Alignment.Center
    ) {

        CircularProgressIndicator()
    }
}

@Composable
private fun TripDetailContent(
    trip: Trip,
    padding: PaddingValues,

    onStartTrip: () -> Unit,
    onPauseTrip: () -> Unit,
    onResumeTrip: () -> Unit,
    onCompleteTrip: () -> Unit,

    onOpenChat: () -> Unit
) {

    val state = trip.state

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = trip.name,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Destination: ${trip.destinationName ?: "Unknown"}")
                Text("State: $state")
                Text("Distance: ${trip.totalDistanceMeters / 1000.0} km")
                Text("Drive Time: ${trip.driveTimeMs / 60000} min")
                Text("Idle Time: ${trip.idleTimeMs / 60000} min")
            }
        }

        when (state) {

            // =====================================================
            // IDLE
            // =====================================================

            is TripState.Idle -> {

                Button(
                    onClick = onStartTrip,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Trip")
                }
            }

            // =====================================================
            // TRANSITION STATES
            // =====================================================

            is TripState.Starting,
            is TripState.Pausing,
            is TripState.Resuming,
            is TripState.Stopping -> {

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            // =====================================================
            // ACTIVE
            // =====================================================

            is TripState.Active -> {

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Button(
                        onClick = onPauseTrip,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pause Trip")
                    }

                    Button(
                        onClick = onOpenChat,
                        modifier = Modifier.fillMaxWidth()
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
                        onClick = onResumeTrip,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Resume Trip")
                    }

                    Button(
                        onClick = onCompleteTrip,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Complete Trip")
                    }

                    Button(
                        onClick = onOpenChat,
                        modifier = Modifier.fillMaxWidth()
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

                    Text(
                        text = "Trip completed",
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Button(
                        onClick = onOpenChat,
                        modifier = Modifier.fillMaxWidth()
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

                    Text(
                        text = "Trip encountered an error",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Button(
                        onClick = onCompleteTrip,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Stop Trip")
                    }
                }
            }
        }
    }
}