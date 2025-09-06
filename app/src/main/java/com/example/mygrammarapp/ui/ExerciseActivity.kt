package com.example.mygrammarapp.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.mygrammarapp.databinding.ActivityExerciseBinding

class ExerciseActivity : AppCompatActivity() {
    
    companion object {
        const val EXTRA_SUBTOPIC_ID = "extra_subtopic_id"
        const val EXTRA_SUBTOPIC_NAME = "extra_subtopic_name"
    }

    private lateinit var binding: ActivityExerciseBinding
    private lateinit var viewModel: WorkingExerciseViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExerciseBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize ViewModel with factory
        val factory = ViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[WorkingExerciseViewModel::class.java]
        
        val subtopicId = intent.getStringExtra(EXTRA_SUBTOPIC_ID) ?: ""
        val subtopicName = intent.getStringExtra(EXTRA_SUBTOPIC_NAME) ?: "Unknown Subtopic"
        
        setupToolbar(subtopicName)
        observeViewModel()
        
        if (subtopicId.isNotEmpty()) {
            viewModel.fetchExercise(subtopicId)
        } else {
            Toast.makeText(this, "Invalid subtopic selected", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
    
    private fun setupToolbar(subtopicName: String) {
        binding.toolbar.title = "Exercise: $subtopicName"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun observeViewModel() {
        viewModel.exercise.observe(this) { exercise ->
            if (exercise.isNotEmpty()) {
                binding.tvExercise.text = exercise
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.scrollView.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.error.observe(this) { errorMessage ->
            if (!errorMessage.isNullOrEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
            }
        }
    }
}
