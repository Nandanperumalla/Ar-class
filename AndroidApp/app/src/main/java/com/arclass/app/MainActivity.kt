package com.arclass.app

import android.Manifest
import android.animation.ObjectAnimator
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView

/**
 * Main Activity - Home Screen with modern UI and animations
 */
class MainActivity : AppCompatActivity() {

    private lateinit var btnScan: MaterialCardView
    private lateinit var btnQuiz: MaterialCardView
    private lateinit var btnProgress: MaterialCardView
    private lateinit var btnPDFUpload: MaterialCardView
    private lateinit var logoContainer: View

    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 100
    }

    // Modern Activity Result API for PDF picker
    private val pdfPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                android.util.Log.d("MainActivity", "PDF selected: $uri")
                // Grant persistent permission
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    android.util.Log.d("MainActivity", "Permission granted for URI")
                } catch (e: Exception) {
                    android.util.Log.w("MainActivity", "Could not take persistable permission: ${e.message}")
                    // Try to process anyway - might work without persistable permission
                }
                
                // Process PDF file
                processPDFFile(uri)
            } ?: run {
                Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show()
                android.util.Log.w("MainActivity", "No URI in result data")
            }
        } else if (result.resultCode != RESULT_CANCELED) {
            Toast.makeText(this, "Error selecting PDF file", Toast.LENGTH_SHORT).show()
            android.util.Log.w("MainActivity", "PDF selection failed with result code: ${result.resultCode}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initializeViews()
        setupAnimations()
        setupClickListeners()
        setupImageAnalysisButton()
        requestCameraPermission()
    }
    
    private fun setupImageAnalysisButton() {
        findViewById<MaterialCardView>(R.id.btnImageAnalysis)?.setOnClickListener {
            animateButtonPress(it)
            startActivityWithTransition(Intent(this, ImageAnalysisActivity::class.java))
        }
    }

    private fun initializeViews() {
        btnScan = findViewById(R.id.btnScan)
        btnQuiz = findViewById(R.id.btnQuiz)
        btnProgress = findViewById(R.id.btnProgress)
        btnPDFUpload = findViewById(R.id.btnPDFUpload)
        logoContainer = findViewById(R.id.logoContainer)
    }

    private fun setupAnimations() {
        // Animate logo on entry
        logoContainer.alpha = 0f
        logoContainer.scaleX = 0.5f
        logoContainer.scaleY = 0.5f

        ObjectAnimator.ofFloat(logoContainer, "alpha", 0f, 1f).apply {
            duration = 800
            startDelay = 200
            start()
        }

        ObjectAnimator.ofFloat(logoContainer, "scaleX", 0.5f, 1f).apply {
            duration = 800
            interpolator = DecelerateInterpolator()
            startDelay = 200
            start()
        }

        ObjectAnimator.ofFloat(logoContainer, "scaleY", 0.5f, 1f).apply {
            duration = 800
            interpolator = DecelerateInterpolator()
            startDelay = 200
            start()
        }

        // Animate buttons on entry
        animateView(btnScan, 400)
        animateView(btnQuiz, 500)
        animateView(btnProgress, 600)
        animateView(btnPDFUpload, 700)
        // Animate Image Analysis button
        findViewById<MaterialCardView>(R.id.btnImageAnalysis)?.let {
            animateView(it, 800)
        }
    }

    private fun animateView(view: View, delay: Long) {
        view.alpha = 0f
        view.translationY = 50f

        ObjectAnimator.ofFloat(view, "alpha", 0f, 1f).apply {
            duration = 600
            startDelay = delay
            start()
        }

        ObjectAnimator.ofFloat(view, "translationY", 50f, 0f).apply {
            duration = 600
            interpolator = DecelerateInterpolator()
            startDelay = delay
            start()
        }
    }

    private fun setupClickListeners() {
        // Scan Button
        btnScan.setOnClickListener {
            animateButtonPress(it)
            startActivityWithTransition(Intent(this, ARScanActivity::class.java))
        }

        // Quiz Button
        btnQuiz.setOnClickListener {
            animateButtonPress(it)
            val intent = Intent(this, QuizActivity::class.java)
            intent.putExtra("topic_id", "general") // Default topic
            startActivityWithTransition(intent)
        }

        // Progress Button
        btnProgress.setOnClickListener {
            animateButtonPress(it)
            startActivityWithTransition(Intent(this, ProgressActivity::class.java))
        }
        
        // PDF Upload Button
        btnPDFUpload.setOnClickListener {
            animateButtonPress(it)
            openPDFPicker()
        }
        
    }

    private fun animateButtonPress(view: View) {
        view.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()
    }

    private fun startActivityWithTransition(intent: Intent) {
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    private fun requestCameraPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                CAMERA_PERMISSION_REQUEST_CODE
            )
        }
    }

    private fun openPDFPicker() {
        android.util.Log.d("MainActivity", "Opening PDF picker...")
        
        try {
            // Method 1: ACTION_OPEN_DOCUMENT (Recommended for Android 5.0+)
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type = "application/pdf"
                addCategory(Intent.CATEGORY_OPENABLE)
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/pdf"))
                // Add flags for better compatibility
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            
            try {
                android.util.Log.d("MainActivity", "Trying ACTION_OPEN_DOCUMENT")
                pdfPickerLauncher.launch(intent)
                return
            } catch (e: Exception) {
                android.util.Log.w("MainActivity", "ACTION_OPEN_DOCUMENT failed: ${e.message}", e)
            }
            
            // Method 2: ACTION_GET_CONTENT (Fallback for older devices)
            val fallbackIntent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "application/pdf"
                addCategory(Intent.CATEGORY_OPENABLE)
                putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/pdf"))
            }
            
            try {
                android.util.Log.d("MainActivity", "Trying ACTION_GET_CONTENT as fallback")
                pdfPickerLauncher.launch(Intent.createChooser(fallbackIntent, "Select PDF File"))
                return
            } catch (e2: Exception) {
                android.util.Log.w("MainActivity", "ACTION_GET_CONTENT failed: ${e2.message}", e2)
            }
            
            // Method 3: Direct file browser intent (Last resort)
            val browserIntent = Intent(Intent.ACTION_VIEW).apply {
                type = "application/pdf"
                setDataAndType(android.net.Uri.parse("content://com.android.externalstorage.documents"), "application/pdf")
            }
            
            try {
                android.util.Log.d("MainActivity", "Trying browser intent as last resort")
                pdfPickerLauncher.launch(browserIntent)
                return
            } catch (e3: Exception) {
                android.util.Log.e("MainActivity", "All PDF picker methods failed", e3)
            }
            
            // If all methods fail, show helpful error
            showPDFPickerError()
            
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Critical error opening PDF picker: ${e.message}", e)
            showPDFPickerError()
        }
    }
    
    private fun showPDFPickerError() {
        AlertDialog.Builder(this)
            .setTitle("Cannot Open File Picker")
            .setMessage("Please ensure you have a file manager app installed (like Files or Google Drive). You can also manually copy PDF files to your device.")
            .setPositiveButton("OK") { _, _ -> }
            .setNegativeButton("Open Settings") { _, _ ->
                try {
                    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = android.net.Uri.fromParts("package", packageName, null)
                    })
                } catch (e: Exception) {
                    android.util.Log.e("MainActivity", "Cannot open settings: ${e.message}")
                }
            }
            .show()
        
        Toast.makeText(
            this,
            "Unable to open file picker. Please install a file manager app.",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            CAMERA_PERMISSION_REQUEST_CODE -> {
                if (grantResults.isEmpty() || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                    Toast.makeText(
                        this,
                        "Camera permission is required to scan textbook pages",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun processPDFFile(uri: Uri) {
        android.util.Log.d("MainActivity", "Processing PDF file: $uri")
        
        // Show progress dialog or loading indicator
        val progressDialog = android.app.ProgressDialog(this).apply {
            setMessage("Processing PDF...\nPlease wait")
            setCancelable(false)
            show()
        }
        
        try {
            val pdfHelper = PDFHelper(this)
            val ocrHelper = OCRHelper(this)
            
            android.util.Log.d("MainActivity", "Starting PDF text extraction...")
            
            // Extract text from PDF
            pdfHelper.extractTextFromPDF(
                uri,
                onComplete = { text ->
                    progressDialog.dismiss()
                    
                    android.util.Log.d("MainActivity", "PDF text extracted, length: ${text.length}")
                    
                    if (text.isBlank() || text.trim().length < 10) {
                        Toast.makeText(
                            this,
                            "PDF appears to be empty or contains no readable text.\n\nPlease ensure:\n• PDF is not password-protected\n• PDF contains actual text (not just images)\n• PDF is not corrupted",
                            Toast.LENGTH_LONG
                        ).show()
                        android.util.Log.w("MainActivity", "PDF text is empty or too short")
                        return@extractTextFromPDF
                    }
                    
                    android.util.Log.d("MainActivity", "PDF text preview: ${text.take(200)}...")
                    
                    // Detect topic from extracted text
                    val topic = detectTopicFromText(text, ocrHelper)
                    android.util.Log.d("MainActivity", "Detected topic: $topic")
                    
                    // Show processing message
                    Toast.makeText(
                        this,
                        "Generating quiz questions from PDF...",
                        Toast.LENGTH_SHORT
                    ).show()
                    
                    // Try AI-powered question generation first, fallback to local
                    val aiGenerator = AIQuestionGenerator(this)
                    aiGenerator.generateQuestionsFromText(
                        text,
                        topic,
                        onComplete = { aiQuestions ->
                            if (aiQuestions.isNotEmpty()) {
                                android.util.Log.d("MainActivity", "AI generated ${aiQuestions.size} questions")
                                handleQuizQuestions(aiQuestions, topic)
                            } else {
                                android.util.Log.d("MainActivity", "AI generation returned empty, using local generation")
                                generateQuestionsLocally(text, topic, pdfHelper)
                            }
                        },
                        onError = { error ->
                            android.util.Log.w("MainActivity", "AI generation failed, using local: ${error.message}", error)
                            generateQuestionsLocally(text, topic, pdfHelper)
                        }
                    )
                },
                onError = { error ->
                    progressDialog.dismiss()
                    android.util.Log.e("MainActivity", "PDF processing error: ${error.message}", error)
                    
                    val errorMessage = when {
                        error.message?.contains("permission", ignoreCase = true) == true -> 
                            "Permission denied. Please try selecting the file again or grant storage permission."
                        error.message?.contains("password", ignoreCase = true) == true ->
                            "PDF is password-protected. Please use an unlocked PDF file."
                        error.message?.contains("corrupted", ignoreCase = true) == true ->
                            "PDF file appears to be corrupted. Please try a different PDF."
                        else ->
                            "Error processing PDF: ${error.localizedMessage ?: error.message}\n\nPlease ensure:\n• PDF is not password-protected\n• PDF contains readable text\n• PDF file is not corrupted"
                    }
                    
                    AlertDialog.Builder(this)
                        .setTitle("PDF Processing Error")
                        .setMessage(errorMessage)
                        .setPositiveButton("OK") { _, _ -> }
                        .show()
                }
            )
        } catch (e: Exception) {
            progressDialog.dismiss()
            android.util.Log.e("MainActivity", "Error in processPDFFile: ${e.message}", e)
            Toast.makeText(
                this,
                "Unexpected error: ${e.localizedMessage ?: e.message}\n\nPlease try again.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Handle quiz questions and navigate to quiz screen
     */
    private fun handleQuizQuestions(questions: List<QuizQuestion>, topic: String?) {
        if (questions.isNotEmpty()) {
            android.util.Log.d("MainActivity", "Handling ${questions.size} quiz questions")
            
            // Store questions in a way QuizActivity can access
            QuizActivity.setGeneratedQuestions(questions)
            
            // Navigate to Quiz Activity with generated questions
            val intent = Intent(this, QuizActivity::class.java).apply {
                putExtra("topic_id", topic ?: "general")
            }
            
            startActivityWithTransition(intent)
            Toast.makeText(
                this,
                "PDF processed! ${questions.size} questions generated.",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            android.util.Log.w("MainActivity", "No questions generated")
            Toast.makeText(
                this,
                "Could not generate questions from PDF. Using sample questions instead.",
                Toast.LENGTH_LONG
            ).show()
            
            // Still navigate to quiz with sample questions
            val intent = Intent(this, QuizActivity::class.java).apply {
                putExtra("topic_id", topic ?: "general")
            }
            startActivityWithTransition(intent)
        }
    }

    /**
     * Generate questions locally (fallback method)
     */
    private fun generateQuestionsLocally(text: String, topic: String?, pdfHelper: PDFHelper) {
        android.util.Log.d("MainActivity", "Generating questions locally")
        val questions = pdfHelper.generateQuestionsFromContent(text, topic)
        handleQuizQuestions(questions, topic)
    }

    /**
     * Detect topic from text (optional - for context only)
     * Returns a general topic identifier, not limited to specific subjects
     */
    private fun detectTopicFromText(text: String, ocrHelper: OCRHelper): String? {
        // Extract general topic from content
        // This is just for context - questions are generated from ANY content
        val lowerText = text.lowercase()
        
        // Extract the most frequent meaningful words as topic hints
        val words = lowerText.split(Regex("\\s+"))
            .filter { it.length > 5 }
            .filter { it !in listOf("about", "there", "their", "these", "those", "which", "where", "when", "what", "other") }
        
        val wordFrequency = words.groupingBy { it }.eachCount()
        val topWords = wordFrequency.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }
        
        // Return general topic identifier based on content
        return when {
            topWords.isNotEmpty() -> topWords.joinToString("_")
            else -> "general"
        }
    }
}
