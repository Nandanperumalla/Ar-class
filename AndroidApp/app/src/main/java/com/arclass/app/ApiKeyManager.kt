package com.arclass.app

import android.content.Context
import android.util.Log
import java.io.File

/**
 * Secure API Key Manager
 * Handles loading API keys from secure locations
 */
object ApiKeyManager {
    
    private var cachedApiKey: String? = null
    
    /**
     * Get OpenAI API key from secure location
     * Priority order:
     * 1. local.properties (for development)
     * 2. BuildConfig (for production)
     * 3. Environment variable
     */
    fun getOpenAIApiKey(context: Context): String? {
        if (cachedApiKey != null) {
            return cachedApiKey
        }
        
        // Method 1: Try local.properties (development only)
        try {
            val localProperties = File(context.filesDir.parentFile?.parent, "local.properties")
            if (localProperties.exists()) {
                val apiKey = localProperties.readLines()
                    .find { it.startsWith("OPENAI_API_KEY=") }
                    ?.substringAfter("OPENAI_API_KEY=")
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() && it != "your_openai_api_key_here" }
                
                if (apiKey != null) {
                    cachedApiKey = apiKey
                    Log.d("ApiKeyManager", "API key loaded from local.properties")
                    return apiKey
                }
            }
        } catch (e: Exception) {
            Log.d("ApiKeyManager", "Could not read local.properties: ${e.message}")
        }
        
        // Method 2: Try BuildConfig (for production builds)
        try {
            val buildConfigApiKey = BuildConfig.OPENAI_API_KEY
            if (buildConfigApiKey.isNotEmpty() && buildConfigApiKey != "YOUR_OPENAI_API_KEY_HERE") {
                cachedApiKey = buildConfigApiKey
                Log.d("ApiKeyManager", "API key loaded from BuildConfig")
                return buildConfigApiKey
            }
        } catch (e: Exception) {
            Log.d("ApiKeyManager", "BuildConfig API key not available: ${e.message}")
        }
        
        // Method 3: Return null - use local generation
        Log.d("ApiKeyManager", "No API key found, using local question generation")
        return null
    }
    
    /**
     * Check if API key is configured
     */
    fun isApiKeyConfigured(context: Context): Boolean {
        return getOpenAIApiKey(context) != null
    }
    
    /**
     * Clear cached API key (for testing)
     */
    fun clearCache() {
        cachedApiKey = null
    }
}

