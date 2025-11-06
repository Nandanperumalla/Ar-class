package com.arclass.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.InputStream

/**
 * Image Analysis Activity - Upload image, analyze with AI, generate quiz and 3D animation
 */
class ImageAnalysisActivity : AppCompatActivity() {

    private lateinit var imagePreview: ImageView
    private lateinit var btnSelectImage: MaterialButton
    private lateinit var btnAnalyze: MaterialButton
    private lateinit var btnGenerateVideo: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView
    private lateinit var resultCard: MaterialCardView
    private lateinit var quizQuestionsText: TextView
    
    private var selectedImageUri: Uri? = null
    private var imageBitmap: Bitmap? = null
    private var analyzedContent: String? = null
    private var generatedQuestions: List<QuizQuestion>? = null
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedImageUri = uri
                loadImagePreview(uri)
                btnAnalyze.isEnabled = true
                statusText.text = "Image selected. Tap 'Analyze Image' to proceed."
            }
        }
    }
    
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            imageBitmap = it
            imagePreview.setImageBitmap(it)
            btnAnalyze.isEnabled = true
            statusText.text = "Image captured. Tap 'Analyze Image' to proceed."
        }
    }

    private val textRecognizer: TextRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image_analysis)

        initializeViews()
        setupClickListeners()
        requestPermissions()
    }

    private fun initializeViews() {
        imagePreview = findViewById(R.id.imagePreview)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        btnAnalyze = findViewById(R.id.btnAnalyze)
        btnGenerateVideo = findViewById(R.id.btnGenerateVideo)
        progressBar = findViewById(R.id.progressBar)
        statusText = findViewById(R.id.statusText)
        resultCard = findViewById(R.id.resultCard)
        quizQuestionsText = findViewById(R.id.quizQuestionsText)

        btnAnalyze.isEnabled = false
        btnGenerateVideo.isEnabled = false
        resultCard.visibility = View.GONE
    }

    private fun setupClickListeners() {
        btnSelectImage.setOnClickListener {
            showImageSourceDialog()
        }

        btnAnalyze.setOnClickListener {
            analyzeImage()
        }

        btnGenerateVideo.setOnClickListener {
            generate3DAnimationVideo()
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Camera", "Gallery")
        AlertDialog.Builder(this)
            .setTitle("Select Image Source")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> openGallery()
                }
            }
            .show()
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )
            Toast.makeText(this, "Camera permission is required to capture images", Toast.LENGTH_SHORT).show()
        } else {
            cameraLauncher.launch(null)
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
            type = "image/*"
        }
        imagePickerLauncher.launch(intent)
    }

    private fun loadImagePreview(uri: Uri) {
        try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            
            imageBitmap = bitmap
            imagePreview.setImageBitmap(bitmap)
        } catch (e: Exception) {
            Toast.makeText(this, "Error loading image: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun analyzeImage() {
        val bitmap = imageBitmap ?: run {
            Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnAnalyze.isEnabled = false
        statusText.text = "Analyzing image content with AI..."

        // Step 1: Extract text from image using ML Kit OCR
        extractTextFromImage(bitmap) { extractedText ->
            if (extractedText.isBlank()) {
                // Step 2: If no text, use AI Vision API to analyze image
                analyzeImageWithAI(bitmap) { aiAnalysis ->
                    analyzedContent = aiAnalysis
                    generateQuizFromContent(aiAnalysis)
                }
            } else {
                // Step 3: Generate quiz from extracted text
                analyzedContent = extractedText
                generateQuizFromContent(extractedText)
            }
        }
    }

    private fun extractTextFromImage(bitmap: Bitmap, onComplete: (String) -> Unit) {
        val image = InputImage.fromBitmap(bitmap, 0)
        
        textRecognizer.process(image)
            .addOnSuccessListener { visionText ->
                val extractedText = visionText.text
                android.util.Log.d("ImageAnalysis", "Extracted text: $extractedText")
                onComplete(extractedText)
            }
            .addOnFailureListener { e ->
                android.util.Log.e("ImageAnalysis", "OCR failed: ${e.message}", e)
                onComplete("") // Fallback to AI vision
            }
    }

    private fun analyzeImageWithAI(bitmap: Bitmap, onComplete: (String) -> Unit) {
        runOnUiThread {
            statusText.text = "Using AI Vision to understand image content..."
        }

        // Convert bitmap to base64 for API
        val imageHelper = ImageHelper(this)
        imageHelper.convertBitmapToBase64(bitmap) { base64Image ->
            if (base64Image == null) {
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    btnAnalyze.isEnabled = true
                    Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show()
                }
                // Fallback: use image description
                val fallbackDescription = "Educational content image - ${bitmap.width}x${bitmap.height}"
                onComplete(fallbackDescription)
                return@convertBitmapToBase64
            }

            // Call AI Vision API (OpenAI GPT-4 Vision)
            val aiGenerator = AIQuestionGenerator(this)
            aiGenerator.analyzeImageContent(
                base64Image,
                onComplete = { analysis ->
                    runOnUiThread {
                        analyzedContent = analysis
                        onComplete(analysis)
                    }
                },
                onError = { error ->
                    runOnUiThread {
                        progressBar.visibility = View.GONE
                        btnAnalyze.isEnabled = true
                        Toast.makeText(this, "AI Analysis failed: ${error.message}", Toast.LENGTH_SHORT).show()
                    }
                    // Fallback: use image description
                    val fallbackDescription = "Educational content image - ${bitmap.width}x${bitmap.height}"
                    onComplete(fallbackDescription)
                }
            )
        }
    }

    private fun generateQuizFromContent(content: String) {
        statusText.text = "Generating quiz questions from content..."

        val aiGenerator = AIQuestionGenerator(this)
        aiGenerator.generateQuestionsFromText(
            content,
            topic = null,
            onComplete = { questions ->
                runOnUiThread {
                    generatedQuestions = questions
                    progressBar.visibility = View.GONE
                    btnAnalyze.isEnabled = true
                    btnGenerateVideo.isEnabled = true
                    
                    if (questions.isNotEmpty()) {
                        displayQuizResults(questions)
                        statusText.text = "Analysis complete! ${questions.size} questions generated. Tap 'Generate 3D Video' to create animation."
                    } else {
                        statusText.text = "Could not generate questions. Try a different image."
                        Toast.makeText(this, "No questions generated", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onError = { error ->
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    btnAnalyze.isEnabled = true
                    Toast.makeText(this, "Quiz generation failed: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun displayQuizResults(questions: List<QuizQuestion>) {
        resultCard.visibility = View.VISIBLE
        
        val questionsText = questions.mapIndexed { index, question ->
            "${index + 1}. ${question.question}\n   Options: ${question.options.joinToString(", ")}\n   Answer: ${question.options[question.answer]}\n"
        }.joinToString("\n")
        
        quizQuestionsText.text = questionsText
    }

    private fun generate3DAnimationVideo() {
        val content = analyzedContent ?: run {
            Toast.makeText(this, "Please analyze image first", Toast.LENGTH_SHORT).show()
            return
        }

        val questions = generatedQuestions ?: run {
            Toast.makeText(this, "Please generate questions first", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        btnGenerateVideo.isEnabled = false
        statusText.text = "Generating 3D animation video from image content..."

        // Generate 3D scene from content
        val sceneGenerator = Scene3DGenerator(this)
        sceneGenerator.generateSceneFromContent(
            content,
            questions,
            onComplete = { sceneGraph ->
                runOnUiThread {
                    // Navigate to 3D animation player
                    val intent = Intent(this, Scene3DViewerActivity::class.java).apply {
                        putExtra("sceneGraph", sceneGraph.toJson())
                        putExtra("questions", questions.map { it.toJson() }.toTypedArray())
                    }
                    startActivity(intent)
                    
                    progressBar.visibility = View.GONE
                    btnGenerateVideo.isEnabled = true
                    statusText.text = "3D animation video ready!"
                }
            },
            onError = { error ->
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    btnGenerateVideo.isEnabled = true
                    Toast.makeText(this, "Video generation failed: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    private fun requestPermissions() {
        val permissions = mutableListOf<String>()
        
        // Camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
            != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.CAMERA)
        }
        
        // Storage permissions based on Android version
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+ uses granular media permissions
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) 
                != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
            }
        } else {
            // Android 12 and below
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
            }
        }
        
        if (permissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(
                this,
                permissions.toTypedArray(),
                PERMISSION_REQUEST_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE || requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, "Permissions granted - You can now select images", Toast.LENGTH_SHORT).show()
            } else {
                val deniedPermissions = permissions.filterIndexed { index, _ ->
                    grantResults[index] != PackageManager.PERMISSION_GRANTED
                }
                
                if (deniedPermissions.isNotEmpty()) {
                    androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Permissions Required")
                        .setMessage("This feature needs camera and storage permissions to work. Please grant permissions in Settings.")
                        .setPositiveButton("Open Settings") { _, _ ->
                            val intent = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.fromParts("package", packageName, null)
                            }
                            startActivity(intent)
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            }
        }
    }

    companion object {
        private const val PERMISSION_REQUEST_CODE = 100
        private const val CAMERA_PERMISSION_CODE = 101
    }
}

