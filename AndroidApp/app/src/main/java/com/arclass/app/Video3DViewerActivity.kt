package com.arclass.app

import android.os.Bundle
import android.view.View
import android.widget.VideoView
import android.widget.TextView
import android.widget.Button
import android.media.MediaPlayer
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.progressindicator.LinearProgressIndicator
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.card.MaterialCardView

/**
 * Video 3D Viewer Activity - Displays 3D animation video from image content
 * For now, shows scene visualization. In future, can render actual video
 */
class Video3DViewerActivity : AppCompatActivity() {

    private lateinit var sceneDescription: TextView
    private lateinit var quizRecyclerView: RecyclerView
    private lateinit var playButton: Button
    private lateinit var progressIndicator: LinearProgressIndicator
    
    private var sceneGraph: Scene3DGraph? = null
    private var questions: List<QuizQuestion>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_3d_viewer)

        // Get scene graph and questions from intent
        val sceneGraphJson = intent.getStringExtra("sceneGraph")
        val questionsJson = intent.getStringArrayExtra("questions")
        
        if (sceneGraphJson != null) {
            sceneGraph = parseSceneGraph(sceneGraphJson)
        }
        
        if (questionsJson != null) {
            questions = questionsJson.map { parseQuestion(it) }
        }

        initializeViews()
        displayContent()
    }

    private fun initializeViews() {
        sceneDescription = findViewById(R.id.sceneDescription)
        quizRecyclerView = findViewById(R.id.quizRecyclerView)
        playButton = findViewById(R.id.playButton)
        progressIndicator = findViewById(R.id.progressIndicator)

        quizRecyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun displayContent() {
        sceneGraph?.let { scene ->
            val description = buildString {
                appendLine("3D Animation Scene")
                appendLine("Duration: ${scene.duration}s")
                appendLine("Objects: ${scene.nodes.size}")
                appendLine("Animations: ${scene.animations.size}")
                appendLine("\nScene Overview:")
                scene.nodes.forEach { node ->
                    appendLine("• ${node.id}: ${node.shape} at ${node.position}")
                }
            }
            sceneDescription.text = description
        }

        questions?.let { quizQuestions ->
            quizRecyclerView.adapter = QuizAdapter(quizQuestions)
        }

        playButton.setOnClickListener {
            // For now, show info. In future, render 3D scene or play video
            android.widget.Toast.makeText(
                this,
                "3D Animation: ${sceneGraph?.nodes?.size ?: 0} objects ready to visualize",
                android.widget.Toast.LENGTH_LONG
            ).show()
            
            // Navigate to quiz if questions available
            if (!questions.isNullOrEmpty()) {
                QuizActivity.setGeneratedQuestions(questions!!)
                val intent = android.content.Intent(this, QuizActivity::class.java).apply {
                    putExtra("topic_id", "image_based")
                }
                startActivity(intent)
            }
        }
    }

    private fun parseSceneGraph(json: String): Scene3DGraph {
        // Parse from JSON string using Scene3DGenerator logic
        val jsonObject = org.json.JSONObject(json)
        val nodes = mutableListOf<SceneNode>()
        val animations = mutableListOf<SceneAnimation>()
        val narration = mutableListOf<NarrationSegment>()
        val cameraPath = mutableListOf<CameraKeyframe>()
        
        // Parse nodes
        if (jsonObject.has("nodes")) {
            val nodesArray = jsonObject.getJSONArray("nodes")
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
        }
        
        // Parse animations
        if (jsonObject.has("animations")) {
            val animationsArray = jsonObject.getJSONArray("animations")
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
        
        // Parse camera
        if (jsonObject.has("camera")) {
            val cameraJson = jsonObject.getJSONObject("camera")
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
        
        // Parse narration
        if (jsonObject.has("narration")) {
            val narrationArray = jsonObject.getJSONArray("narration")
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
        
        val duration = jsonObject.optDouble("duration", 45.0).toFloat()
        
        return Scene3DGraph(
            nodes = nodes,
            animations = animations,
            camera = CameraPath(cameraPath),
            narration = narration,
            duration = duration
        )
    }

    private fun parseQuestion(json: String): QuizQuestion {
        val jsonObject = org.json.JSONObject(json)
        val optionsArray = jsonObject.getJSONArray("options")
        val options = mutableListOf<String>()
        for (i in 0 until optionsArray.length()) {
            options.add(optionsArray.getString(i))
        }
        return QuizQuestion(
            question = jsonObject.getString("question"),
            options = options,
            answer = jsonObject.getInt("answer")
        )
    }
}

