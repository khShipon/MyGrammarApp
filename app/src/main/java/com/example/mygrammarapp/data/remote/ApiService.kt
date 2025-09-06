package com.example.mygrammarapp.data.remote

import com.example.mygrammarapp.data.models.*
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    // Get Topics
    @GET("exec")
    suspend fun getTopics(
        @Query("action") action: String = "getTopics"
    ): Response<ApiResponse<Topic>>

    // Get Subtopics  
    @GET("exec")
    suspend fun getSubtopics(
        @Query("action") action: String = "getSubtopics"
    ): Response<ApiResponse<Subtopic>>

    // Get Content
    @GET("exec")
    suspend fun getContent(
        @Query("action") action: String = "getContent"
    ): Response<ApiResponse<Content>>

    // Get Exercises
    @GET("exec")
    suspend fun getExercises(
        @Query("action") action: String = "getExercises"
    ): Response<ApiResponse<Exercise>>
}
