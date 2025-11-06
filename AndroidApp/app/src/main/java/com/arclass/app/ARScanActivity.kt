package com.arclass.app

import android.animation.ObjectAnimator
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.appbar.MaterialToolbar
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * AR Scan Activity - Handles camera preview, capture, and OCR text recognition
 */
class ARScanActivity : AppCompatActivity() {

    private lateinit var btnCapture: MaterialButton
    private lateinit var btnBack: MaterialButton
    private lateinit var statusCard: MaterialCardView
    private lateinit var processingCard: MaterialCardView
    private lateinit var toolbar: MaterialToolbar
    private lateinit var cameraPreview: PreviewView
    private lateinit var ocrHelper: OCRHelper
    private lateinit var firestoreHelper: FirestoreHelper
    
    private var imageCapture: ImageCapture? = null
    private var cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var cameraProvider: ProcessCameraProvider? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ar_scan)

        initializeComponents()
        setupToolbar()
        setupAnimations()
        setupListeners()
        startCamera()
    }

    private fun initializeComponents() {
        btnCapture = findViewById(R.id.btnCapture)
        btnBack = findViewById(R.id.btnBack)
        statusCard = findViewById(R.id.statusCard)
        processingCard = findViewById(R.id.processingCard)
        toolbar = findViewById(R.id.toolbar)
        cameraPreview = findViewById(R.id.cameraPreview)
        ocrHelper = OCRHelper(this)
        firestoreHelper = FirestoreHelper()
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        toolbar.setNavigationOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    private fun setupAnimations() {
        // Animate status card
        statusCard.alpha = 0f
        statusCard.translationY = -30f

        ObjectAnimator.ofFloat(statusCard, "alpha", 0f, 1f).apply {
            duration = 600
            startDelay = 300
            start()
        }

        ObjectAnimator.ofFloat(statusCard, "translationY", -30f, 0f).apply {
            duration = 600
            interpolator = DecelerateInterpolator()
            startDelay = 300
            start()
        }

        // Animate buttons
        btnCapture.alpha = 0f
        btnBack.alpha = 0f
        btnCapture.translationY = 50f
        btnBack.translationY = 50f

        ObjectAnimator.ofFloat(btnCapture, "alpha", 0f, 1f).apply {
            duration = 500
            startDelay = 400
            start()
        }
        ObjectAnimator.ofFloat(btnCapture, "translationY", 50f, 0f).apply {
            duration = 500
            interpolator = DecelerateInterpolator()
            startDelay = 400
            start()
        }

        ObjectAnimator.ofFloat(btnBack, "alpha", 0f, 1f).apply {
            duration = 500
            startDelay = 500
            start()
        }
        ObjectAnimator.ofFloat(btnBack, "translationY", 50f, 0f).apply {
            duration = 500
            interpolator = DecelerateInterpolator()
            startDelay = 500
            start()
        }
    }

    private fun setupListeners() {
        btnCapture.setOnClickListener {
            captureImage()
        }

        btnBack.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            try {
                // Camera provider is now guaranteed to be available
                cameraProvider = cameraProviderFuture.get()

                // Build preview use case
                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.setSurfaceProvider(cameraPreview.surfaceProvider)
                    }

                // Build image capture use case
                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                // Select back camera as a default (or front if back not available)
                val cameraSelector = try {
                    CameraSelector.DEFAULT_BACK_CAMERA
                } catch (e: Exception) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                }

                try {
                    // Unbind use cases before rebinding
                    cameraProvider?.unbindAll()

                    // Bind use cases to camera
                    cameraProvider?.bindToLifecycle(
                        this,
                        cameraSelector,
                        preview,
                        imageCapture
                    )
                } catch (exc: Exception) {
                    Toast.makeText(this, "Camera initialization failed", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Camera setup failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun captureImage() {
        val imageCapture = imageCapture ?: run {
            Toast.makeText(this, "Camera not ready", Toast.LENGTH_SHORT).show()
            return
        }

        // Show processing indicator
        showProcessing(true)
        
        // Animate button press
        btnCapture.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                btnCapture.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()

        // Create output file options
        val outputFileOptions = ImageCapture.OutputFileOptions.Builder(
            createImageFile()
        ).build()

        // Set up image capture listener
        imageCapture.takePicture(
            outputFileOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exception: ImageCaptureException) {
                    showProcessing(false)
                    Toast.makeText(
                        this@ARScanActivity,
                        "Capture failed: ${exception.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    // Image saved successfully, now process it
                    val uri = output.savedUri
                    if (uri != null) {
                        processCapturedImage(uri.toString())
                    } else {
                        showProcessing(false)
                        Toast.makeText(
                            this@ARScanActivity,
                            "Failed to save image",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }

    private fun processCapturedImage(imagePath: String) {
        try {
            if (imagePath.isNotEmpty()) {
                // Load bitmap from URI
                val uri = android.net.Uri.parse(imagePath)
                val inputStream = contentResolver.openInputStream(uri)
                
                if (inputStream != null) {
                    val bitmap = android.graphics.BitmapFactory.decodeStream(inputStream)
                    inputStream.close()
                    
                    if (bitmap != null) {
                        // Process actual image with OCR
                        ocrHelper.processImage(bitmap, { text ->
                            android.util.Log.d("ARScan", "OCR detected text: $text")
                            detectTopicFromText(text)
                            showProcessing(false)
                        }, { error ->
                            android.util.Log.e("ARScan", "OCR failed: ${error.message}", error)
                            showProcessing(false)
                            Toast.makeText(
                                this,
                                "OCR processing failed. Please try again with better lighting.",
                                Toast.LENGTH_LONG
                            ).show()
                        })
                    } else {
                        showProcessing(false)
                        Toast.makeText(this, "Failed to load image. Please try again.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    showProcessing(false)
                    Toast.makeText(this, "Could not access image file.", Toast.LENGTH_SHORT).show()
                }
            } else {
                showProcessing(false)
                Toast.makeText(this, "Image path is empty. Please try capturing again.", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            android.util.Log.e("ARScan", "Error processing image: ${e.message}", e)
            showProcessing(false)
            Toast.makeText(
                this,
                "Error processing image: ${e.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun createImageFile(): java.io.File {
        val timeStamp = System.currentTimeMillis()
        val storageDir = getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES)
        return java.io.File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
    }

    private fun showProcessing(show: Boolean) {
        if (show) {
            processingCard.visibility = View.VISIBLE
            processingCard.alpha = 0f
            processingCard.scaleX = 0.8f
            processingCard.scaleY = 0.8f
            
            ObjectAnimator.ofFloat(processingCard, "alpha", 0f, 1f).apply {
                duration = 300
                start()
            }
            ObjectAnimator.ofFloat(processingCard, "scaleX", 0.8f, 1f).apply {
                duration = 300
                interpolator = DecelerateInterpolator()
                start()
            }
            ObjectAnimator.ofFloat(processingCard, "scaleY", 0.8f, 1f).apply {
                duration = 300
                interpolator = DecelerateInterpolator()
                start()
            }
            
            btnCapture.isEnabled = false
        } else {
            val fadeOut = ObjectAnimator.ofFloat(processingCard, "alpha", 1f, 0f).apply {
                duration = 300
            }
            fadeOut.addListener(object : android.animation.AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: android.animation.Animator) {
                    processingCard.visibility = View.GONE
                }
            })
            fadeOut.start()
            btnCapture.isEnabled = true
        }
    }

    private fun detectTopicFromText(recognizedText: String) {
        // Clean and normalize text for better detection
        val cleanedText = recognizedText
            .replace("\n", " ")
            .replace("\r", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        
        if (cleanedText.isBlank() || cleanedText.length < 3) {
            Toast.makeText(this, "No text detected. Please try again with better lighting and ensure text is clearly visible.", Toast.LENGTH_LONG).show()
            return
        }

        // Extract topic dynamically from any content
        val lowerText = cleanedText.lowercase()
        
        // Extract most frequent meaningful words as topic identifier
        val words = lowerText.split(Regex("\\s+"))
            .filter { it.length > 5 }
            .filter { it !in listOf("about", "there", "their", "these", "those", "which", "where", "when", "what", "other", "would", "could") }
            .filter { it.matches(Regex("[a-z]+")) }
        
        val wordFrequency = words.groupingBy { it }.eachCount()
        val topWords = wordFrequency.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }
        
        // Create topic identifier from content (works for ANY content)
        val topic = if (topWords.isNotEmpty()) {
            topWords.joinToString("_")
        } else {
            "content"
        }
        
        android.util.Log.d("ARScan", "Topic detected from content: $topic")
        
        // Create topic data from detected content (works for ANY topic)
        val topicTitle = topic.replace("_", " ").split(" ").joinToString(" ") { 
            it.lowercase().replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() }
        }
        
        val demoData = TopicData(
            id = topic,
            title = topicTitle,
            description = "Educational content detected from scanned page",
            modelPath = "models/$topic.glb",
            quiz = emptyList()
        )
        
        launchARViewer(demoData)
    }

    private fun launchARViewer(topicData: TopicData) {
        val intent = Intent(this, ARViewerActivity::class.java)
        intent.putExtra("topic_id", topicData.id)
        intent.putExtra("topic_title", topicData.title)
        intent.putExtra("model_path", topicData.modelPath)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        cameraProvider?.unbindAll()
    }
}
