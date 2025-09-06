package com.example.mygrammarapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mygrammarapp.data.models.Subtopic
import com.example.mygrammarapp.databinding.ItemSubtopicBinding

class SubtopicAdapter(
    private var subtopics: List<Subtopic>,
    private val onContentClick: (Subtopic) -> Unit,
    private val onExerciseClick: (Subtopic) -> Unit
) : RecyclerView.Adapter<SubtopicAdapter.SubtopicViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SubtopicViewHolder {
        val binding = ItemSubtopicBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SubtopicViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SubtopicViewHolder, position: Int) {
        holder.bind(subtopics[position])
    }

    override fun getItemCount(): Int = subtopics.size

    fun updateSubtopics(newSubtopics: List<Subtopic>) {
        subtopics = newSubtopics
        notifyDataSetChanged()
    }

    inner class SubtopicViewHolder(private val binding: ItemSubtopicBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(subtopic: Subtopic) {
            binding.tvSubtopicName.text = subtopic.subtopicName
            
            binding.btnContent.setOnClickListener {
                onContentClick(subtopic)
            }
            
            binding.btnExercise.setOnClickListener {
                onExerciseClick(subtopic)
            }
        }
    }
}
