package com.example.hobbieslib.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

// Конфигурация для создания базы данных
@Database(
    entities = [MediaItem::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): MediaDao
}