package com.arclass.app

import android.content.Context
import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

/**
 * Helper class for image processing and conversion
 */
class ImageHelper(private val context: Context) {

    private val executor = Executors.newSingleThreadExecutor()

    /**
     * Convert Bitmap to Base64 string for API upload
     */
    fun convertBitmapToBase64(bitmap: Bitmap, onComplete: (String?) -> Unit) {
        executor.execute {
            try {
                // Resize bitmap if too large (max 2048x2048 for API efficiency)
                val resizedBitmap = resizeBitmap(bitmap, 2048)
                
                // Compress to JPEG
                val outputStream = ByteArrayOutputStream()
                resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
                
                // Convert to Base64
                val byteArray = outputStream.toByteArray()
                val base64 = Base64.encodeToString(byteArray, Base64.NO_WRAP)
                
                Log.d("ImageHelper", "Image converted to Base64: ${base64.length} chars")
                onComplete("data:image/jpeg;base64,$base64")
            } catch (e: Exception) {
                Log.e("ImageHelper", "Error converting bitmap: ${e.message}", e)
                onComplete(null)
            }
        }
    }

    /**
     * Resize bitmap if exceeds max dimensions
     */
    private fun resizeBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }

        val ratio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int

        if (width > height) {
            newWidth = maxDimension
            newHeight = (maxDimension / ratio).toInt()
        } else {
            newWidth = (maxDimension * ratio).toInt()
            newHeight = maxDimension
        }

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }
}

