package com.arclass.app

import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
// Unity integration - uncomment when Unity is integrated
// import com.unity3d.player.UnityPlayer

/**
 * Bridge class for Unity-Android communication
 * Handles image processing, OCR, and TTS calls from Unity
 */
class ARBridge(private val context: Context) {

    private val ocrHelper = OCRHelper(context)
    private val ttsHelper = TextToSpeechHelper(context)

    /**
     * Process image from Unity AR camera and return detected topic
     */
    fun processImage(imagePath: String): String {
        // This would process the image sent from Unity
        // For now, return sample topic
        ocrHelper.processImageFromPath(imagePath) { text ->
            val keywords = ocrHelper.extractKeywords(text)
            if (keywords.isNotEmpty()) {
                // Unity integration - uncomment when Unity is integrated
                // UnityPlayer.UnitySendMessage("ARManager", "OnTopicDetected", keywords[0])
            }
        }
        return "processing"
    }

    /**
     * Play narration for topic via Text-to-Speech
     */
    fun playNarration(topicName: String) {
        val firestoreHelper = FirestoreHelper()
        val topicId = when (topicName.lowercase()) {
            "solar system" -> "solar_system"
            "heart", "human heart" -> "human_heart"
            "atom" -> "atom"
            else -> topicName.lowercase().replace(" ", "_")
        }

        firestoreHelper.getTopic(topicId) { topicData ->
            if (topicData != null) {
                ttsHelper.speakDescription(topicData)
            }
        }
    }
}

