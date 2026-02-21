package com.example.hobbieslib.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Функции запросов к бд
@Dao
interface MediaDao {

    @Query("SELECT * FROM media")
    fun getAll(): Flow<List<MediaItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: MediaItem)

    @Delete
    suspend fun delete(item: MediaItem)

    @Update
    suspend fun update(item: MediaItem)
}