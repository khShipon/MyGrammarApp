package com.example.mygrammarapp.data.repository

import android.content.Context
import android.util.Log
import com.example.mygrammarapp.data.local.GrammarDatabase
import com.example.mygrammarapp.data.local.entities.*
import com.example.mygrammarapp.data.models.*
import com.example.mygrammarapp.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first

/**
 * Simplified repository that works exactly like direct API calls
 * but adds transparent caching in the background
 */
class SimpleGrammarRepository(
    private val apiService: ApiService,
    private val database: GrammarDatabase
) {
    private val dao = database.grammarDao()
    
    companion object {
        private const val TAG = "SimpleGrammarRepository"
        private const val CACHE_EXPIRY_MS = 24 * 60 * 60 * 1000L // 24 hours
    }
    
    // Get topics - works exactly like original API call
    suspend fun getTopics(): List<Topic> = withContext(Dispatchers.IO) {
        Log.d(TAG, "Getting topics...")
        
        try {
            // Try API first
            Log.d(TAG, "Making API call to getTopics...")
            val response = apiService.getTopics()
            Log.d(TAG, "Topics API Response code: ${response.code()}, message: ${response.message()}")
            
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                Log.d(TAG, "Topics API Response: error=${apiResponse.error}, data size=${apiResponse.data?.size}")
                Log.d(TAG, "Raw response body: $apiResponse")
                
                if (!apiResponse.error && !apiResponse.data.isNullOrEmpty()) {
                    val topics = apiResponse.data
                    
                    // Cache in background
                    try {
                        val cachedTopics = topics.map { topic ->
                            CachedTopic(
                                id = topic.topicID,
                                name = topic.topicName,
                                lastUpdated = System.currentTimeMillis()
                            )
                        }
                        dao.insertTopics(cachedTopics)
                        Log.d(TAG, "Cached ${cachedTopics.size} topics")
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to cache topics", e)
                    }
                    
                    return@withContext topics
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "API call failed", e)
        }
        
        // Fallback to cache
        try {
            val cachedTopics = dao.getAllTopics().first()
            if (cachedTopics.isNotEmpty()) {
                Log.d(TAG, "Returning ${cachedTopics.size} cached topics")
                return@withContext cachedTopics.map { cached: CachedTopic ->
                    Topic(_topicID = cached.id, topicName = cached.name)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get cached topics", e)
        }
        
        Log.d(TAG, "No topics available")
        return@withContext emptyList()
    }
    
    // Get subtopics - works exactly like original API call
    suspend fun getSubtopics(topicId: String): List<Subtopic> = withContext(Dispatchers.IO) {
        Log.d(TAG, "Getting subtopics for topic: $topicId")
        
        try {
            // Try API first
            val response = apiService.getSubtopics()
            Log.d(TAG, "Subtopics API Response code: ${response.code()}")
            
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                Log.d(TAG, "Subtopics API Response: error=${apiResponse.error}, data size=${apiResponse.data?.size}")
                
                if (!apiResponse.error && !apiResponse.data.isNullOrEmpty()) {
                    val allSubtopics = apiResponse.data
                    Log.d(TAG, "All subtopics from API: ${allSubtopics.size} total")
                    
                    // Log first few subtopics for debugging
                    allSubtopics.take(5).forEachIndexed { index, subtopic ->
                        Log.d(TAG, "Raw subtopic $index: ID='${subtopic.subtopicID}', TopicID='${subtopic.topicID}', Name='${subtopic.subtopicName}'")
                    }
                    
                    Log.d(TAG, "Looking for subtopics with TopicID = '$topicId'")
                    val filteredSubtopics = allSubtopics.filter { it.topicID == topicId }
                    Log.d(TAG, "Filtered ${filteredSubtopics.size} subtopics for topic $topicId")
                    
                    // Log filtered subtopics
                    filteredSubtopics.forEachIndexed { index, subtopic ->
                        Log.d(TAG, "Filtered subtopic $index: ID='${subtopic.subtopicID}', TopicID='${subtopic.topicID}', Name='${subtopic.subtopicName}'")
                    }
                    
                    // Cache in background
                    try {
                        val cachedSubtopics = filteredSubtopics.map { subtopic ->
                            CachedSubtopic(
                                id = subtopic.subtopicID,
                                topicId = subtopic.topicID,
                                name = subtopic.subtopicName,
                                lastUpdated = System.currentTimeMillis()
                            )
                        }
                        dao.insertSubtopics(cachedSubtopics)
                        Log.d(TAG, "Cached ${cachedSubtopics.size} subtopics")
                    } catch (e: Exception) {
                        Log.e(TAG, "Failed to cache subtopics", e)
                    }
                    
                    return@withContext filteredSubtopics
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Subtopics API call failed", e)
        }
        
        // Fallback to cache
        try {
            val cachedSubtopics = dao.getSubtopicsByTopicId(topicId).first()
            if (cachedSubtopics.isNotEmpty()) {
                Log.d(TAG, "Returning ${cachedSubtopics.size} cached subtopics")
                return@withContext cachedSubtopics.map { cached: CachedSubtopic ->
                    Subtopic(
                        _subtopicID = cached.id,
                        _topicID = cached.topicId,
                        subtopicName = cached.name
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get cached subtopics", e)
        }
        
        Log.d(TAG, "No subtopics available")
        return@withContext emptyList()
    }
    
    // Get content - works exactly like original API call
    suspend fun getContent(subtopicId: String): String = withContext(Dispatchers.IO) {
        Log.d(TAG, "Getting content for subtopic: $subtopicId")
        
        try {
            // Try API first
            val response = apiService.getContent()
            Log.d(TAG, "Content API Response code: ${response.code()}")
            
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                Log.d(TAG, "Content API Response: error=${apiResponse.error}, data size=${apiResponse.data?.size}")
                
                if (!apiResponse.error && !apiResponse.data.isNullOrEmpty()) {
                    val allContent = apiResponse.data
                    Log.d(TAG, "All content from API: ${allContent.size} total")
                    
                    // Log first few content items for debugging
                    allContent.take(3).forEachIndexed { index, contentItem ->
                        Log.d(TAG, "Raw content $index: ContentID='${contentItem.contentID}', SubtopicID='${contentItem.subtopicID}', Content='${contentItem.contentBody.take(50)}...'")
                    }
                    
                    Log.d(TAG, "Looking for content with SubtopicID = '$subtopicId'")
                    val content = allContent.find { it.subtopicID == subtopicId }
                    
                    if (content != null) {
                        Log.d(TAG, "Found content for subtopic $subtopicId")
                        
                        // Cache in background
                        try {
                            dao.insertContent(
                                CachedContent(
                                    subtopicId = subtopicId,
                                    content = content.contentBody,
                                    lastUpdated = System.currentTimeMillis()
                                )
                            )
                            Log.d(TAG, "Cached content")
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to cache content", e)
                        }
                        
                        return@withContext content.contentBody
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Content API call failed", e)
        }
        
        // Fallback to cache
        try {
            val cachedContent = dao.getContentBySubtopicId(subtopicId)
            if (cachedContent != null) {
                Log.d(TAG, "Returning cached content")
                return@withContext cachedContent.content
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get cached content", e)
        }
        
        Log.d(TAG, "No content available")
        return@withContext "Content not found. Please check your internet connection."
    }
    
    // Get exercise - works exactly like original API call
    suspend fun getExercise(subtopicId: String): String = withContext(Dispatchers.IO) {
        Log.d(TAG, "Getting exercise for subtopic: $subtopicId")
        
        try {
            // Try API first
            val response = apiService.getExercises()
            Log.d(TAG, "Exercise API Response code: ${response.code()}")
            
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                Log.d(TAG, "Exercise API Response: error=${apiResponse.error}, data size=${apiResponse.data?.size}")
                
                if (!apiResponse.error && !apiResponse.data.isNullOrEmpty()) {
                    val allExercises = apiResponse.data
                    val exercise = allExercises.find { it.subtopicID == subtopicId }
                    
                    if (exercise != null) {
                        Log.d(TAG, "Found exercise for subtopic $subtopicId")
                        
                        // Cache in background
                        try {
                            dao.insertExercise(
                                CachedExercise(
                                    subtopicId = subtopicId,
                                    exercise = exercise.exerciseBody,
                                    lastUpdated = System.currentTimeMillis()
                                )
                            )
                            Log.d(TAG, "Cached exercise")
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to cache exercise", e)
                        }
                        
                        return@withContext exercise.exerciseBody
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exercise API call failed", e)
        }
        
        // Fallback to cache
        try {
            val cachedExercise = dao.getExerciseBySubtopicId(subtopicId)
            if (cachedExercise != null) {
                Log.d(TAG, "Returning cached exercise")
                return@withContext cachedExercise.exercise
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get cached exercise", e)
        }
        
        Log.d(TAG, "No exercise available")
        return@withContext "Exercise not found. Please check your internet connection."
    }
}
