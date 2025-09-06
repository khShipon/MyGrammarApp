package com.example.mygrammarapp.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.mygrammarapp.databinding.ActivityContentBinding

class ContentActivity : AppCompatActivity() {
    
    companion object {
        const val EXTRA_SUBTOPIC_ID = "extra_subtopic_id"
        const val EXTRA_SUBTOPIC_NAME = "extra_subtopic_name"
    }

    private lateinit var binding: ActivityContentBinding
    private lateinit var viewModel: WorkingContentViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize ViewModel with factory
        val factory = ViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[WorkingContentViewModel::class.java]
        
        val subtopicId = intent.getStringExtra(EXTRA_SUBTOPIC_ID) ?: ""
        val subtopicName = intent.getStringExtra(EXTRA_SUBTOPIC_NAME) ?: "Unknown Subtopic"
        
        android.util.Log.d("ContentActivity", "Received subtopicId: $subtopicId, subtopicName: $subtopicName")
        
        setupToolbar(subtopicName)
        observeViewModel()
        
        if (subtopicId.isNotEmpty()) {
            android.util.Log.d("ContentActivity", "Fetching content for subtopicId: $subtopicId")
            viewModel.fetchContent(subtopicId)
        } else {
            android.util.Log.e("ContentActivity", "Empty subtopicId received!")
            Toast.makeText(this, "Invalid subtopic selected", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
    
    private fun setupToolbar(subtopicName: String) {
        binding.toolbar.title = "Content: $subtopicName"
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun observeViewModel() {
        viewModel.content.observe(this) { content ->
            android.util.Log.d("ContentActivity", "Content received: ${content.take(100)}...")
            if (content.isNotEmpty()) {
                binding.tvContent.text = content
            } else {
                android.util.Log.w("ContentActivity", "Empty content received")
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
