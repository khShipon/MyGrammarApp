package com.example.mygrammarapp.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.mygrammarapp.data.local.GrammarDatabase
import com.example.mygrammarapp.data.remote.RetrofitClient
import com.example.mygrammarapp.data.repository.SimpleGrammarRepository
import kotlinx.coroutines.launch

class WorkingContentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SimpleGrammarRepository
    
    private val _content = MutableLiveData<String>()
    val content: LiveData<String> get() = _content

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error
    
    init {
        // Initialize simple repository
        val database = GrammarDatabase.getInstance(application)
        repository = SimpleGrammarRepository(
            apiService = RetrofitClient.apiService,
            database = database
        )
    }

    fun fetchContent(subtopicId: String) {
        android.util.Log.d("WorkingContentViewModel", "Fetching content for subtopic: $subtopicId")
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                android.util.Log.d("WorkingContentViewModel", "Calling repository.getContent($subtopicId)")
                val contentText = repository.getContent(subtopicId)
                android.util.Log.d("WorkingContentViewModel", "Content received (${contentText.length} chars): ${contentText.take(150)}...")
                
                if (contentText.isNotEmpty() && !contentText.contains("Content not found")) {
                    android.util.Log.d("WorkingContentViewModel", "Using API content for subtopic $subtopicId")
                    _content.value = contentText
                    _error.value = ""
                } else {
                    android.util.Log.w("WorkingContentViewModel", "No valid API content found for subtopic $subtopicId. Loading sample content.")
                    _error.value = "No content found for this subtopic. Loading sample content."
                    loadDemoContent(subtopicId)
                }
            } catch (e: Exception) {
                android.util.Log.e("WorkingContentViewModel", "Error loading content for subtopic $subtopicId", e)
                _error.value = "Error loading content: ${e.message}. Loading sample content."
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
