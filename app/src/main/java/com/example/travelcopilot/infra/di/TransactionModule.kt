package com.example.travelcopilot.infra.di

import com.example.travelcopilot.core.transaction.RoomTripTransactionManager
import com.example.travelcopilot.core.transaction.TripTransactionManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class TransactionModule {

    @Binds
    abstract fun bindTripTransactionManager(
        impl: RoomTripTransactionManager
    ): TripTransactionManager
}