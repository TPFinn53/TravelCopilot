package com.example.travelcopilot.infra.network.directions

data class StepDto(
    val html_instructions: String,
    val distance: DistanceDto,
    val end_location: LatLngDto
)