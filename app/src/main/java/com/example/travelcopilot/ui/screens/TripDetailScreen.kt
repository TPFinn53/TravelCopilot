package com.example.travelcopilot.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.state.TripState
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
                    Text(
                        trip?.name ?: "Trip"
                    )
                }
            )
        }

    ) { padding ->


        val currentTrip = trip


        if (currentTrip == null) {

            LoadingTripContent(
                padding = padding
            )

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
                navController.navigate(
                    "chat/${currentTrip.id}"
                )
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


                Spacer(
                    modifier = Modifier.height(8.dp)
                )


                Text(
                    text =
                        "Destination: ${
                            trip.destination?.name
                                ?.ifBlank {
                                    trip.destination.query
                                }
                                ?: "Unknown"
                        }"
                )


                Text(
                    text = "Waypoints: ${trip.waypoints.size}"
                )


                Text(
                    text = "State: ${trip.state}"
                )


                Text(
                    text =
                        "Distance: %.2f km"
                            .format(
                                trip.totalDistanceMeters / 1000.0
                            )
                )


                Text(
                    text =
                        "Drive Time: ${trip.driveTimeMs / 60000} min"
                )


                Text(
                    text =
                        "Idle Time: ${trip.idleTimeMs / 60000} min"
                )
            }
        }



        when (trip.state) {


            is TripState.Idle -> {

                Button(
                    onClick = onStartTrip,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start Trip")
                }
            }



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



            is TripState.Completed -> {


                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {


                    Text("Trip completed")


                    Button(
                        onClick = onOpenChat,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Chat")
                    }
                }
            }



            is TripState.Error -> {


                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {


                    Text(
                        text = "Trip encountered an error",
                        color = MaterialTheme.colorScheme.error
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