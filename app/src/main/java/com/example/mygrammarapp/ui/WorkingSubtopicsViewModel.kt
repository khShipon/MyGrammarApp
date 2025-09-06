package com.example.mygrammarapp.ui

import android.app.Application
import androidx.lifecycle.*
import com.example.mygrammarapp.data.local.GrammarDatabase
import com.example.mygrammarapp.data.models.Subtopic
import com.example.mygrammarapp.data.remote.RetrofitClient
import com.example.mygrammarapp.data.repository.SimpleGrammarRepository
import kotlinx.coroutines.launch

class WorkingSubtopicsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SimpleGrammarRepository

    private val _subtopics = MutableLiveData<List<Subtopic>>()
    val subtopics: LiveData<List<Subtopic>> get() = _subtopics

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

    fun fetchSubtopics(topicId: String) {
        android.util.Log.d("WorkingSubtopicsViewModel", "Fetching subtopics for topic: $topicId")
        _isLoading.value = true
        
        viewModelScope.launch {
            try {
                android.util.Log.d("WorkingSubtopicsViewModel", "Calling repository.getSubtopics($topicId)")
                val subtopicList = repository.getSubtopics(topicId)
                android.util.Log.d("WorkingSubtopicsViewModel", "Received ${subtopicList.size} subtopics from API")
                
                // Log each subtopic for debugging
                subtopicList.forEachIndexed { index, subtopic ->
                    android.util.Log.d("WorkingSubtopicsViewModel", "API Subtopic $index: ID=${subtopic.subtopicID}, TopicID=${subtopic.topicID}, Name='${subtopic.subtopicName}'")
                }
                
                if (subtopicList.isNotEmpty()) {
                    android.util.Log.d("WorkingSubtopicsViewModel", "Using ${subtopicList.size} API subtopics")
                    _subtopics.value = subtopicList
                    _error.value = ""
                } else {
                    android.util.Log.w("WorkingSubtopicsViewModel", "No API subtopics found for topic $topicId. Loading sample data.")
                    _error.value = "No subtopics found for this topic. Loading sample data."
                    loadDemoSubtopics(topicId)
                }
            } catch (e: Exception) {
                android.util.Log.e("WorkingSubtopicsViewModel", "Error loading subtopics for topic $topicId", e)
                _error.value = "Error loading subtopics: ${e.message}. Loading sample data."
                loadDemoSubtopics(topicId)
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    private fun loadDemoSubtopics(topicId: String) {
        // Provide demo subtopics based on topic selection
        val demoSubtopics = when (topicId) {
            "1" -> listOf( // Sentence
                Subtopic(_subtopicID = "101", _topicID = "1", subtopicName = "Definition of sentence"),
                Subtopic(_subtopicID = "102", _topicID = "1", subtopicName = "Parts of a sentence (Subject, Predicate, Object)"),
                Subtopic(_subtopicID = "103", _topicID = "1", subtopicName = "Types of sentences"),
                Subtopic(_subtopicID = "104", _topicID = "1", subtopicName = "Simple, Compound, Complex sentences")
            )
            "2" -> listOf( // Parts of Speech
                Subtopic(_subtopicID = "201", _topicID = "2", subtopicName = "Noun: kinds, number, gender, case"),
                Subtopic(_subtopicID = "202", _topicID = "2", subtopicName = "Pronoun: types, agreement with antecedent"),
                Subtopic(_subtopicID = "203", _topicID = "2", subtopicName = "Adjective: kinds, order, degree of comparison"),
                Subtopic(_subtopicID = "204", _topicID = "2", subtopicName = "Verb: main/auxiliary, transitive/intransitive")
            )
            "3" -> listOf( // Articles
                Subtopic(_subtopicID = "301", _topicID = "3", subtopicName = "Indefinite articles: a, an (rules & exceptions)"),
                Subtopic(_subtopicID = "302", _topicID = "3", subtopicName = "Definite article: the (rules & exceptions)"),
                Subtopic(_subtopicID = "303", _topicID = "3", subtopicName = "Zero article (when no article is used)"),
                Subtopic(_subtopicID = "304", _topicID = "3", subtopicName = "Special uses (before names, nationalities)")
            )
            else -> {
                val idNum = topicId.toIntOrNull() ?: 1
                listOf(
                    Subtopic(_subtopicID = "${idNum}01", _topicID = topicId, subtopicName = "Introduction to ${getTopicName(topicId)}"),
                    Subtopic(_subtopicID = "${idNum}02", _topicID = topicId, subtopicName = "Basic rules and concepts"),
                    Subtopic(_subtopicID = "${idNum}03", _topicID = topicId, subtopicName = "Common examples and usage"),
                    Subtopic(_subtopicID = "${idNum}04", _topicID = topicId, subtopicName = "Advanced applications")
                )
            }
        }
        _subtopics.value = demoSubtopics
    }
    
    private fun getTopicName(topicId: String): String {
        return when (topicId) {
            "1" -> "Sentence"
            "2" -> "Parts of Speech"
            "3" -> "Articles"
            "4" -> "Preposition"
            "5" -> "Special Uses of Words and Phrases"
            "6" -> "Tense"
            "7" -> "Right Form of Verbs"
            "8" -> "Changing Sentences"
            "9" -> "Modifier"
            "10" -> "Synonyms & Antonyms"
            "11" -> "Suffix & Prefix"
            "12" -> "Punctuation Marks"
            "13" -> "Pronoun Referencing"
            else -> "Grammar Topic"
        }
    }
}
