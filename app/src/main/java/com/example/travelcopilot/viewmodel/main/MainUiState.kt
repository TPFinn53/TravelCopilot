package com.example.travelcopilot.viewmodel.main

data class MainUiState(

    val darkTheme: Boolean = false,

    val isAppReady: Boolean = false,

    val hasLocationPermission: Boolean = false
)