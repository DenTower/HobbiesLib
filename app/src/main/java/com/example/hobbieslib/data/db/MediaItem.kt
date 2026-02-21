package com.example.hobbieslib.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity говорит библиотеке Room:
// "Этот класс — таблица в базе данных".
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

fun Status.symbol(): String =
    when (this) {
        Status.PLANNED -> "☆"
        Status.IN_PROGRESS -> "▶"
        Status.DONE -> "✔"
    }