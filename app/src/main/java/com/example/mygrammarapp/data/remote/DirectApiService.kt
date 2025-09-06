package com.example.mygrammarapp.data.remote

import android.util.Log
import com.example.mygrammarapp.data.models.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object DirectApiService {
    private const val TAG = "DirectApiService"
    private const val BASE_URL = "https://script.google.com/macros/s/AKfycbw-19MIL5Y8QrC43Fh7Jv8WpjbPg9k0tEjefQuYyD794BQbOqa3J0Cw9-EZtYlTTsJv/exec"
    
    suspend fun getTopicsDirectly(): List<Topic> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL?action=getTopics")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Response Code: $responseCode")
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                Log.d(TAG, "Response: $response")
                
                // Parse the response
                val gson = Gson()
                val apiResponseType = object : TypeToken<ApiResponse<Topic>>() {}.type
                val apiResponse: ApiResponse<Topic> = gson.fromJson(response, apiResponseType)
                
                return@withContext apiResponse.data ?: emptyList()
            } else {
                Log.e(TAG, "HTTP Error: $responseCode")
                return@withContext emptyList()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching topics", e)
            return@withContext emptyList()
        }
    }
    
    suspend fun getSubtopicsDirectly(): List<Subtopic> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL?action=getSubtopics")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Subtopics Response Code: $responseCode")
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                Log.d(TAG, "Subtopics Response: $response")
                
                // Parse the response
                val gson = Gson()
                val apiResponseType = object : TypeToken<ApiResponse<Subtopic>>() {}.type
                val apiResponse: ApiResponse<Subtopic> = gson.fromJson(response, apiResponseType)
                
                return@withContext apiResponse.data ?: emptyList()
            } else {
                Log.e(TAG, "HTTP Error: $responseCode")
                return@withContext emptyList()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching subtopics", e)
            return@withContext emptyList()
        }
    }
    
    suspend fun getContentDirectly(): List<Content> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL?action=getContent")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Content Response Code: $responseCode")
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                Log.d(TAG, "Content Response: $response")
                
                // Parse the response
                val gson = Gson()
                val apiResponseType = object : TypeToken<ApiResponse<Content>>() {}.type
                val apiResponse: ApiResponse<Content> = gson.fromJson(response, apiResponseType)
                
                return@withContext apiResponse.data ?: emptyList()
            } else {
                Log.e(TAG, "HTTP Error: $responseCode")
                return@withContext emptyList()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching content", e)
            return@withContext emptyList()
        }
    }
    
    suspend fun getExercisesDirectly(): List<Exercise> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL?action=getExercises")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            
            val responseCode = connection.responseCode
            Log.d(TAG, "Exercises Response Code: $responseCode")
            
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                Log.d(TAG, "Exercises Response: $response")
                
                // Parse the response
                val gson = Gson()
                val apiResponseType = object : TypeToken<ApiResponse<Exercise>>() {}.type
                val apiResponse: ApiResponse<Exercise> = gson.fromJson(response, apiResponseType)
                
                return@withContext apiResponse.data ?: emptyList()
            } else {
                Log.e(TAG, "HTTP Error: $responseCode")
                return@withContext emptyList()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching exercises", e)
            return@withContext emptyList()
        }
    }
}
