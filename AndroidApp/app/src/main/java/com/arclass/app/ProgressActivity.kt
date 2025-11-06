package com.arclass.app

import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

/**
 * Progress Activity - Shows student quiz performance with modern UI
 */
class ProgressActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var tvTotalScore: TextView
    private lateinit var tvAverageScore: TextView
    private lateinit var emptyState: LinearLayout
    private lateinit var cardTotalScore: View
    private lateinit var cardAverageScore: View
    private lateinit var toolbar: MaterialToolbar
    private lateinit var firestoreHelper: FirestoreHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_progress)

        initializeViews()
        setupToolbar()
        setupAnimations()
        loadProgressData()
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.recyclerViewProgress)
        tvTotalScore = findViewById(R.id.tvTotalScore)
        tvAverageScore = findViewById(R.id.tvAverageScore)
        emptyState = findViewById(R.id.emptyState)
        cardTotalScore = findViewById(R.id.cardTotalScore)
        cardAverageScore = findViewById(R.id.cardAverageScore)
        toolbar = findViewById(R.id.toolbar)

        recyclerView.layoutManager = LinearLayoutManager(this)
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
        // Animate stats cards
        cardTotalScore.alpha = 0f
        cardTotalScore.translationY = 30f
        cardAverageScore.alpha = 0f
        cardAverageScore.translationY = 30f

        ObjectAnimator.ofFloat(cardTotalScore, "alpha", 0f, 1f).apply {
            duration = 500
            start()
        }
        ObjectAnimator.ofFloat(cardTotalScore, "translationY", 30f, 0f).apply {
            duration = 500
            interpolator = DecelerateInterpolator()
            start()
        }

        ObjectAnimator.ofFloat(cardAverageScore, "alpha", 0f, 1f).apply {
            duration = 500
            startDelay = 100
            start()
        }
        ObjectAnimator.ofFloat(cardAverageScore, "translationY", 30f, 0f).apply {
            duration = 500
            interpolator = DecelerateInterpolator()
            startDelay = 100
            start()
        }
    }

    private fun loadProgressData() {
        firestoreHelper.getStudentProgress { results ->
            if (results.isNotEmpty()) {
                val totalScore = results.sumOf { it.score }
                val totalQuestions = results.sumOf { it.totalQuestions }
                
                val averagePercentage = if (results.isNotEmpty()) {
                    results.map { it.percentage }.average().toInt()
                } else {
                    0
                }

                // Animate number changes
                tvTotalScore.text = "$totalScore/$totalQuestions"
                animateNumberChange(tvTotalScore, 0, totalScore, totalQuestions)

                tvAverageScore.text = "$averagePercentage%"
                animateNumberChange(tvAverageScore, 0, averagePercentage)

                recyclerView.adapter = ProgressAdapter(results)
                emptyState.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            } else {
                // Show empty state
                emptyState.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
                
                tvTotalScore.text = "0/0"
                tvAverageScore.text = "0%"
                
                // Animate empty state appearance
                emptyState.alpha = 0f
                ObjectAnimator.ofFloat(emptyState, "alpha", 0f, 1f).apply {
                    duration = 500
                    start()
                }
            }
        }
    }

    private fun animateNumberChange(view: TextView, from: Int, to: Int, total: Int = 100) {
        ObjectAnimator.ofInt(from, to).apply {
            duration = 1000
            addUpdateListener { animation ->
                val value = animation.animatedValue as Int
                if (total == 100) {
                    view.text = "$value%"
                } else {
                    view.text = "$value/$total"
                }
            }
            start()
        }
    }
}
