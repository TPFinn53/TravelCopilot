package com.example.travelcopilot.core.transaction

interface TripTransactionManager {

    suspend fun runTripTransaction(
        block: suspend () -> Unit
    )
}