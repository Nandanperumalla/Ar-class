package com.arclass.app

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.ExecutorService

/**
 * AI-powered question generator using OpenAI API or other AI services
 * Generates relevant questions based on PDF content for ANY topic
 */
class AIQuestionGenerator(private val context: Context) {

    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    companion object {
        private const val OPENAI_API_URL = "https://api.openai.com/v1/chat/completions"
        
        // Alternative: Use a free/question-generation API
        private const val USE_FREE_API = false // Set to true to use free alternative
    }
    
    /**
     * Get API key securely from ApiKeyManager
     */
    private fun getApiKey(context: Context): String? {
        return ApiKeyManager.getOpenAIApiKey(context)
    }

    /**
     * Analyze image content using AI Vision API (GPT-4 Vision)
     */
    fun analyzeImageContent(
        base64Image: String,
        onComplete: (String) -> Unit,
        onError: (Exception) -> Unit
    ) {
        executor.execute {
            try {
                val apiKey = getApiKey(context)
                
                if (apiKey == null || apiKey.isEmpty() || apiKey == "YOUR_OPENAI_API_KEY_HERE") {
                    onError(Exception("OpenAI API key not configured"))
                    return@execute
                }

                val url = java.net.URL("https://api.openai.com/v1/chat/completions")
                val connection = url.openConnection() as java.net.HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer $apiKey")
                connection.doOutput = true

                val prompt = """
                    Analyze this educational image in detail. Describe:
                    1. What educational topic/subject is shown
                    2. Key concepts and information visible
                    3. Important details that should be explained
                    4. What 3D visualizations would help understand this content
                    
                    Provide a comprehensive description suitable for generating quiz questions and 3D animations.
                """.trimIndent()

                val requestBody = org.json.JSONObject().apply {
                    put("model", "gpt-4o-mini")  // Using gpt-4o-mini which supports vision
                    put("messages", org.json.JSONArray().apply {
                        put(org.json.JSONObject().apply {
                            put("role", "user")
                            put("content", org.json.JSONArray().apply {
                                put(org.json.JSONObject().apply {
                                    put("type", "text")
                                    put("text", prompt)
                                })
                                put(org.json.JSONObject().apply {
                                    put("type", "image_url")
                                    put("image_url", org.json.JSONObject().apply {
                                        put("url", base64Image)
                                    })
                                })
                            })
                        })
                    })
                    put("max_tokens", 500)
                }

                val outputStream = connection.outputStream
                outputStream.write(requestBody.toString().toByteArray())
                outputStream.flush()
                outputStream.close()

                val responseCode = connection.responseCode
                if (responseCode == java.net.HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonResponse = org.json.JSONObject(response)
                    val choices = jsonResponse.getJSONArray("choices")
                    
                    if (choices.length() > 0) {
                        val messageContent = choices.getJSONObject(0)
                            .getJSONObject("message")
                            .getString("content")
                        onComplete(messageContent)
                    } else {
                        onError(Exception("No response from AI"))
                    }
                } else {
                    val errorResponse = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                    onError(Exception("AI API Error: $responseCode - $errorResponse"))
                }
            } catch (e: Exception) {
                android.util.Log.e("AIQuestionGenerator", "Error analyzing image: ${e.message}", e)
                onError(e)
            }
        }
    }

    /**
     * Generate quiz questions from PDF text using AI API
     */
    fun generateQuestionsFromText(
        pdfText: String,
        topic: String?,
        onComplete: (List<QuizQuestion>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        executor.execute {
            try {
                val apiKey = getApiKey(context)
                
                if (USE_FREE_API || apiKey == null || apiKey.isEmpty() || apiKey == "YOUR_OPENAI_API_KEY_HERE") {
                    // Fallback to local generation if API not configured
                    Log.d("AIQuestionGenerator", "No API key configured, using local generation")
                    val localGenerator = PDFHelper(context)
                    val questions = localGenerator.generateQuestionsFromContent(pdfText, topic)
                    onComplete(questions)
                } else {
                    // Use OpenAI API
                    Log.d("AIQuestionGenerator", "Using OpenAI API for question generation")
                    val questions = generateWithOpenAI(pdfText, topic, apiKey)
                    onComplete(questions)
                }
            } catch (e: Exception) {
                Log.e("AIQuestionGenerator", "Error generating questions: ${e.message}", e)
                // Fallback to local generation
                try {
                    val localGenerator = PDFHelper(context)
                    val questions = localGenerator.generateQuestionsFromContent(pdfText, topic)
                    onComplete(questions)
                } catch (fallbackError: Exception) {
                    onError(fallbackError)
                }
            }
        }
    }

    /**
     * Generate questions using OpenAI API
     */
    private fun generateWithOpenAI(text: String, topic: String?, apiKey: String): List<QuizQuestion> {
        val connection = URL(OPENAI_API_URL).openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("Authorization", "Bearer $apiKey")
        connection.doOutput = true

        // Limit text to avoid token limits (first 2000 characters)
        val limitedText = text.take(2000)
        
        val prompt = """
            Based on the following educational content${if (topic != null) " about $topic" else ""}, 
            generate 5 multiple-choice quiz questions with 4 options each. 
            The questions should be relevant, educational, and test understanding of the key concepts.
            
            Content:
            $limitedText
            
            Return ONLY a JSON array in this exact format:
            [
                {
                    "question": "Question text here?",
                    "options": ["Option A", "Option B", "Option C", "Option D"],
                    "answer": 0
                }
            ]
            
            Where answer is the index (0-3) of the correct option.
        """.trimIndent()

        val jsonBody = JSONObject().apply {
            put("model", "gpt-3.5-turbo")
            put("messages", org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("temperature", 0.7)
            put("max_tokens", 1000)
        }

        OutputStreamWriter(connection.outputStream).use { writer ->
            writer.write(jsonBody.toString())
            writer.flush()
        }

        val responseCode = connection.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonResponse = JSONObject(response)
            val choices = jsonResponse.getJSONArray("choices")
            val message = choices.getJSONObject(0).getJSONObject("message")
            val content = message.getString("content")
            
            // Parse JSON response
            return parseAIResponse(content)
        } else {
            val errorResponse = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
            throw Exception("API Error: $responseCode - $errorResponse")
        }
    }

    /**
     * Parse AI API response into QuizQuestion objects
     */
    private fun parseAIResponse(response: String): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        
        try {
            // Extract JSON array from response (may have markdown formatting)
            val jsonStart = response.indexOf('[')
            val jsonEnd = response.lastIndexOf(']') + 1
            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                val jsonArray = org.json.JSONArray(response.substring(jsonStart, jsonEnd))
                
                for (i in 0 until jsonArray.length()) {
                    val item = jsonArray.getJSONObject(i)
                    questions.add(
                        QuizQuestion(
                            question = item.getString("question"),
                            options = item.getJSONArray("options").let { arr ->
                                (0 until arr.length()).map { arr.getString(it) }
                            },
                            answer = item.getInt("answer")
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("AIQuestionGenerator", "Error parsing AI response: ${e.message}", e)
            throw Exception("Failed to parse AI response")
        }
        
        return questions
    }

    /**
     * Shutdown executor
     */
    fun shutdown() {
        executor.shutdown()
    }
}

