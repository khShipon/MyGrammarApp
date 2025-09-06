package com.example.mygrammarapp.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(tableName = "cached_topics")
data class CachedTopic(
    @PrimaryKey
    val id: String,
    val name: String,
    val lastUpdated: Long = System.currentTimeMillis(),
    val syncVersion: Int = 1
)

@Entity(
    tableName = "cached_subtopics",
    foreignKeys = [
        ForeignKey(
            entity = CachedTopic::class,
            parentColumns = ["id"],
            childColumns = ["topicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("topicId")]
)
data class CachedSubtopic(
    @PrimaryKey
    val id: String,
    val topicId: String,
    val name: String,
    val lastUpdated: Long = System.currentTimeMillis(),
    val syncVersion: Int = 1
)

@Entity(
    tableName = "cached_content",
    foreignKeys = [
        ForeignKey(
            entity = CachedSubtopic::class,
            parentColumns = ["id"],
            childColumns = ["subtopicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subtopicId")]
)
data class CachedContent(
    @PrimaryKey
    val subtopicId: String,
    val content: String,
    val lastUpdated: Long = System.currentTimeMillis(),
    val syncVersion: Int = 1
)

@Entity(
    tableName = "cached_exercise",
    foreignKeys = [
        ForeignKey(
            entity = CachedSubtopic::class,
            parentColumns = ["id"],
            childColumns = ["subtopicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subtopicId")]
)
data class CachedExercise(
    @PrimaryKey
    val subtopicId: String,
    val exercise: String,
    val lastUpdated: Long = System.currentTimeMillis(),
    val syncVersion: Int = 1
)

// Metadata for tracking sync status
@Entity(tableName = "sync_metadata")
data class SyncMetadata(
    @PrimaryKey
    val id: String = "primary",
    val lastSyncTime: Long = 0,
    val dataVersion: Int = 1,
    val dataHash: String = "",
    val isInitialSyncComplete: Boolean = false
)
