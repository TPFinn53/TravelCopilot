package com.example.travelcopilot.core.network

import kotlinx.coroutines.flow.StateFlow

interface INetworkMonitor {
    val isOnline: StateFlow<Boolean>
}