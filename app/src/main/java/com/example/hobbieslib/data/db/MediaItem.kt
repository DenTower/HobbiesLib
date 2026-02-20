package com.example.hobbieslib.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "media")
data class MediaItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,
    val type: MediaType,
    val status: Status,

    val progress: String? = null,
    val rating: Int? = null,
    val comment: String? = null,

    val imageUri: String? = null
)

enum class MediaType { BOOK, MOVIE, SERIES }
enum class Status { PLANNED, IN_PROGRESS, DONE }
