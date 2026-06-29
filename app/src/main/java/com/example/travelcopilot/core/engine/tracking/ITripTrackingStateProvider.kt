package com.example.travelcopilot.core.engine.tracking

interface ITripTrackingStateProvider {

    fun latitude(): Double

    fun longitude(): Double

    fun totalDistanceMeters(): Double
}