package com.example.mygrammarapp.data.local.dao

import androidx.room.*
import com.example.mygrammarapp.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GrammarDao {
    
    // Topics operations
    @Query("SELECT * FROM cached_topics ORDER BY name")
    fun getAllTopics(): Flow<List<CachedTopic>>
    
    @Query("SELECT * FROM cached_topics WHERE id = :topicId")
    suspend fun getTopicById(topicId: String): CachedTopic?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopics(topics: List<CachedTopic>)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: CachedTopic)
    
    @Query("DELETE FROM cached_topics")
    suspend fun deleteAllTopics()
    
    // Subtopics operations
    @Query("SELECT * FROM cached_subtopics WHERE topicId = :topicId ORDER BY name")
    fun getSubtopicsByTopicId(topicId: String): Flow<List<CachedSubtopic>>
    
    @Query("SELECT * FROM cached_subtopics WHERE id = :subtopicId")
    suspend fun getSubtopicById(subtopicId: String): CachedSubtopic?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtopics(subtopics: List<CachedSubtopic>)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubtopic(subtopic: CachedSubtopic)
    
    @Query("DELETE FROM cached_subtopics WHERE topicId = :topicId")
    suspend fun deleteSubtopicsByTopicId(topicId: String)
    
    // Content operations
    @Query("SELECT * FROM cached_content WHERE subtopicId = :subtopicId")
    suspend fun getContentBySubtopicId(subtopicId: String): CachedContent?
    
    @Query("SELECT * FROM cached_content WHERE subtopicId = :subtopicId")
    fun getContentFlowBySubtopicId(subtopicId: String): Flow<CachedContent?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContent(content: CachedContent)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContents(contents: List<CachedContent>)
    
    // Exercise operations
    @Query("SELECT * FROM cached_exercise WHERE subtopicId = :subtopicId")
    suspend fun getExerciseBySubtopicId(subtopicId: String): CachedExercise?
    
    @Query("SELECT * FROM cached_exercise WHERE subtopicId = :subtopicId")
    fun getExerciseFlowBySubtopicId(subtopicId: String): Flow<CachedExercise?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: CachedExercise)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<CachedExercise>)
    
    // Sync metadata operations
    @Query("SELECT * FROM sync_metadata WHERE id = 'primary'")
    suspend fun getSyncMetadata(): SyncMetadata?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSyncMetadata(metadata: SyncMetadata)
    
    // Transaction for full data refresh
    @Transaction
    suspend fun refreshAllData(
        topics: List<CachedTopic>,
        subtopics: List<CachedSubtopic>,
        contents: List<CachedContent>,
        exercises: List<CachedExercise>,
        metadata: SyncMetadata
    ) {
        // Clear old data
        deleteAllTopics()
        
        // Insert new data
        insertTopics(topics)
        insertSubtopics(subtopics)
        insertContents(contents)
        insertExercises(exercises)
        updateSyncMetadata(metadata)
    }
    
    // Check if cache is valid (not too old)
    @Query("SELECT * FROM sync_metadata WHERE id = 'primary' AND lastSyncTime > :minValidTime")
    suspend fun getValidSyncMetadata(minValidTime: Long): SyncMetadata?
    
    // Get last update time for a specific topic
    @Query("SELECT lastUpdated FROM cached_topics WHERE id = :topicId")
    suspend fun getTopicLastUpdated(topicId: String): Long?
}
