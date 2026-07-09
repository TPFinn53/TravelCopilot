package com.example.travelcopilot.infra.di

import android.content.Context
import androidx.room.Room
import com.example.travelcopilot.data.local.AppDatabase
import com.example.travelcopilot.data.local.dao.ChatDao
import com.example.travelcopilot.data.local.dao.TripDao
import com.example.travelcopilot.data.local.dao.TripEventDao
import com.example.travelcopilot.data.local.dao.TripLocationDao
import com.example.travelcopilot.data.local.dao.TripSnapshotDao
import com.example.travelcopilot.data.local.dao.WaypointCatalogDao
import com.example.travelcopilot.data.local.dao.WaypointDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // =========================================================
    // DATABASE
    // =========================================================

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {

        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "travelcopilot.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    // =========================================================
    // TRIP DAO
    // =========================================================

    @Provides
    @Singleton
    fun provideTripDao(
        database: AppDatabase
    ): TripDao =
        database.tripDao()

    // =========================================================
    // CHAT DAO
    // =========================================================

    @Provides
    @Singleton
    fun provideChatDao(
        database: AppDatabase
    ): ChatDao =
        database.chatDao()

    // =========================================================
    // EVENT DAO
    // =========================================================

    @Provides
    @Singleton
    fun provideTripEventDao(
        database: AppDatabase
    ): TripEventDao =
        database.tripEventDao()

    // =========================================================
    // SNAPSHOT DAO
    // =========================================================

    @Provides
    @Singleton
    fun provideTripSnapshotDao(
        database: AppDatabase
    ): TripSnapshotDao =
        database.tripSnapshotDao()

    // =========================================================
    // LOCATION DAO
    // =========================================================
    @Provides
    fun provideTripLocationDao(
        db: AppDatabase
    ): TripLocationDao =
        db.tripLocationDao()

    // =========================================================
    // CATALOG WAYPOINT DAO
    // =========================================================
    @Provides
    @Singleton
    fun provideWaypointCatalogDao(
        database: AppDatabase
    ): WaypointCatalogDao =
        database.waypointCatalogDao()

    // =========================================================
    // WAYPOINT DAO
    // =========================================================
    @Provides
    @Singleton
    fun provideWaypointDao(
        database: AppDatabase
    ): WaypointDao =
        database.waypointDao()
}