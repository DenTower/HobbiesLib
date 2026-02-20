package com.example.hobbieslib.data

import com.example.hobbieslib.data.db.MediaDao
import com.example.hobbieslib.data.db.MediaItem
import com.example.hobbieslib.data.internet.ImageApi
import javax.inject.Inject


class MediaRepository @Inject constructor(
    private val dao: MediaDao,
    private val api: ImageApi
) {

    val items = dao.getAll()

    suspend fun add(item: MediaItem) {
        val imageUrl = try {
            api.searchImages("${item.type.name} ${ item.title }")
                .photos
                .firstOrNull()
                ?.src
                ?.medium
        } catch (e: Exception) {
            null
        }

        dao.insert(item.copy(imageUri = imageUrl))
    }

    suspend fun delete(item: MediaItem) = dao.delete(item)

    suspend fun update(item: MediaItem) {
        val imageUrl = try {
            api.searchImages("${item.type.name} ${ item.title }")
                .photos
                .firstOrNull()
                ?.src
                ?.medium
        } catch (e: Exception) {
            null
        }

        dao.update(item.copy(imageUri = imageUrl))
    }
}