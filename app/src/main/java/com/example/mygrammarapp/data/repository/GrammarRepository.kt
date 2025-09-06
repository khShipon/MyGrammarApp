package com.example.mygrammarapp.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.mygrammarapp.data.local.GrammarDatabase
import com.example.mygrammarapp.data.local.PreferencesManager
import com.example.mygrammarapp.data.local.dao.GrammarDao
import com.example.mygrammarapp.data.local.entities.*
import com.example.mygrammarapp.data.models.*
import com.example.mygrammarapp.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.security.MessageDigest

class GrammarRepository(
    private val context: Context,
    private val apiService: ApiService,
    private val database: GrammarDatabase
) {
    private val dao: GrammarDao = database.grammarDao()
    private val prefsManager = PreferencesManager(context)
    
    companion object {
        private const val TAG = "GrammarRepository"
        private const val CACHE_VALIDITY_HOURS = 24
    }
    
    // Get topics with cache-first strategy
    fun getTopics(): Flow<List<Topic>> = flow {
        // First, emit cached data
        val cachedTopics = dao.getAllTopics().first()
        if (cachedTopics.isNotEmpty()) {
            emit(cachedTopics.map { it.toTopic() })
        }
        
        // If no cached data, try to fetch from remote immediately
        if (cachedTopics.isEmpty() || shouldSync()) {
            try {
                syncTopicsFromRemote()
                // Emit updated data after sync
                val updatedTopics = dao.getAllTopics().first()
                if (updatedTopics.isNotEmpty()) {
                    emit(updatedTopics.map { it.toTopic() })
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to sync topics", e)
                // If sync fails and we have no cached data, emit empty list to trigger demo data
                if (cachedTopics.isEmpty()) {
                    emit(emptyList())
                }
            }
        }
    }.flowOn(Dispatchers.IO)
    
    // Get subtopics with cache-first strategy
    fun getSubtopics(topicId: String): Flow<List<Subtopic>> = flow {
        // First, emit cached data
        val cachedSubtopics = dao.getSubtopicsByTopicId(topicId).first()
        if (cachedSubtopics.isNotEmpty()) {
            emit(cachedSubtopics.map { it.toSubtopic() })
        }
        
        // If no cached data, try to fetch from remote immediately
        if (cachedSubtopics.isEmpty() || shouldSync()) {
            try {
                syncSubtopicsFromRemote(topicId)
                // Emit updated data after sync
                val updatedSubtopics = dao.getSubtopicsByTopicId(topicId).first()
                if (updatedSubtopics.isNotEmpty()) {
                    emit(updatedSubtopics.map { it.toSubtopic() })
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to sync subtopics", e)
                if (cachedSubtopics.isEmpty()) {
                    emit(emptyList())
                }
            }
        }
    }.flowOn(Dispatchers.IO)
    
    // Get content with cache-first strategy
    suspend fun getContent(subtopicId: String): ContentResponse = withContext(Dispatchers.IO) {
        Log.d(TAG, "Getting content for subtopic: $subtopicId")
        
        // Check cached content first
        val cachedContent = dao.getContentBySubtopicId(subtopicId)
        Log.d(TAG, "Cached content exists: ${cachedContent != null}")
        
        // If we have network, always try to fetch fresh data
        if (isNetworkAvailable()) {
            try {
                val response = apiService.getContent()
                Log.d(TAG, "Content API Response Code: ${response.code()}")
                
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    Log.d(TAG, "Content API Response: error=${apiResponse.error}, data size=${apiResponse.data?.size}")
                    
                    if (!apiResponse.error && apiResponse.data != null) {
                        val contentList = apiResponse.data
                        val content = contentList.find { it.subtopicID == subtopicId }
                        Log.d(TAG, "Found content for subtopic $subtopicId: ${content != null}")
                        
                        if (content != null) {
                            // Cache the new content
                            dao.insertContent(
                                CachedContent(
                                    subtopicId = subtopicId,
                                    content = content.contentBody,
                                    lastUpdated = System.currentTimeMillis()
                                )
                            )
                            Log.d(TAG, "Content cached and returned")
                            return@withContext ContentResponse(content.contentBody)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to fetch content from remote", e)
            }
        }
        
        // Return cached content if available
        return@withContext if (cachedContent != null) {
            Log.d(TAG, "Returning cached content")
            ContentResponse(cachedContent.content)
        } else {
            Log.d(TAG, "No content available, returning default message")
            ContentResponse("Content is being loaded. Please check your internet connection and try again.")
        }
    }
    
    // Get exercise with cache-first strategy
    suspend fun getExercise(subtopicId: String): ExerciseResponse = withContext(Dispatchers.IO) {
        Log.d(TAG, "Getting exercise for subtopic: $subtopicId")
        
        // Check cached exercise first
        val cachedExercise = dao.getExerciseBySubtopicId(subtopicId)
        Log.d(TAG, "Cached exercise exists: ${cachedExercise != null}")
        
        // If we have network, always try to fetch fresh data
        if (isNetworkAvailable()) {
            try {
                val response = apiService.getExercises()
                Log.d(TAG, "Exercise API Response Code: ${response.code()}")
                
                if (response.isSuccessful && response.body() != null) {
                    val apiResponse = response.body()!!
                    Log.d(TAG, "Exercise API Response: error=${apiResponse.error}, data size=${apiResponse.data?.size}")
                    
                    if (!apiResponse.error && apiResponse.data != null) {
                        val exerciseList = apiResponse.data
                        val exercise = exerciseList.find { it.subtopicID == subtopicId }
                        Log.d(TAG, "Found exercise for subtopic $subtopicId: ${exercise != null}")
                        
                        if (exercise != null) {
                            // Cache the new exercise
                            dao.insertExercise(
                                CachedExercise(
                                    subtopicId = subtopicId,
                                    exercise = exercise.exerciseBody,
                                    lastUpdated = System.currentTimeMillis()
                                )
                            )
                            Log.d(TAG, "Exercise cached and returned")
                            return@withContext ExerciseResponse(exercise.exerciseBody)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to fetch exercise from remote", e)
            }
        }
        
        // Return cached exercise if available
        return@withContext if (cachedExercise != null) {
            Log.d(TAG, "Returning cached exercise")
            ExerciseResponse(cachedExercise.exercise)
        } else {
            Log.d(TAG, "No exercise available, returning default message")
            ExerciseResponse("Exercise is being loaded. Please check your internet connection and try again.")
        }
    }
    
    // Force sync from remote
    suspend fun forceSync() = withContext(Dispatchers.IO) {
        try {
            // Fetch all data from remote
            val response = apiService.getTopics()
            if (response.isSuccessful && response.body() != null) {
                val topics = response.body()!!.data ?: emptyList()
                val cachedTopics = topics.map { topic ->
                    CachedTopic(
                        id = topic.topicID,
                        name = topic.topicName,
                        lastUpdated = System.currentTimeMillis()
                    )
                }
                
                // Save to database
                dao.insertTopics(cachedTopics)
                
                // Update sync metadata
                val dataHash = calculateDataHash(topics)
                val metadata = SyncMetadata(
                    lastSyncTime = System.currentTimeMillis(),
                    dataVersion = prefsManager.dataVersion + 1,
                    dataHash = dataHash,
                    isInitialSyncComplete = true
                )
                dao.updateSyncMetadata(metadata)
                prefsManager.updateSyncMetadata(metadata.dataVersion, metadata.dataHash)
                
                Log.d(TAG, "Force sync completed successfully")
            } else {
                throw Exception("Failed to fetch topics from remote")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Force sync failed", e)
            throw e
        }
    }
    
    // Check if sync is needed
    private suspend fun shouldSync(): Boolean {
        // Always try to sync if we have network
        return isNetworkAvailable()
    }
    
    // Sync topics from remote
    private suspend fun syncTopicsFromRemote() {
        try {
            val response = apiService.getTopics()
            Log.d(TAG, "Topics API Response Code: ${response.code()}")
            
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                Log.d(TAG, "Topics API Response: error=${apiResponse.error}, data size=${apiResponse.data?.size}")
                
                if (!apiResponse.error && apiResponse.data != null) {
                    val remoteTopics = apiResponse.data
                    val cachedTopics = remoteTopics.map { topic ->
                        CachedTopic(
                            id = topic.topicID,
                            name = topic.topicName,
                            lastUpdated = System.currentTimeMillis()
                        )
                    }
                    dao.insertTopics(cachedTopics)
                    
                    // Update sync time
                    prefsManager.lastSyncTime = System.currentTimeMillis()
                    Log.d(TAG, "Successfully synced ${cachedTopics.size} topics")
                }
            } else {
                Log.e(TAG, "Failed to sync topics: ${response.code()} - ${response.message()}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception syncing topics", e)
        }
    }
    
    // Sync subtopics from remote
    private suspend fun syncSubtopicsFromRemote(topicId: String) {
        try {
            val response = apiService.getSubtopics()
            Log.d(TAG, "Subtopics API Response Code: ${response.code()}")
            
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                Log.d(TAG, "Subtopics API Response: error=${apiResponse.error}, data size=${apiResponse.data?.size}")
                
                if (!apiResponse.error && apiResponse.data != null) {
                    val allSubtopics = apiResponse.data
                    val remoteSubtopics = allSubtopics.filter { it.topicID == topicId }
                    Log.d(TAG, "Filtered ${remoteSubtopics.size} subtopics for topic $topicId")
                    
                    val cachedSubtopics = remoteSubtopics.map { subtopic ->
                        CachedSubtopic(
                            id = subtopic.subtopicID,
                            topicId = topicId,
                            name = subtopic.subtopicName,
                            lastUpdated = System.currentTimeMillis()
                        )
                    }
                    dao.insertSubtopics(cachedSubtopics)
                    Log.d(TAG, "Successfully synced ${cachedSubtopics.size} subtopics")
                }
            } else {
                Log.e(TAG, "Failed to sync subtopics: ${response.code()} - ${response.message()}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception syncing subtopics", e)
        }
    }
    
    // Check network availability
    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
    
    // Check if connected to WiFi
    private fun isWiFiConnected(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }
    
    // Calculate data hash for change detection
    private fun calculateDataHash(data: Any): String {
        val bytes = data.toString().toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        val digest = md.digest(bytes)
        return digest.fold("") { str, it -> str + "%02x".format(it) }
    }
    
    // Clear all cached data
    suspend fun clearCache() = withContext(Dispatchers.IO) {
        dao.deleteAllTopics()
        prefsManager.clearSyncData()
        Log.d(TAG, "Cache cleared")
    }
    
    // Extension functions to convert between cached and domain models
    private fun CachedTopic.toTopic() = Topic(
        _topicID = this.id,
        topicName = this.name
    )
    
    private fun CachedSubtopic.toSubtopic() = Subtopic(
        _subtopicID = this.id,
        _topicID = this.topicId,
        subtopicName = this.name
    )
}
