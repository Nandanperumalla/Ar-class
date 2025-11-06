package com.arclass.app

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

/**
 * Generates 3D scene graph from content for animation/video
 */
class Scene3DGenerator(private val context: Context) {

    private val executor = Executors.newSingleThreadExecutor()

    /**
     * Generate 3D scene graph from content description
     */
    fun generateSceneFromContent(
        content: String,
        questions: List<QuizQuestion>,
        onComplete: (Scene3DGraph) -> Unit,
        onError: (Exception) -> Unit
    ) {
        executor.execute {
            try {
                val apiKey = ApiKeyManager.getOpenAIApiKey(context)
                
                if (apiKey == null || apiKey.isEmpty() || apiKey == "YOUR_OPENAI_API_KEY_HERE") {
                    // Fallback: Generate simple scene locally
                    val sceneGraph = generateLocalScene(content, questions)
                    onComplete(sceneGraph)
                    return@execute
                }

                // Use AI to generate 3D scene graph
                val sceneGraph = generateSceneWithAI(content, questions, apiKey)
                onComplete(sceneGraph)
            } catch (e: Exception) {
                Log.e("Scene3DGenerator", "Error generating scene: ${e.message}", e)
                // Fallback to local generation
                try {
                    val sceneGraph = generateLocalScene(content, questions)
                    onComplete(sceneGraph)
                } catch (fallbackError: Exception) {
                    onError(fallbackError)
                }
            }
        }
    }

    private fun generateSceneWithAI(
        content: String,
        questions: List<QuizQuestion>,
        apiKey: String
    ): Scene3DGraph {
        val url = URL("https://api.openai.com/v1/chat/completions")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("Authorization", "Bearer $apiKey")
        connection.doOutput = true

        val prompt = """
            Create a 3D animation scene graph JSON from this educational content:
            
            Content: $content
            
            Questions: ${questions.map { it.question }.joinToString("\n")}
            
            Generate a JSON scene graph with:
            - nodes: 3D objects to visualize (use primitive shapes like "box", "sphere", "cylinder")
            - animations: How objects move/appear over time
            - camera: Camera path for viewing
            - narration: Text to narrate during animation
            - duration: Total animation duration in seconds (30-60 seconds)
            
            Output format:
            {
              "nodes": [
                {"id": "obj1", "type": "primitive", "shape": "sphere", "position": [0,0,0], "color": "#3498db"}
              ],
              "animations": [
                {"nodeId": "obj1", "type": "appear", "time": 0, "duration": 2}
              ],
              "camera": {
                "path": [{"time": 0, "position": [0,0,5], "target": [0,0,0]}]
              },
              "narration": [
                {"text": "Introduction text", "startTime": 0, "duration": 5}
              ],
              "duration": 45
            }
            
            Return ONLY valid JSON, no markdown.
        """.trimIndent()

        val requestBody = JSONObject().apply {
            put("model", "gpt-4-turbo-preview")
            put("messages", JSONArray().apply {
                        put(org.json.JSONObject().apply {
                    put("role", "system")
                    put("content", "You are a 3D animation director. Generate only valid JSON.")
                })
                        put(org.json.JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                })
            })
            put("max_tokens", 2000)
            put("response_format", JSONObject().apply {
                put("type", "json_object")
            })
        }

        val outputStream = connection.outputStream
        outputStream.write(requestBody.toString().toByteArray())
        outputStream.flush()
        outputStream.close()

