package com.example.travelcopilot.core.statemachine.trip

sealed class TripAction {
    data object StartTrip : TripAction()

    data object StartSuccess : TripAction()

    data object PauseTrip : TripAction()
    data object PauseSuccess : TripAction()

    data object ResumeTrip : TripAction()
    data object ResumeSuccess : TripAction()

    data object StopTrip : TripAction()
    data object StopSuccess : TripAction()

    data object Cancel : TripAction()
    data object Fail : TripAction()

    data object Reset : TripAction()
}