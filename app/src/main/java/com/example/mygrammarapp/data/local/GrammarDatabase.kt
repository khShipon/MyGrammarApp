package com.example.mygrammarapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mygrammarapp.data.local.dao.GrammarDao
import com.example.mygrammarapp.data.local.entities.*

@Database(
    entities = [
        CachedTopic::class,
        CachedSubtopic::class,
        CachedContent::class,
        CachedExercise::class,
        SyncMetadata::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GrammarDatabase : RoomDatabase() {
    
    abstract fun grammarDao(): GrammarDao
    
    companion object {
        @Volatile
        private var INSTANCE: GrammarDatabase? = null
        
        fun getInstance(context: Context): GrammarDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GrammarDatabase::class.java,
                    "grammar_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
