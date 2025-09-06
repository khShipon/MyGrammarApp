package com.example.mygrammarapp.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.mygrammarapp.data.local.GrammarDatabase
import com.example.mygrammarapp.data.remote.RetrofitClient
import com.example.mygrammarapp.data.repository.GrammarRepository
import kotlinx.coroutines.launch

class ContentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GrammarRepository
    
    private val _content = MutableLiveData<String>()
    val content: LiveData<String> get() = _content

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error
    
    init {
        // Initialize repository
        val database = GrammarDatabase.getInstance(application)
        repository = GrammarRepository(
            context = application,
            apiService = RetrofitClient.apiService,
            database = database
        )
    }

    fun fetchContent(subtopicId: String) {
        android.util.Log.d("ContentViewModel", "Fetching content for subtopic: $subtopicId")
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val contentResponse = repository.getContent(subtopicId)
                android.util.Log.d("ContentViewModel", "Content received: ${contentResponse.content.take(100)}...")
                _content.value = contentResponse.content
                _error.value = ""
            } catch (e: Exception) {
                android.util.Log.e("ContentViewModel", "Error loading content", e)
                _error.value = "Error loading content: ${e.message}"
                // Load demo content as fallback
                loadDemoContent(subtopicId)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private fun loadDemoContent(subtopicId: String) {
        val demoContent = """
            📚 Grammar Content
            
            This is educational content for subtopic ID: $subtopicId
            
            Key Points:
            • Understanding the basics of grammar rules
            • Practical examples and usage patterns
            • Common mistakes to avoid
            • Tips for better comprehension
            
            Examples:
            - Proper sentence structure and formation
            - Correct usage in different contexts
            - Advanced applications and variations
            
            Practice Tips:
            ✓ Read examples carefully
            ✓ Practice with real sentences
            ✓ Apply rules in your writing
            ✓ Review regularly for better retention
            
            Note: This is sample content displayed when the server content is not available. The actual content from your Google Sheets will be much more comprehensive and specific to each grammar topic.
        """.trimIndent()
        
        _content.value = demoContent
    }
}
