package com.example.mygrammarapp.data.models

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val error: Boolean,
    val data: List<T>?,
    val message: String?
)

// Using Any type for IDs to handle both Int and String from API
data class Topic(
    @SerializedName("TopicID") private val _topicID: Any,
    @SerializedName("TopicName") val topicName: String
) {
    val topicID: String get() = _topicID.toString()
}

data class Subtopic(
    @SerializedName("SubtopicID") private val _subtopicID: Any,
    @SerializedName("TopicID") private val _topicID: Any,
    @SerializedName("SubtopicName") val subtopicName: String
) {
    val subtopicID: String get() = _subtopicID.toString()
    val topicID: String get() = _topicID.toString()
}

data class Content(
    @SerializedName("ContentID") private val _contentID: Any,
    @SerializedName("SubtopicID") private val _subtopicID: Any,
    @SerializedName("Content") val contentBody: String
) {
    val contentID: String get() = _contentID.toString()
    val subtopicID: String get() = _subtopicID.toString()
}

data class Exercise(
    @SerializedName("ExerciseID") private val _exerciseID: Any,
    @SerializedName("SubtopicID") private val _subtopicID: Any,
    @SerializedName("Exercise") val exerciseBody: String
) {
    val exerciseID: String get() = _exerciseID.toString()
    val subtopicID: String get() = _subtopicID.toString()
}

// Response classes for individual content and exercise
data class ContentResponse(
    val content: String
)

data class ExerciseResponse(
    val exercise: String
)
