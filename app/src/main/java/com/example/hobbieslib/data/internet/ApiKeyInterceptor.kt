package com.example.hobbieslib.data.internet

import okhttp3.Interceptor
import okhttp3.Response

class ApiKeyInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
            .newBuilder()
            .addHeader("Authorization", "wP8v3WhoiyeT8CBr1VDCfM0l7fyuH0rHotD5Zbynm6llvTnj7hkn7PGG")
            .build()

        return chain.proceed(request)
    }
}