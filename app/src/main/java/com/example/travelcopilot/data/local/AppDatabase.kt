package com.example.travelcopilot.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.travelcopilot.data.local.converter.TripStateConverter
import com.example.travelcopilot.data.local.dao.ChatDao
import com.example.travelcopilot.data.local.dao.TripDao
import com.example.travelcopilot.data.local.dao.TripEventDao
import com.example.travelcopilot.data.local.dao.TripLocationDao
import com.example.travelcopilot.data.local.dao.WaypointDao
import com.example.travelcopilot.data.local.entity.TripEntity
import com.example.travelcopilot.data.local.entity.TripEventEntity
import com.example.travelcopilot.data.local.entity.ChatMessageEntity
import com.example.travelcopilot.data.local.entity.TripLocationEntity
import com.example.travelcopilot.data.local.entity.WaypointEntity
import com.example.travelcopilot.data.local.dao.TripSnapshotDao
import com.example.travelcopilot.data.local.entity.TripSnapshotEntity

@Database(
    entities = [
        TripEntity::class,
        TripEventEntity::class,
        ChatMessageEntity::class,
        TripLocationEntity::class,
        WaypointEntity::class,
        TripSnapshotEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(
    TripStateConverter::class
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun tripEventDao(): TripEventDao
    abstract fun chatDao(): ChatDao
    abstract fun tripLocationDao(): TripLocationDao
    abstract fun waypointDao(): WaypointDao
    abstract fun tripSnapshotDao(): TripSnapshotDao
}
