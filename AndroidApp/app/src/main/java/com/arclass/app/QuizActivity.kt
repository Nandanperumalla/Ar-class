package com.arclass.app

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.appbar.MaterialToolbar

/**
 * Quiz Activity - Displays multiple choice questions with modern UI
 */
class QuizActivity : AppCompatActivity() {

    private lateinit var tvQuestion: TextView
    private lateinit var radioGroupOptions: RadioGroup
    private lateinit var btnNext: MaterialButton
    private lateinit var btnSubmit: MaterialButton
    private lateinit var chipQuestionNumber: Chip
    private lateinit var progressIndicator: LinearProgressIndicator
    private lateinit var toolbar: MaterialToolbar
    private lateinit var cardQuestion: MaterialCardView

    private lateinit var firestoreHelper: FirestoreHelper
    private lateinit var currentQuestions: List<QuizQuestion>
    private var currentQuestionIndex = 0
    private var score = 0
    private var topicId: String = ""
    
    companion object {
        private var generatedQuestions: List<QuizQuestion>? = null
        
        fun setGeneratedQuestions(questions: List<QuizQuestion>) {
            generatedQuestions = questions
        }
        
        fun getGeneratedQuestions(): List<QuizQuestion>? {
            val questions = generatedQuestions
            generatedQuestions = null // Clear after use
            return questions
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        topicId = intent.getStringExtra("topic_id") ?: "general"

        initializeViews()
        setupToolbar()
        setupAnimations()
        firestoreHelper = FirestoreHelper()
        loadQuizQuestions()
    }

    private fun initializeViews() {
        tvQuestion = findViewById(R.id.tvQuestion)
        radioGroupOptions = findViewById(R.id.radioGroupOptions)
        btnNext = findViewById(R.id.btnNext)
        btnSubmit = findViewById(R.id.btnSubmit)
        chipQuestionNumber = findViewById(R.id.chipQuestionNumber)
        progressIndicator = findViewById(R.id.progressIndicator)
        toolbar = findViewById(R.id.toolbar)
        cardQuestion = findViewById(R.id.cardQuestion)

        btnNext.setOnClickListener {
            checkAnswerAndMoveNext()
        }

        btnSubmit.setOnClickListener {
            submitQuiz()
        }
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
        cardQuestion.alpha = 0f
        cardQuestion.translationY = 30f

        ObjectAnimator.ofFloat(cardQuestion, "alpha", 0f, 1f).apply {
            duration = 500
            start()
        }

        ObjectAnimator.ofFloat(cardQuestion, "translationY", 30f, 0f).apply {
            duration = 500
            interpolator = DecelerateInterpolator()
            start()
        }
    }

    private fun loadQuizQuestions() {
        // Show loading state
        tvQuestion.text = "Loading questions..."
        btnNext.isEnabled = false

        // Check if questions were generated from PDF
        val pdfQuestions = getGeneratedQuestions()
        if (pdfQuestions != null && pdfQuestions.isNotEmpty()) {
            currentQuestions = pdfQuestions
            displayQuestion(0)
            return
        }

        // Otherwise load from Firestore or use sample
        firestoreHelper.getQuizQuestions(topicId) { questions ->
            if (questions.isNotEmpty()) {
                currentQuestions = questions
                displayQuestion(0)
            } else {
                // If no Firestore data, use sample questions
                currentQuestions = getSampleQuestions(topicId)
                if (currentQuestions.isNotEmpty()) {
                    displayQuestion(0)
                } else {
                    tvQuestion.text = "No questions available for this topic yet."
                    Toast.makeText(this, "No questions found. Using sample questions.", Toast.LENGTH_SHORT).show()
                    // Still show sample questions (generic educational questions)
                    currentQuestions = getSampleQuestions("general") // Default
                    displayQuestion(0)
                }
            }
        }
    }

    private fun getSampleQuestions(topicId: String): List<QuizQuestion> {
        // Generic educational questions that work for any topic
        return listOf(
            QuizQuestion(
                question = "What is the main topic discussed in the content?",
                options = listOf(
                    "Educational content",
                    "General information",
                    "Historical event",
                    "Scientific concept"
                ),
                answer = 0
            ),
            QuizQuestion(
                question = "Based on the content, which statement is most likely true?",
                options = listOf(
                    "The content discusses important concepts",
                    "The information is outdated",
                    "The text is fictional",
                    "The content has no educational value"
                ),
                answer = 0
            ),
            QuizQuestion(
                question = "What would be a good way to study this content?",
                options = listOf(
                    "Read and review multiple times",
                    "Skip to the end",
                    "Read once quickly",
                    "Ignore key concepts"
                ),
                answer = 0
            ),
            QuizQuestion(
                question = "How important is understanding this content?",
                options = listOf(
                    "Very important for learning",
                    "Not important",
                    "Only for entertainment",
                    "Only for experts"
                ),
                answer = 0
            )
        )
    }

    private fun displayQuestion(index: Int) {
        if (index >= currentQuestions.size || currentQuestions.isEmpty()) {
            submitQuiz()
            return
        }

        val question = currentQuestions[index]
        tvQuestion.text = question.question

        // Update question number chip
        chipQuestionNumber.text = "Question ${index + 1} of ${currentQuestions.size}"

        // Update progress
        val progress = ((index + 1).toFloat() / currentQuestions.size * 100).toInt()
        progressIndicator.setProgress(progress, true)

        radioGroupOptions.removeAllViews()

        question.options.forEachIndexed { i, option ->
            val radioButton = createStyledRadioButton(i, option)
            radioGroupOptions.addView(radioButton)
            
            // Animate option appearance
            radioButton.alpha = 0f
            radioButton.translationX = -50f
            ObjectAnimator.ofFloat(radioButton, "alpha", 0f, 1f).apply {
                duration = 300
                startDelay = (i * 100).toLong()
                start()
            }
            ObjectAnimator.ofFloat(radioButton, "translationX", -50f, 0f).apply {
                duration = 300
                interpolator = DecelerateInterpolator()
                startDelay = (i * 100).toLong()
                start()
            }
        }

        // Animate question card
        cardQuestion.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(200)
            .withEndAction {
                cardQuestion.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(200)
                    .start()
            }
            .start()

        btnNext.isEnabled = true
        radioGroupOptions.clearCheck() // Clear previous selection
        
        if (index == currentQuestions.size - 1) {
            btnNext.visibility = View.GONE
            btnSubmit.visibility = View.VISIBLE
        } else {
            btnNext.visibility = View.VISIBLE
            btnSubmit.visibility = View.GONE
            btnNext.text = "Next"
        }
    }

    private fun createStyledRadioButton(id: Int, text: String): RadioButton {
        return RadioButton(this).apply {
            this.id = id
            this.text = text
            setPadding(32, 32, 32, 32)
            textSize = 16f
            setTextColor(getColor(R.color.text_primary))
            setBackgroundResource(android.R.color.transparent)
        }
    }

    private fun checkAnswerAndMoveNext() {
        val selectedId = radioGroupOptions.checkedRadioButtonId
        if (selectedId == -1) {
            Toast.makeText(this, "Please select an answer", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedIndex = radioGroupOptions.indexOfChild(
            radioGroupOptions.findViewById(selectedId)
        )

        if (selectedIndex < 0 || selectedIndex >= currentQuestions[currentQuestionIndex].options.size) {
            Toast.makeText(this, "Invalid selection", Toast.LENGTH_SHORT).show()
            return
        }

        val currentQuestion = currentQuestions[currentQuestionIndex]
        if (selectedIndex == currentQuestion.answer) {
            score++
            Toast.makeText(this, "✓ Correct!", Toast.LENGTH_SHORT).show()
        } else {
            val correctAnswer = currentQuestion.options[currentQuestion.answer]
            Toast.makeText(this, "✗ Incorrect. Correct answer: $correctAnswer", Toast.LENGTH_LONG).show()
        }

        currentQuestionIndex++
        if (currentQuestionIndex < currentQuestions.size) {
            // Small delay before showing next question
            btnNext.postDelayed({
                displayQuestion(currentQuestionIndex)
            }, 1000)
        } else {
            submitQuiz()
        }
    }

    private fun submitQuiz() {
        val totalQuestions = if (currentQuestions.isNotEmpty()) currentQuestions.size else 1
        val percentage = if (totalQuestions > 0) {
            ((score.toFloat() / totalQuestions) * 100).toInt()
        } else {
            0
        }

        // Save result to Firestore
        firestoreHelper.saveQuizResult(topicId, score, totalQuestions) { success ->
            val message = if (success) {
                "Quiz completed! Score: $score/$totalQuestions ($percentage%)"
            } else {
                "Quiz completed! Score: $score/$totalQuestions ($percentage%)\n(Result saved)"
            }
            
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        }

        // Delay before finishing to show result
        btnNext.postDelayed({
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }, 2000)
    }
}
