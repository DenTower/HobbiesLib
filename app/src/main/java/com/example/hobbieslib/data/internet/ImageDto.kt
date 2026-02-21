package com.example.hobbieslib.data.internet

/** Это класс модели ответа от сервера.
 Он соответствует JSON-структуре, которую возвращает API.

 data class используется потому что это просто контейнер данных.
 Retrofit + Gson автоматически заполняют его значениями из JSON.*/
data class ImageResponse(
    val photos: List<Photo>
)

data class Photo(
    val src: Src
)

data class Src(
    val medium: String
)
