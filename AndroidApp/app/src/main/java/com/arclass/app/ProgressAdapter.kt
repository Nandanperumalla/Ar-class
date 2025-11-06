package com.arclass.app

import android.animation.ObjectAnimator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.progressindicator.LinearProgressIndicator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RecyclerView Adapter for displaying quiz progress results with animations
 */
class ProgressAdapter(private val results: List<QuizResult>) :
    RecyclerView.Adapter<ProgressAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTopic: TextView = itemView.findViewById(R.id.tvTopic)
        val tvScore: TextView = itemView.findViewById(R.id.tvScore)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val chipScore: Chip = itemView.findViewById(R.id.chipScore)
        val progressBar: LinearProgressIndicator = itemView.findViewById(R.id.progressBar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_progress, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val result = results[position]
        
        // Format topic name
        val topicName = result.topicId.replace("_", " ")
            .split(" ")
            .joinToString(" ") { word ->
                word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
        holder.tvTopic.text = topicName
        
        // Display score
        holder.tvScore.text = "Score: ${result.score}/${result.totalQuestions}"
        holder.chipScore.text = "${result.percentage}%"
        
        // Format date
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        holder.tvDate.text = dateFormat.format(Date(result.timestamp))
        
        // Animate progress bar
        holder.progressBar.progress = 0
        ObjectAnimator.ofInt(holder.progressBar, "progress", 0, result.percentage).apply {
            duration = 1000
            startDelay = (position * 100).toLong()
            interpolator = DecelerateInterpolator()
            start()
        }
        
        // Animate item appearance
        holder.itemView.alpha = 0f
        holder.itemView.translationY = 30f
        ObjectAnimator.ofFloat(holder.itemView, "alpha", 0f, 1f).apply {
            duration = 400
            startDelay = (position * 50).toLong()
            start()
        }
        ObjectAnimator.ofFloat(holder.itemView, "translationY", 30f, 0f).apply {
            duration = 400
            interpolator = DecelerateInterpolator()
            startDelay = (position * 50).toLong()
            start()
        }
    }

    override fun getItemCount() = results.size
}
