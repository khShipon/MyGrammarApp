package com.example.mygrammarapp.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mygrammarapp.data.models.Subtopic
import com.example.mygrammarapp.databinding.ActivitySubtopicsBinding

class SubtopicsActivity : AppCompatActivity() {
    
    companion object {
        const val EXTRA_TOPIC_ID = "extra_topic_id"
        const val EXTRA_TOPIC_NAME = "extra_topic_name"
    }

    private lateinit var binding: ActivitySubtopicsBinding
    private lateinit var viewModel: WorkingSubtopicsViewModel
    private lateinit var subtopicAdapter: SubtopicAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySubtopicsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize ViewModel with factory
        val factory = ViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[WorkingSubtopicsViewModel::class.java]
        
        val topicId = intent.getStringExtra(EXTRA_TOPIC_ID) ?: ""
        val topicName = intent.getStringExtra(EXTRA_TOPIC_NAME) ?: "Unknown Topic"
        
        android.util.Log.d("SubtopicsActivity", "Received topicId: $topicId, topicName: $topicName")
        
        setupToolbar(topicName)
        setupRecyclerView()
        observeViewModel()
        
        if (topicId.isNotEmpty()) {
            android.util.Log.d("SubtopicsActivity", "Fetching subtopics for topicId: $topicId")
            viewModel.fetchSubtopics(topicId)
        } else {
            android.util.Log.e("SubtopicsActivity", "Empty topicId received!")
            Toast.makeText(this, "Invalid topic selected", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
    
    private fun setupToolbar(topicName: String) {
        binding.toolbar.title = topicName
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun setupRecyclerView() {
        subtopicAdapter = SubtopicAdapter(
            subtopics = emptyList(),
            onContentClick = { subtopic ->
                openContentActivity(subtopic)
            },
            onExerciseClick = { subtopic ->
                openExerciseActivity(subtopic)
            }
        )
        
        binding.rvSubtopics.apply {
            layoutManager = LinearLayoutManager(this@SubtopicsActivity)
            adapter = subtopicAdapter
        }
    }
    
    private fun observeViewModel() {
        viewModel.subtopics.observe(this) { subtopics ->
            android.util.Log.d("SubtopicsActivity", "Received ${subtopics.size} subtopics")
            subtopics.forEachIndexed { index, subtopic -> 
                android.util.Log.d("SubtopicsActivity", "Subtopic $index: ${subtopic.subtopicName} (ID: ${subtopic.subtopicID})")
            }
            subtopicAdapter.updateSubtopics(subtopics)
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.rvSubtopics.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.error.observe(this) { errorMessage ->
            if (!errorMessage.isNullOrEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }
    
    private fun openContentActivity(subtopic: Subtopic) {
        val intent = Intent(this, com.example.mygrammarapp.ui.ContentActivity::class.java)
        intent.putExtra(com.example.mygrammarapp.ui.ContentActivity.EXTRA_SUBTOPIC_ID, subtopic.subtopicID)
        intent.putExtra(com.example.mygrammarapp.ui.ContentActivity.EXTRA_SUBTOPIC_NAME, subtopic.subtopicName)
        startActivity(intent)
    }
    
    private fun openExerciseActivity(subtopic: Subtopic) {
        val intent = Intent(this, com.example.mygrammarapp.ui.ExerciseActivity::class.java)
        intent.putExtra(com.example.mygrammarapp.ui.ExerciseActivity.EXTRA_SUBTOPIC_ID, subtopic.subtopicID)
        intent.putExtra(com.example.mygrammarapp.ui.ExerciseActivity.EXTRA_SUBTOPIC_NAME, subtopic.subtopicName)
        startActivity(intent)
    }
}
