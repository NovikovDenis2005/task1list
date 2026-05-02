package com.example.mytodolistapp

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiFactory {
    private const val BASE_URL = "https://myserver.com/"

    private val mockInterceptor = Interceptor { chain ->
        val jsonResponse = """
            [
                {"id": 1, "text": "Задача из интернета", "deadline": 1736287200000, "isCompleted": false, "isImportant": true},
                {"id": 2, "text": "Всё работает!", "deadline": 1736373600000, "isCompleted": true, "isImportant": false}
            ]
        """.trimIndent()

        Response.Builder()
            .request(chain.request())
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(jsonResponse.toResponseBody("application/json".toMediaTypeOrNull()))
            .addHeader("content-type", "application/json")
            .build()
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(mockInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: TodoApiService = retrofit.create(TodoApiService::class.java)
}