package com.example.mygrammarapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mygrammarapp.databinding.ActivityMainBinding
import com.example.mygrammarapp.ui.MainViewModel
import com.example.mygrammarapp.ui.TopicAdapter
import com.example.mygrammarapp.ui.ViewModelFactory
import com.example.mygrammarapp.data.models.Topic

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var topicAdapter: TopicAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize ViewModel with factory
        val factory = ViewModelFactory(application)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]
        
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        topicAdapter = TopicAdapter(
            topics = emptyList(),
            onTopicClick = { topic ->
                openSubtopicsActivity(topic)
            }
        )
        binding.rvTopics.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = topicAdapter
        }
    }
    
    private fun openSubtopicsActivity(topic: Topic) {
        val intent = Intent(this, com.example.mygrammarapp.ui.SubtopicsActivity::class.java)
        intent.putExtra(com.example.mygrammarapp.ui.SubtopicsActivity.EXTRA_TOPIC_ID, topic.topicID)
        intent.putExtra(com.example.mygrammarapp.ui.SubtopicsActivity.EXTRA_TOPIC_NAME, topic.topicName)
        startActivity(intent)
    }

    private fun observeViewModel() {
        viewModel.topics.observe(this) { topics ->
            topicAdapter.updateTopics(topics)
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.rvTopics.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.error.observe(this) { errorMessage ->
            if (!errorMessage.isNullOrEmpty()) {
                // Show a more user-friendly message
                val userFriendlyMessage = when {
                    errorMessage.contains("Server access restricted") -> "Using cached data."
                    errorMessage.contains("Unable to connect") -> "No internet connection. Using cached data."
                    errorMessage.contains("Sync failed") -> "Could not sync with server. Using offline data."
                    errorMessage.contains("cached data") -> "" // Don't show toast for cached data
                    else -> "Using offline mode."
                }
                if (userFriendlyMessage.isNotEmpty()) {
                    Toast.makeText(this, userFriendlyMessage, Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        // Observe sync status
        viewModel.syncStatus.observe(this) { status ->
            // You can show this in a TextView or Snackbar if desired
            // For now, just log it
            android.util.Log.d("MainActivity", "Sync status: $status")
        }
    }
}
