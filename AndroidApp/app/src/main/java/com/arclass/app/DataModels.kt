package com.arclass.app

import com.google.firebase.firestore.PropertyName

/**
 * Data models for Firestore documents
 */

data class TopicData(
    var id: String = "",
    val title: String = "",
    val description: String = "",
    
    @get:PropertyName("model_path")
    @set:PropertyName("model_path")
    var modelPath: String = "",
    
    val quiz: List<QuizQuestion> = emptyList()
)

data class QuizQuestion(
    val question: String = "",
    val options: List<String> = emptyList(),
    val answer: Int = 0 // Index of correct answer
) {
    fun toJson(): String {
        return org.json.JSONObject().apply {
            put("question", question)
            put("options", org.json.JSONArray().apply {
                options.forEach { put(it) }
            })
            put("answer", answer)
        }.toString()
    }
}

data class QuizResult(
    val topicId: String = "",
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val percentage: Int = 0,
    val timestamp: Long = 0L
)

