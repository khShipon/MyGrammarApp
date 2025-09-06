package com.example.mygrammarapp.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.mygrammarapp.data.local.GrammarDatabase
import com.example.mygrammarapp.data.remote.RetrofitClient
import com.example.mygrammarapp.data.repository.SimpleGrammarRepository
import kotlinx.coroutines.launch

class WorkingExerciseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SimpleGrammarRepository
    
    private val _exercise = MutableLiveData<String>()
    val exercise: LiveData<String> get() = _exercise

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

    fun fetchExercise(subtopicId: String) {
        android.util.Log.d("WorkingExerciseViewModel", "Fetching exercise for subtopic: $subtopicId")
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                val exerciseText = repository.getExercise(subtopicId)
                android.util.Log.d("WorkingExerciseViewModel", "Exercise received: ${exerciseText.take(100)}...")
                
                if (exerciseText.isNotEmpty() && !exerciseText.contains("Exercise not found")) {
                    _exercise.value = exerciseText
                    _error.value = ""
                } else {
                    _error.value = "No exercise found for this subtopic. Loading sample exercise."
                    loadDemoExercise(subtopicId)
                }
            } catch (e: Exception) {
                android.util.Log.e("WorkingExerciseViewModel", "Error loading exercise", e)
                _error.value = "Error loading exercise: ${e.message}. Loading sample exercise."
                loadDemoExercise(subtopicId)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private fun loadDemoExercise(subtopicId: String) {
        val demoExercise = """
            🎯 Grammar Exercise
            
            Practice exercises for subtopic ID: $subtopicId
            
            Exercise 1: Fill in the blanks
            Complete the following sentences with the correct grammar form:
            
            1. The student _____ (be) reading a book.
            2. She _____ (go) to school every day.
            3. They _____ (play) football yesterday.
            
            Exercise 2: Choose the correct option
            Select the grammatically correct sentence:
            
            a) I has a pen.
            b) I have a pen.
            c) I having a pen.
            
            Exercise 3: Identify the error
            Find and correct the mistake in these sentences:
            
            1. He don't like coffee.
            2. She are going to the market.
            3. We was playing in the garden.
            
            Answers:
            Exercise 1: 1) is, 2) goes, 3) played
            Exercise 2: b) I have a pen.
            Exercise 3: 1) doesn't, 2) is, 3) were
            
            Note: This is sample exercise content displayed when the server data is not available. The actual exercises from your Google Sheets will be much more specific and comprehensive for each grammar subtopic.
        """.trimIndent()
        
        _exercise.value = demoExercise
    }
}