        val responseCode = connection.responseCode
        if (responseCode == HttpURLConnection.HTTP_OK) {
            val response = connection.inputStream.bufferedReader().use { it.readText() }
            val jsonResponse = JSONObject(response)
            val choices = jsonResponse.getJSONArray("choices")
            
            if (choices.length() > 0) {
                val messageContent = choices.getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim()
                
                // Remove markdown code blocks if present
                val cleanedContent = if (messageContent.startsWith("```")) {
                    messageContent.split("```").getOrNull(1)?.let {
                        if (it.startsWith("json")) it.substring(4) else it
                    }?.trim() ?: messageContent
                } else {
                    messageContent
                }
                
                val sceneJson = JSONObject(cleanedContent)
                return parseSceneGraph(sceneJson)
            } else {
                throw Exception("No response from AI")
            }
        } else {
            val errorResponse = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
            throw Exception("AI API Error: $responseCode - $errorResponse")
        }
    }

    private fun generateLocalScene(content: String, questions: List<QuizQuestion>): Scene3DGraph {
        // Use content keywords to generate relevant scene
        // Generate a simple local scene as fallback
        val nodes = mutableListOf<SceneNode>()
        val animations = mutableListOf<SceneAnimation>()
        val narration = mutableListOf<NarrationSegment>()
        
        // Create basic scene with 3-5 objects based on content
        val shapes = listOf("box", "sphere", "cylinder")
        shapes.forEachIndexed { index, shape ->
            nodes.add(
                SceneNode(
                    id = "obj$index",
                    type = "primitive",
                    shape = shape,
                    position = listOf(index * 2f - 2f, 0f, 0f),
                    color = listOf("#3498db", "#e74c3c", "#2ecc71")[index]
                )
            )
            
            animations.add(
                SceneAnimation(
                    nodeId = "obj$index",
                    type = "appear",
                    startTime = index * 2f,
                    duration = 2f
                )
            )
        }
        
        // Add narration based on first question
        if (questions.isNotEmpty()) {
            narration.add(
                NarrationSegment(
                    text = questions[0].question,
                    startTime = 0f,
                    duration = 10f
                )
            )
        }
        
        val cameraPath = listOf(
            CameraKeyframe(0f, listOf(0f, 0f, 5f), listOf(0f, 0f, 0f))
        )
        
        return Scene3DGraph(
            nodes = nodes,
            animations = animations,
            camera = CameraPath(cameraPath),
            narration = narration,
            duration = 45f
        )
    }

    private fun parseSceneGraph(json: JSONObject): Scene3DGraph {
        val nodes = mutableListOf<SceneNode>()
        val animations = mutableListOf<SceneAnimation>()
        val narration = mutableListOf<NarrationSegment>()
        
        // Parse nodes
        val nodesArray = json.getJSONArray("nodes")
        for (i in 0 until nodesArray.length()) {
            val nodeJson = nodesArray.getJSONObject(i)
            val positionArray = nodeJson.getJSONArray("position")
            nodes.add(
                SceneNode(
                    id = nodeJson.getString("id"),
                    type = nodeJson.getString("type"),
                    shape = nodeJson.optString("shape", "box"),
                    position = listOf(
                        positionArray.getDouble(0).toFloat(),
                        positionArray.getDouble(1).toFloat(),
                        positionArray.getDouble(2).toFloat()
                    ),
                    color = nodeJson.optString("color", "#6C5CE7")
                )
            )
        }
        
        // Parse animations
        if (json.has("animations")) {
            val animationsArray = json.getJSONArray("animations")
            for (i in 0 until animationsArray.length()) {
                val animJson = animationsArray.getJSONObject(i)
                animations.add(
                    SceneAnimation(
                        nodeId = animJson.getString("nodeId"),
                        type = animJson.getString("type"),
                        startTime = animJson.getDouble("time").toFloat(),
                        duration = animJson.optDouble("duration", 2.0).toFloat()
                    )
                )
            }
        }
        
        // Parse narration
        if (json.has("narration")) {
            val narrationArray = json.getJSONArray("narration")
            for (i in 0 until narrationArray.length()) {
                val narrJson = narrationArray.getJSONObject(i)
                narration.add(
                    NarrationSegment(
                        text = narrJson.getString("text"),
                        startTime = narrJson.getDouble("startTime").toFloat(),
                        duration = narrJson.getDouble("duration").toFloat()
                    )
                )
            }
        }
        
        // Parse camera
        val cameraPath = mutableListOf<CameraKeyframe>()
        if (json.has("camera")) {
            val cameraJson = json.getJSONObject("camera")
            val pathArray = cameraJson.getJSONArray("path")
            for (i in 0 until pathArray.length()) {
                val keyframeJson = pathArray.getJSONObject(i)
                val posArray = keyframeJson.getJSONArray("position")
                val targetArray = keyframeJson.getJSONArray("target")
                cameraPath.add(
                    CameraKeyframe(
                        time = keyframeJson.getDouble("time").toFloat(),
                        position = listOf(
                            posArray.getDouble(0).toFloat(),
                            posArray.getDouble(1).toFloat(),
                            posArray.getDouble(2).toFloat()
                        ),
                        target = listOf(
                            targetArray.getDouble(0).toFloat(),
                            targetArray.getDouble(1).toFloat(),
                            targetArray.getDouble(2).toFloat()
                        )
                    )
                )
            }
        }
        
        val duration = json.optDouble("duration", 45.0).toFloat()
        
        return Scene3DGraph(
            nodes = nodes,
            animations = animations,
            camera = CameraPath(cameraPath),
            narration = narration,
            duration = duration
        )
    }
}

// Data classes for 3D scene graph
data class Scene3DGraph(
    val nodes: List<SceneNode>,
    val animations: List<SceneAnimation>,
    val camera: CameraPath,
    val narration: List<NarrationSegment>,
    val duration: Float
) {
    fun toJson(): String {
        return org.json.JSONObject().apply {
            put("nodes", org.json.JSONArray().apply {
                nodes.forEach { node ->
                    put(org.json.JSONObject().apply {
                        put("id", node.id)
                        put("type", node.type)
                        put("shape", node.shape)
                        put("position", org.json.JSONArray().apply {
                            node.position.forEach { put(it) }
                        })
                        put("color", node.color)
                    })
                }
            })
            put("animations", org.json.JSONArray().apply {
                animations.forEach { anim ->
                    put(org.json.JSONObject().apply {
                        put("nodeId", anim.nodeId)
                        put("type", anim.type)
                        put("time", anim.startTime)
                        put("duration", anim.duration)
                    })
                }
            })
            put("camera", org.json.JSONObject().apply {
                put("path", org.json.JSONArray().apply {
                    camera.keyframes.forEach { kf ->
                        put(org.json.JSONObject().apply {
                            put("time", kf.time)
                            put("position", org.json.JSONArray().apply { kf.position.forEach { put(it) } })
                            put("target", org.json.JSONArray().apply { kf.target.forEach { put(it) } })
                        })
                    }
                })
            })
            put("narration", org.json.JSONArray().apply {
                narration.forEach { narr ->
                    put(org.json.JSONObject().apply {
                        put("text", narr.text)
                        put("startTime", narr.startTime)
                        put("duration", narr.duration)
                    })
                }
            })
            put("duration", duration)
        }.toString()
    }
}

data class SceneNode(
    val id: String,
    val type: String,
    val shape: String,
    val position: List<Float>,
    val color: String
)

data class SceneAnimation(
    val nodeId: String,
    val type: String,
    val startTime: Float,
    val duration: Float
)

data class CameraPath(val keyframes: List<CameraKeyframe>)

data class CameraKeyframe(
    val time: Float,
    val position: List<Float>,
    val target: List<Float>
)

data class NarrationSegment(
    val text: String,
    val startTime: Float,
    val duration: Float
)

