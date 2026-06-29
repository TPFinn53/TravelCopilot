package com.example.travelcopilot.infra.network.directions

import com.example.travelcopilot.infra.network.directions.dto.ValueDto

data class LegDto(
    val steps: List<StepDto>,
    val distance: ValueDto,
    val duration: ValueDto
)