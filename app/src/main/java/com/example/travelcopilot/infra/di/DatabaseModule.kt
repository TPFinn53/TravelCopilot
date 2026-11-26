package com.example.travelcopilot.infra.di

import android.content.Context
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Room
import com.example.travelcopilot.data.local.AppDatabase
import com.example.travelcopilot.data.local.dao.ChatDao
import com.example.travelcopilot.data.local.dao.MemoryDao
import com.example.travelcopilot.data.local.dao.TripDao
import com.example.travelcopilot.data.local.dao.TripEventDao
import com.example.travelcopilot.data.local.dao.TripLocationDao
import com.example.travelcopilot.data.local.dao.TripSnapshotDao
import com.example.travelcopilot.data.local.dao.TripSummaryDao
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
    private val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE TABLE chat_messages_new (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `tripId` INTEGER, `text` TEXT NOT NULL, `role` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `isVoice` INTEGER NOT NULL DEFAULT 0)")
            db.execSQL("INSERT INTO chat_messages_new (id, tripId, text, role, timestamp, isVoice) SELECT id, tripId, text, role, timestamp, 0 FROM chat_messages")
            db.execSQL("DROP TABLE chat_messages")
            db.execSQL("ALTER TABLE chat_messages_new RENAME TO chat_messages")
        }
    }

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
            .addMigrations(MIGRATION_5_6)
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

    // =========================================================
    // TRIP SUMMARY DAO
    // =========================================================
    @Provides
    @Singleton
    fun provideTripSummaryDao(
        database: AppDatabase
    ): TripSummaryDao =
        database.tripSummaryDao()

    // =========================================================
    // MEMORY DAO
    // =========================================================
    @Provides
    @Singleton
    fun provideMemoryDao(
        database: AppDatabase
    ): MemoryDao =
        database.memoryDao()
}