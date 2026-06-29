package com.example.travelcopilot.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.travelcopilot.data.local.dao.ChatDao
import com.example.travelcopilot.data.local.dao.TripDao
import com.example.travelcopilot.data.local.dao.TripEventDao
import com.example.travelcopilot.data.local.dao.TripLocationDao
import com.example.travelcopilot.data.local.entity.TripEntity
import com.example.travelcopilot.data.local.entity.TripEventEntity
import com.example.travelcopilot.data.local.entity.ChatMessageEntity
import com.example.travelcopilot.data.local.entity.TripLocationEntity
import com.example.travelcopilot.data.local.entity.TripWaypointEntity
import com.example.travelcopilot.data.local.dao.TripSnapshotDao
import com.example.travelcopilot.data.local.dao.TripWaypointDao
import com.example.travelcopilot.data.local.dao.WaypointCatalogDao
import com.example.travelcopilot.data.local.entity.TripSnapshotEntity
import com.example.travelcopilot.data.local.entity.CatalogWaypointEntity

@Database(
    entities = [
        TripEntity::class,
        TripEventEntity::class,
        ChatMessageEntity::class,
        TripLocationEntity::class,
        TripWaypointEntity::class,
        TripSnapshotEntity::class,
        CatalogWaypointEntity::class
    ],
    version = 2,
    exportSchema = true
)

abstract class AppDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun tripEventDao(): TripEventDao
    abstract fun chatDao(): ChatDao
    abstract fun tripLocationDao(): TripLocationDao
    abstract fun waypointDao(): TripWaypointDao
    abstract fun tripSnapshotDao(): TripSnapshotDao
    abstract fun waypointCatalogDao(): WaypointCatalogDao
}
