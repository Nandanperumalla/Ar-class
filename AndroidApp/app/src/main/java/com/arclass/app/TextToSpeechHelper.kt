package com.arclass.app

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Helper class for Text-to-Speech narration
 */
class TextToSpeechHelper(private val context: Context) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    init {
        tts = TextToSpeech(context, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Language not supported
                isInitialized = false
            } else {
                isInitialized = true
            }
        }
    }

    /**
     * Speak the description of a topic
     */
    fun speakDescription(topicData: TopicData) {
        if (!isInitialized) {
            return
        }

        val text = "${topicData.title}. ${topicData.description}"
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    /**
     * Speak custom text
     */
    fun speak(text: String) {
        if (!isInitialized) {
            return
        }

        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    /**
     * Stop speaking
     */
    fun stop() {
        tts?.stop()
    }

    /**
     * Release resources
     */
    fun release() {
        tts?.stop()
        tts?.shutdown()
    }
}

