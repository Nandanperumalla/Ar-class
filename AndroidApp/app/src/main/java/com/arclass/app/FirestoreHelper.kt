package com.arclass.app

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot

/**
 * Helper class for Firebase Firestore operations
 */
class FirestoreHelper {

    private val db = FirebaseFirestore.getInstance()

    /**
     * Get topic data from Firestore
     */
    fun getTopic(topicId: String, onComplete: (TopicData?) -> Unit) {
        db.collection("topics")
            .document(topicId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    val topicData = document.toObject(TopicData::class.java)
                    topicData?.id = topicId
                    onComplete(topicData)
                } else {
                    onComplete(null)
                }
            }
            .addOnFailureListener {
                onComplete(null)
            }
    }

    /**
     * Get quiz questions for a topic
     */
    fun getQuizQuestions(topicId: String, onComplete: (List<QuizQuestion>) -> Unit) {
        db.collection("topics")
            .document(topicId)
            .get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    try {
                        val topicData = document.toObject(TopicData::class.java)
                        val questions = topicData?.quiz ?: emptyList()
                        
                        // Validate questions have proper structure
                        val validQuestions = questions.filter { q ->
                            q.question.isNotEmpty() && 
                            q.options.isNotEmpty() && 
                            q.answer >= 0 && 
                            q.answer < q.options.size
                        }
                        
                        onComplete(validQuestions)
                    } catch (e: Exception) {
                        android.util.Log.e("FirestoreHelper", "Error parsing quiz data: ${e.message}")
                        onComplete(emptyList())
                    }
                } else {
                    android.util.Log.d("FirestoreHelper", "Topic document not found: $topicId")
                    onComplete(emptyList())
                }
            }
            .addOnFailureListener { exception ->
                android.util.Log.e("FirestoreHelper", "Error fetching quiz: ${exception.message}")
                onComplete(emptyList())
            }
    }

    /**
     * Save quiz result to Firestore
     */
    fun saveQuizResult(
        topicId: String,
        score: Int,
        totalQuestions: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val result = hashMapOf<String, Any>(
            "topic_id" to topicId,
            "score" to score,
            "total_questions" to totalQuestions,
            "percentage" to ((score.toFloat() / totalQuestions) * 100).toInt(),
            "timestamp" to System.currentTimeMillis()
        )

        db.collection("quiz_results")
            .add(result)
            .addOnSuccessListener {
                onComplete(true)
            }
            .addOnFailureListener {
                onComplete(false)
            }
    }

    /**
     * Get student progress data
     */
    fun getStudentProgress(onComplete: (List<QuizResult>) -> Unit) {
        db.collection("quiz_results")
            .orderBy("timestamp")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val results = querySnapshot.toObjects(QuizResult::class.java)
                onComplete(results)
            }
            .addOnFailureListener {
                onComplete(emptyList())
            }
    }

    /**
     * Get teacher dashboard data (all students)
     */
    fun getTeacherDashboardData(onComplete: (Map<String, Any>) -> Unit) {
        db.collection("quiz_results")
            .get()
            .addOnSuccessListener { querySnapshot ->
                val totalAttempts = querySnapshot.size()
                val percentageList = querySnapshot.documents
                    .mapNotNull { doc -> doc.getDouble("percentage")?.toInt() }
                
                val averageScore = if (percentageList.isNotEmpty()) {
                    percentageList.average().toInt()
                } else {
                    0
                }

                val studentIds = querySnapshot.documents
                    .mapNotNull { doc -> doc.getString("student_id") }
                    .distinct()
                    .size

                val data = mapOf<String, Any>(
                    "total_attempts" to totalAttempts,
                    "average_score" to averageScore,
                    "total_students" to studentIds
                )

                onComplete(data)
            }
            .addOnFailureListener {
                onComplete(emptyMap())
            }
    }
}

