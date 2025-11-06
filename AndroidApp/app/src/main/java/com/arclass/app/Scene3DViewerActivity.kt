package com.arclass.app

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import kotlin.math.cos
import kotlin.math.sin

/**
 * 3D Animation Viewer - Renders and plays 3D animations from scene graph
 * Uses Android animations for cross-device compatibility
 */
class Scene3DViewerActivity : AppCompatActivity() {

    private lateinit var animationContainer: FrameLayout
    private lateinit var playButton: Button
    private lateinit var statusText: TextView
    private lateinit var quizRecyclerView: RecyclerView
    private lateinit var sceneCard: MaterialCardView
    
    private var sceneGraph: Scene3DGraph? = null
    private var questions: List<QuizQuestion>? = null
    private var isPlaying = false
    private var animatorSet: AnimatorSet? = null
    private val animatedViews = mutableListOf<View>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scene_3d_viewer)

        // Setup toolbar
        findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbar)?.apply {
            setNavigationOnClickListener { finish() }
        }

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
        setup3DViewer()
        displayContent()
    }

    private fun initializeViews() {
        animationContainer = findViewById(R.id.animationContainer)
        playButton = findViewById(R.id.playButton)
        statusText = findViewById(R.id.statusText)
        quizRecyclerView = findViewById(R.id.quizRecyclerView)
        sceneCard = findViewById(R.id.sceneCard)

        quizRecyclerView.layoutManager = LinearLayoutManager(this)
    }

    private fun setup3DViewer() {
        playButton.setOnClickListener {
            if (!isPlaying && sceneGraph != null) {
                startAnimation()
            } else {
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
    }

    private fun displayContent() {
        sceneGraph?.let { scene ->
            statusText.text = "3D Scene Ready: ${scene.nodes.size} objects loaded"
            
            // Display scene info
            val sceneInfo = buildString {
                appendLine("🎬 3D Animation Scene")
                appendLine("Duration: ${scene.duration}s")
                appendLine("Objects: ${scene.nodes.size}")
                appendLine("Animations: ${scene.animations.size}")
                appendLine("\nObjects:")
                scene.nodes.forEachIndexed { index, node ->
                    val shapeIcon = when (node.shape.lowercase()) {
                        "sphere" -> "⭕"
                        "cylinder" -> "🔵"
                        else -> "⬜"
                    }
                    appendLine("${shapeIcon} ${node.id}: ${node.shape}")
                }
            }
            findViewById<TextView>(R.id.sceneDescription)?.text = sceneInfo
            
            // Display quiz questions
            questions?.let { quizQuestions ->
                quizRecyclerView.adapter = QuizAdapter(quizQuestions)
            }
            
            playButton.text = "▶️ Play 3D Animation"
            
            // Create objects after view is ready - use multiple attempts to ensure it works
            animationContainer.post {
                if (animationContainer.width > 0 && animationContainer.height > 0) {
                    create3DObjects(scene)
                } else {
                    animationContainer.postDelayed({
                        create3DObjects(scene)
                    }, 500)
                }
            }
        } ?: run {
            statusText.text = "No scene data available"
            playButton.text = "Start Quiz"
        }
    }

    private fun create3DObjects(scene: Scene3DGraph) {
        // Wait for container to have dimensions
        animationContainer.post {
            // Clear existing views
            animationContainer.removeAllViews()
            animatedViews.clear()

            val containerWidth = animationContainer.width
            val containerHeight = animationContainer.height
            
            if (containerWidth == 0 || containerHeight == 0) {
                // Retry if container not ready
                animationContainer.postDelayed({
                    create3DObjects(scene)
                }, 100)
                return@post
            }

            val centerX = containerWidth / 2f
            val centerY = containerHeight / 2f

            scene.nodes.forEachIndexed { index, node ->
                // Create a visual representation of each 3D object
                val objectView = createObjectView(node, index)
                
                // Initial position based on node.position (simplified 2D projection)
                val x = (centerX + node.position[0] * 80f).coerceIn(0f, containerWidth - objectView.layoutParams.width.toFloat())
                val y = (centerY - node.position[1] * 80f).coerceIn(0f, containerHeight - objectView.layoutParams.height.toFloat())
                
                objectView.x = x
                objectView.y = y
                objectView.alpha = 0f
                objectView.scaleX = 0f
                objectView.scaleY = 0f
                objectView.visibility = View.VISIBLE
                
                animationContainer.addView(objectView)
                animatedViews.add(objectView)
            }
            
            statusText.text = "Ready to play: ${scene.nodes.size} objects loaded"
        }
    }

    private fun createObjectView(node: SceneNode, index: Int): View {
        val size = when (node.shape.lowercase()) {
            "sphere" -> 100
            "cylinder" -> 90
            else -> 80
        }
        
        val card = MaterialCardView(this).apply {
            layoutParams = FrameLayout.LayoutParams(size, size)
            radius = when (node.shape.lowercase()) {
                "sphere" -> size.toFloat() / 2f
                else -> 16f
            }
            elevation = 12f
            setPadding(8, 8, 8, 8)
            
            // Parse color - use vibrant highlight colors
            val color = parseColor(node.color)
            setCardBackgroundColor(color)
            
            // Add shape indicator
            val shapeIndicator = View(this@Scene3DViewerActivity).apply {
                layoutParams = FrameLayout.LayoutParams(
                    (size * 0.6f).toInt(),
                    (size * 0.6f).toInt()
                )
                when (node.shape.lowercase()) {
                    "sphere" -> {
                        background = android.graphics.drawable.GradientDrawable().apply {
                            shape = android.graphics.drawable.GradientDrawable.OVAL
                            setColor(android.graphics.Color.parseColor("#FFFFFF"))
                            setAlpha(150)
                        }
                    }
                    "cylinder" -> {
                        background = android.graphics.drawable.GradientDrawable().apply {
                            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                            setColor(android.graphics.Color.parseColor("#FFFFFF"))
                            setAlpha(150)
                            cornerRadius = 8f
                        }
                    }
                    else -> {
                        background = android.graphics.drawable.GradientDrawable().apply {
                            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
                            setColor(android.graphics.Color.parseColor("#FFFFFF"))
                            setAlpha(150)
                            cornerRadius = 4f
                        }
                    }
                }
            }
            
            // Add label
            val label = TextView(this@Scene3DViewerActivity).apply {
                text = node.id.replace("obj", "O")
                textSize = 16f
                setTextColor(android.graphics.Color.WHITE)
                gravity = android.view.Gravity.CENTER
                setTypeface(null, android.graphics.Typeface.BOLD)
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
            
            // Add views in order
            if (shapeIndicator.background != null) {
                addView(shapeIndicator)
                (shapeIndicator.layoutParams as FrameLayout.LayoutParams).gravity = android.view.Gravity.CENTER
            }
            addView(label)
        }
        return card
    }

    private fun parseColor(colorHex: String): Int {
        val hex = colorHex.removePrefix("#")
        val r = hex.substring(0, 2).toInt(16)
        val g = hex.substring(2, 4).toInt(16)
        val b = hex.substring(4, 6).toInt(16)
        return android.graphics.Color.rgb(r, g, b)
    }

    private fun startAnimation() {
        val scene = sceneGraph ?: return
        
        if (animatedViews.isEmpty()) {
            Toast.makeText(this, "Objects not ready yet. Please wait...", Toast.LENGTH_SHORT).show()
            sceneGraph?.let { create3DObjects(it) }
            return
        }
        
        isPlaying = true
        playButton.text = "⏸️ Playing Animation..."
        playButton.isEnabled = false
        statusText.text = "🎬 Animation playing... Watch the objects!"

        // Stop any existing animations
        animatorSet?.cancel()
        animatorSet = null

        // Create animation for each node based on scene animations
        val animators = mutableListOf<ObjectAnimator>()
        val containerWidth = animationContainer.width.toFloat()
        val containerHeight = animationContainer.height.toFloat()
        val centerX = containerWidth / 2f
        val centerY = containerHeight / 2f
        
        scene.nodes.forEachIndexed { index, node ->
            val view = animatedViews.getOrNull(index) ?: return@forEachIndexed
            val anim = scene.animations.find { it.nodeId == node.id }
            
            val startDelayMs = ((anim?.startTime ?: index * 0.3f) * 1000).toLong()
            
            // Reset initial state
            view.alpha = 0f
            view.scaleX = 0f
            view.scaleY = 0f
            view.rotation = 0f
            
            // Appear animation (fade + scale)
            val appearAnim = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f).apply {
                duration = 800L
                startDelay = startDelayMs
            }
            
            val scaleAnim = ObjectAnimator.ofFloat(view, "scaleX", 0f, 1f).apply {
                duration = 800L
                interpolator = android.view.animation.DecelerateInterpolator()
                startDelay = startDelayMs
            }
            
            val scaleYAnim = ObjectAnimator.ofFloat(view, "scaleY", 0f, 1f).apply {
                duration = 800L
                interpolator = android.view.animation.DecelerateInterpolator()
                startDelay = startDelayMs
            }
            
            // Continuous rotation animation
            val rotationAnim = ObjectAnimator.ofFloat(view, "rotation", 0f, 360f).apply {
                duration = 3000L
                repeatCount = ObjectAnimator.INFINITE
                interpolator = LinearInterpolator()
                startDelay = startDelayMs + 800
            }
            
            // Circular movement animation
            val angle = index * 72f // 360/5 = 72 degrees per object
            val radius = 120f + index * 20f
            val startAngle = angle * Math.PI / 180.0
            val endAngle = (angle + 360) * Math.PI / 180.0
            
            // Create path for circular motion
            val pathPoints = mutableListOf<Float>()
            for (i in 0..20) {
                val currentAngle = startAngle + (endAngle - startAngle) * i / 20.0
                val x = centerX + radius * cos(currentAngle).toFloat()
                val y = centerY + radius * sin(currentAngle).toFloat()
                pathPoints.add(x)
                pathPoints.add(y)
            }
            
            val moveXAnim = ObjectAnimator.ofFloat(view, "x", view.x, 
                (centerX + radius * cos(startAngle)).toFloat()
            ).apply {
                duration = 4000L
                repeatCount = ObjectAnimator.INFINITE
                repeatMode = ObjectAnimator.RESTART
                interpolator = LinearInterpolator()
                startDelay = startDelayMs + 800
                
                addUpdateListener { anim ->
                    val progress = anim.animatedFraction
                    val currentAngle = startAngle + (endAngle - startAngle) * progress
                    val x = centerX + radius * cos(currentAngle).toFloat()
                    val y = centerY + radius * sin(currentAngle).toFloat()
                    view.x = x.coerceIn(0f, containerWidth - view.width)
                    view.y = y.coerceIn(0f, containerHeight - view.height)
                }
            }
            
            // Bounce effect
            val bounceAnim = ObjectAnimator.ofFloat(view, "translationY", 0f, -30f, 0f).apply {
                duration = 1500L
                repeatCount = ObjectAnimator.INFINITE
                repeatMode = ObjectAnimator.REVERSE
                interpolator = android.view.animation.BounceInterpolator()
                startDelay = startDelayMs + 1000
            }
            
            animators.add(appearAnim)
            animators.add(scaleAnim)
            animators.add(scaleYAnim)
            animators.add(rotationAnim)
            animators.add(moveXAnim)
            animators.add(bounceAnim)
        }
        
        animatorSet = AnimatorSet().apply {
            playTogether(animators as Collection<android.animation.Animator>)
            addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    runOnUiThread {
                        isPlaying = false
                        playButton.text = "✅ Animation Complete - Start Quiz"
                        playButton.isEnabled = true
                        statusText.text = "Animation completed! Tap button to start quiz."
                    }
                }
            })
            start()
        }
        
        // Update status during animation
        val totalDuration = (scene.duration * 1000).toLong()
        playButton.postDelayed({
            if (isPlaying) {
                statusText.text = "Animation in progress... ${scene.nodes.size} objects animating!"
            }
        }, 2000)
    }

    override fun onPause() {
        super.onPause()
        animatorSet?.cancel()
    }

    override fun onResume() {
        super.onResume()
        // Ensure objects are created when resuming
        sceneGraph?.let { 
            if (animatedViews.isEmpty()) {
                animationContainer.postDelayed({
                    create3DObjects(it)
                }, 300)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && sceneGraph != null && animatedViews.isEmpty()) {
            // Recreate objects when view is ready
            animationContainer.postDelayed({
                sceneGraph?.let { create3DObjects(it) }
            }, 200)
        }
    }

    private fun parseSceneGraph(json: String): Scene3DGraph {
        val jsonObject = org.json.JSONObject(json)
        val nodes = mutableListOf<SceneNode>()
        val animations = mutableListOf<SceneAnimation>()
        val narration = mutableListOf<NarrationSegment>()
        val cameraPath = mutableListOf<CameraKeyframe>()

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
