package com.example.travelcopilot.viewmodel.main

sealed class MainEvent {

    data class SetTheme(
        val enabled: Boolean
    ) : MainEvent()

    data object InitializeApp : MainEvent()
}