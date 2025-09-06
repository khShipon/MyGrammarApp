package com.example.mygrammarapp

import android.app.Application
import com.example.mygrammarapp.data.local.GrammarDatabase
import com.example.mygrammarapp.data.local.PreferencesManager

class GrammarApp : Application() {
    
    companion object {
        lateinit var instance: GrammarApp
            private set
    }
    
    val database: GrammarDatabase by lazy {
        GrammarDatabase.getInstance(this)
    }
    
    val preferencesManager: PreferencesManager by lazy {
        PreferencesManager(this)
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        
        // Initialize any app-wide configurations here
        // For example, you could schedule periodic sync here
    }
}
