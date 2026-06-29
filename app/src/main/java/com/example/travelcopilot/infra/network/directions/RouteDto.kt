package com.example.travelcopilot.infra.network.directions

data class RouteDto(
    val legs: List<LegDto>,
    val overview_polyline: PolylineDto
)