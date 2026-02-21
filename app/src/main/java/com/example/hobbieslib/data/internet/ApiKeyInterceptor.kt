package com.example.hobbieslib.data.internet

import okhttp3.Interceptor
import okhttp3.Response

/** Класс перехватчика HTTP-запросов.
 Interceptor — интерфейс библиотеки OkHttp,
 который позволяет перехватывать любой сетевой запрос
 до отправки на сервер.*/
class ApiKeyInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {

        // Получаем оригинальный запрос,
        // который уже был создан Retrofit или другим кодом.
        val request = chain.request()
            .newBuilder()
            /* addHeader добавляет HTTP-заголовок.
             В данном случае мы добавляем Authorization —
             стандартный заголовок авторизации API.*/
            .addHeader(
                "Authorization",
                "wP8v3WhoiyeT8CBr1VDCfM0l7fyuH0rHotD5Zbynm6llvTnj7hkn7PGG"
            )
            .build()

        // chain.proceed(request)
        // отправляет изменённый запрос дальше по цепочке
        // (в интернет → на сервер API)
        return chain.proceed(request)
    }
}