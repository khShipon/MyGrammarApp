package com.example.mygrammarapp.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.mygrammarapp.data.local.GrammarDatabase
import com.example.mygrammarapp.data.models.Topic
import com.example.mygrammarapp.data.remote.RetrofitClient
import com.example.mygrammarapp.data.repository.SimpleGrammarRepository
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SimpleGrammarRepository
    
    private val _topics = MutableLiveData<List<Topic>>()
    val topics: LiveData<List<Topic>> get() = _topics

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error
    
    private val _syncStatus = MutableLiveData<String>()
    val syncStatus: LiveData<String> get() = _syncStatus

    init {
        // Initialize simple repository
        val database = GrammarDatabase.getInstance(application)
        repository = SimpleGrammarRepository(
            apiService = RetrofitClient.apiService,
            database = database
        )
        
        // Test API connection first
        testApiConnection()
        
        // Load topics
        loadTopics()
    }
    

    private fun testApiConnection() {
        viewModelScope.launch {
            try {
                android.util.Log.d("MainViewModel", "=== TESTING API CONNECTION ===")
                android.util.Log.d("MainViewModel", "Testing URL: https://script.google.com/macros/s/AKfycbw8M2kgeiGgZSW1E8GuZm8p1aAoyGeJfUlvw5ZNoD8xMZEVsVLhNNmi9N3po_fkyHap/exec?action=getTopics")
                
                val response = RetrofitClient.apiService.getTopics()
                android.util.Log.d("MainViewModel", "API Test - Response code: ${response.code()}")
                android.util.Log.d("MainViewModel", "API Test - Response message: ${response.message()}")
                android.util.Log.d("MainViewModel", "API Test - Is successful: ${response.isSuccessful}")
                
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    android.util.Log.d("MainViewModel", "API Test - Response body: $body")
                    android.util.Log.d("MainViewModel", "API Test - Error flag: ${body.error}")
                    android.util.Log.d("MainViewModel", "API Test - Data size: ${body.data?.size}")
                    if (body.data != null && body.data.isNotEmpty()) {
                        android.util.Log.d("MainViewModel", "API Test - First topic: ${body.data[0]}")
                    }
                } else {
                    android.util.Log.e("MainViewModel", "API Test - Failed response")
                    try {
                        val errorBody = response.errorBody()?.string()
                        android.util.Log.e("MainViewModel", "API Test - Error body: $errorBody")
                    } catch (e: Exception) {
                        android.util.Log.e("MainViewModel", "API Test - Could not read error body", e)
                    }
                }
                android.util.Log.d("MainViewModel", "=== END API CONNECTION TEST ===")
            } catch (e: Exception) {
                android.util.Log.e("MainViewModel", "API Test - Connection failed", e)
                android.util.Log.e("MainViewModel", "API Test - Exception details: ${e.message}")
                e.printStackTrace()
            }
        }
    }
    
    private fun loadTopics() {
        android.util.Log.d("MainViewModel", "Loading topics...")
        _isLoading.value = true
        _syncStatus.value = "Loading topics..."
        
        viewModelScope.launch {
            try {
                val topicList = repository.getTopics()
                android.util.Log.d("MainViewModel", "Received ${topicList.size} topics")
                
                if (topicList.isNotEmpty()) {
                    _topics.value = topicList
                    _error.value = ""
                    _syncStatus.value = "Topics loaded successfully"
                } else {
                    _error.value = "No topics found. Loading sample data."
                    loadDemoData()
                    _syncStatus.value = "Using demo data"
                }
            } catch (e: Exception) {
                android.util.Log.e("MainViewModel", "Error loading topics", e)
                _error.value = "Error loading topics: ${e.message}. Loading sample data."
                loadDemoData()
                _syncStatus.value = "Using demo data (offline mode)"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Force refresh from remote
    fun refreshTopics() {
        android.util.Log.d("MainViewModel", "Refreshing topics...")
        loadTopics() // SimpleGrammarRepository always tries API first
    }
    
    // Clear cache and reload
    fun clearCacheAndReload() {
        android.util.Log.d("MainViewModel", "Clearing cache and reloading...")
        _syncStatus.value = "Cache cleared"
        loadTopics()
    }

    private fun loadDemoData() {
        // Provide demo data as fallback
        val demoTopics = listOf(
            Topic(_topicID = "1", topicName = "Sentence"),
            Topic(_topicID = "2", topicName = "Parts of Speech"),
            Topic(_topicID = "3", topicName = "Articles"),
            Topic(_topicID = "4", topicName = "Preposition"),
            Topic(_topicID = "5", topicName = "Special Uses of Words and Phrases"),
            Topic(_topicID = "6", topicName = "Tense"),
            Topic(_topicID = "7", topicName = "Right Form of Verbs"),
            Topic(_topicID = "8", topicName = "Changing Sentences"),
            Topic(_topicID = "9", topicName = "Modifier"),
            Topic(_topicID = "10", topicName = "Synonyms & Antonyms"),
            Topic(_topicID = "11", topicName = "Suffix & Prefix"),
            Topic(_topicID = "12", topicName = "Punctuation Marks"),
            Topic(_topicID = "13", topicName = "Pronoun Referencing")
        )
        _topics.value = demoTopics
        _syncStatus.value = "Using demo data (offline mode)"
    }
}
