package com.example.travelcopilot.core.statemachine.trip

class InvalidTripTransitionException(
    message: String
) : IllegalStateException(message)