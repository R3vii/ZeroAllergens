package com.example.zeroallergens

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

/**
 * Rozpoznawanie tekstu ze zdjęcia etykiety/składu lokalnie na urządzeniu za pomocą Google ML Kit Text Recognition.
 * Działa bez połączenia z siecią, bez limitów i bez opłat API.
 */
object LabelTextRecognizer {
    private const val TAG = "LabelTextRecognizer"

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    suspend fun recognizeText(bitmap: Bitmap): String {
        return try {
            val inputImage = InputImage.fromBitmap(bitmap, 0)
            val result = recognizer.process(inputImage).await()
            result.text.trim()
        } catch (e: Exception) {
            Log.e(TAG, "Błąd podczas rozpoznawania tekstu ze zdjęcia", e)
            ""
        }
    }
}
