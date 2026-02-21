package com.example.hobbieslib.data.internet

import retrofit2.http.GET
import retrofit2.http.Query

// Интерфейс с http запросами, в данном случае один GET-запрос
interface ImageApi {

    @GET("v1/search")
    suspend fun searchImages(
        @Query("query") query: String,
        @Query("per_page") perPage: Int = 1
    ): ImageResponse
}