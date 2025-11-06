package com.arclass.app

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/**
 * AR Viewer Activity - Displays Unity AR scene with 3D model
 * This activity embeds the Unity AR scene
 */
class ARViewerActivity : AppCompatActivity() {

    private lateinit var tvTopicTitle: TextView
    private lateinit var btnPlayNarration: Button
    private lateinit var btnStartQuiz: Button
    private lateinit var btnBack: Button
    private lateinit var ttsHelper: TextToSpeechHelper
    private lateinit var firestoreHelper: FirestoreHelper

    private var topicId: String = ""
    private var topicTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ar_viewer)

        topicId = intent.getStringExtra("topic_id") ?: ""
        topicTitle = intent.getStringExtra("topic_title") ?: ""

        initializeViews()
        setupListeners()
        loadTopicData()
    }

    private fun initializeViews() {
        tvTopicTitle = findViewById(R.id.tvTopicTitle)
        btnPlayNarration = findViewById(R.id.btnPlayNarration)
        btnStartQuiz = findViewById(R.id.btnStartQuiz)
        btnBack = findViewById(R.id.btnBack)

        tvTopicTitle.text = topicTitle
        ttsHelper = TextToSpeechHelper(this)
        firestoreHelper = FirestoreHelper()
    }

    private fun setupListeners() {
        btnPlayNarration.setOnClickListener {
            playNarration()
        }

        btnStartQuiz.setOnClickListener {
            startQuiz()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadTopicData() {
        if (topicId.isNotEmpty()) {
            firestoreHelper.getTopic(topicId) { topicData ->
                if (topicData != null) {
                    topicTitle = topicData.title
                    tvTopicTitle.text = topicTitle
                }
            }
        }
    }

    private fun playNarration() {
        if (topicId.isNotEmpty()) {
            firestoreHelper.getTopic(topicId) { topicData ->
                if (topicData != null) {
                    ttsHelper.speakDescription(topicData)
                }
            }
        }
    }

    private fun startQuiz() {
        val intent = Intent(this, QuizActivity::class.java)
        intent.putExtra("topic_id", topicId)
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        ttsHelper.release()
    }
}

