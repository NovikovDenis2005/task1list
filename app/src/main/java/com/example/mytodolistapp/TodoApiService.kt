package com.example.mytodolistapp

import retrofit2.http.GET

interface TodoApiService {
    @GET("tasks")
    suspend fun loadAllTasks(): List<Task>
}