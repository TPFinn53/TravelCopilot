package com.example.travelcopilot.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.travelcopilot.data.local.dao.*
import com.example.travelcopilot.data.local.entity.*

@Database(
    entities = [
        TripEntity::class,
        TripEventEntity::class,
        ChatMessageEntity::class,
        TripLocationEntity::class,
        TripSnapshotEntity::class,
        CatalogWaypointEntity::class,
        WaypointEntity::class,
        TripSummaryEntity::class,
        MemoryItem::class
    ],
    version = 6,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun tripEventDao(): TripEventDao
    abstract fun chatDao(): ChatDao
    abstract fun tripLocationDao(): TripLocationDao
    abstract fun waypointDao(): WaypointDao
    abstract fun tripSnapshotDao(): TripSnapshotDao
    abstract fun waypointCatalogDao(): WaypointCatalogDao
    abstract fun tripSummaryDao(): TripSummaryDao
    abstract fun memoryDao(): MemoryDao
}
