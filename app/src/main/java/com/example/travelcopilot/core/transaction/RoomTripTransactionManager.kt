package com.example.travelcopilot.core.transaction

import androidx.room.withTransaction
import com.example.travelcopilot.data.local.AppDatabase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomTripTransactionManager @Inject constructor(
    private val database: AppDatabase
) : TripTransactionManager {

    override suspend fun runTripTransaction(
        block: suspend () -> Unit
    ) {

        database.withTransaction {
            block()
        }
    }
}