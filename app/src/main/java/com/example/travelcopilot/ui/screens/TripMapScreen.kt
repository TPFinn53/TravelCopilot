package com.example.travelcopilot.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.travelcopilot.ui.navigation.TripMapAction
import com.example.travelcopilot.viewmodel.map.TripMapUiState

@Composable
fun TripMapScreen(
    uiState: TripMapUiState,
    onAction: (TripMapAction) -> Unit,
    modifier: Modifier = Modifier
){

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Trip Navigation",
            style = MaterialTheme.typography.headlineSmall
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    "Trip Name",
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    uiState.tripName
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    "Destination",
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    uiState.destinationName ?: "No destination"
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    "Trip State",
                    style = MaterialTheme.typography.labelLarge
                )

                Text(
                    uiState.tripState::class.simpleName ?: "Unknown"
                )
            }
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )
    }
}
