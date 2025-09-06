package com.example.mygrammarapp.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class ViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel(application) as T
            }
            modelClass.isAssignableFrom(SubtopicsViewModel::class.java) -> {
                WorkingSubtopicsViewModel(application) as T
            }
            modelClass.isAssignableFrom(WorkingSubtopicsViewModel::class.java) -> {
                WorkingSubtopicsViewModel(application) as T
            }
            modelClass.isAssignableFrom(ContentViewModel::class.java) -> {
                WorkingContentViewModel(application) as T
            }
            modelClass.isAssignableFrom(WorkingContentViewModel::class.java) -> {
                WorkingContentViewModel(application) as T
            }
            modelClass.isAssignableFrom(ExerciseViewModel::class.java) -> {
                WorkingExerciseViewModel(application) as T
            }
            modelClass.isAssignableFrom(WorkingExerciseViewModel::class.java) -> {
                WorkingExerciseViewModel(application) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
