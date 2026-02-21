package com.example.hobbieslib.data

import com.example.hobbieslib.data.db.MediaDao
import com.example.hobbieslib.data.db.MediaItem
import com.example.hobbieslib.data.internet.ImageApi
import javax.inject.Inject


// Репозиторий — это слой между ViewModel и источниками данных.
// Он решает: откуда брать данные — из базы, из сети или комбинировать.
class MediaRepository @Inject constructor(

    // DAO — объект доступа к базе данных (Room).
    // Через него выполняются SQL-операции.
    private val dao: MediaDao,

    // API интерфейс для сетевых запросов (через Retrofit).
    private val api: ImageApi
) {

    // Flow со списком всех элементов из базы.
    // Flow — поток данных, который автоматически обновляется,
    // если данные в базе изменятся.
    val items = dao.getAll()


    // suspend — функция корутины.
    // Это означает: её можно вызвать только внутри корутины
    // (асинхронный неблокирующий код).
    suspend fun add(item: MediaItem) {

        // Пытаемся получить картинку из интернета
        val imageUrl = try {

            // Запрос к API поиска изображений
            api.searchImages("${item.type.name} ${ item.title }")

                // список найденных фото
                .photos

                // берём первое
                .firstOrNull()

                // берём объект ссылок
                ?.src

                // берём ссылку среднего размера
                ?.medium

        } catch (e: Exception) {

            // Если сеть недоступна или API упал —
            // просто возвращаем null вместо ошибки
            null
        }

        // Сохраняем элемент в базу.
        // copy() создаёт копию data class с изменённым полем imageUri.
        dao.insert(item.copy(imageUri = imageUrl))
    }


    // Удаление элемента из базы
    suspend fun delete(item: MediaItem) =
        dao.delete(item)


    // Обновление элемента
    suspend fun update(item: MediaItem) {

        // Логика та же что в add — заново ищем картинку
        val imageUrl = try {
            api.searchImages("${item.type.name} ${ item.title }")
                .photos
                .firstOrNull()
                ?.src
                ?.medium
        } catch (e: Exception) {
            null
        }

        // Обновляем запись в базе
        dao.update(item.copy(imageUri = imageUrl))
    }
}