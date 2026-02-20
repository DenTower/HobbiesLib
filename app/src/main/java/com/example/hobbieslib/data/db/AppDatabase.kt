package com.example.hobbieslib.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [MediaItem::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): MediaDao
}