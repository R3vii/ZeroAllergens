package com.example.zeroallergens

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

/**
 * Wynik rozpoznawania przodu / opakowania produktu.
 */
data class FrontRecognitionResult(
    val query: String,
    val categories: List<String> = emptyList(),
    val rawCandidateWords: List<String> = emptyList()
)

/**
 * Lokalny moduł rozpoznawania marki i nazwy produktu z przodu opakowania (Google ML Kit).
 * Analizuje rozmiar (wysokość) napisów, aby wyłapać główne logo i nazwę (np. „Pepsi", „Tymbark", „Lay's"),
 * ignorując drobne napisy techniczne (pojemność, kalorie, daty).
 *
 * Fallback: jeśli filtrowanie zwraca pusty wynik, używa wszystkich rozpoznanych słów.
 * Fallback 2: jeśli TextRecognition nie zwróci tekstu, używa etykiety z ImageLabeling.
 */
object ProductFrontRecognizer {
    private const val TAG = "ProductFrontRecognizer"

    private val textRecognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val imageLabeler by lazy {
        ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)
    }

    // Wzorce drobnych napisów technicznych, które należy odsiać TYLKO gdy lista jest niepusta
    private val IGNORED_PATTERNS = listOf(
        Regex("""(?i)^\d+([.,]\d+)?\s*(ml|l|g|kg|mg|oz|cl|szt|pcs)$"""),
        Regex("""(?i).*\b(kcal|kj|spożyć|spozyc|przed|data|ważności|waznosci|najlepiej|partia|lot|netto|masa|skład|skladniki|ingredients|recycling|nr\s*\d|e\d{3}|www\.|http)\b.*"""),
        Regex("""(?i)^[0-9\s.,/:;+\-_*#@!?%&()]+$"""),
        Regex("""(?i)^\d{8,14}$"""),
        Regex("""(?i)^(bez\s+glutenu|gluten\s+free|nowość|new|bio|eko|organic|vegan|wegetariańskie|naturalny|natural|premium|classic|original)$""")
    )

    // Słowa do pominięcia przy fallback (łączniki, przysłówki, itp.)
    private val STOPWORDS = setOf(
        "a", "i", "w", "z", "na", "do", "o", "się", "to", "że", "nie", "tak",
        "ml", "l", "g", "kg", "mg", "cl", "oz", "szt", "pcs", "bez", "new", "the", "of"
    )

    suspend fun recognizeFront(bitmap: Bitmap): FrontRecognitionResult {
        return try {
            val inputImage = InputImage.fromBitmap(bitmap, 0)

            // 1. Rozpoznanie tekstu (ML Kit lokalnie, bez limitu API)
            val visionText = textRecognizer.process(inputImage).await()

            // 2. Rozpoznanie kategorii obiektu (jako fallback)
            val labels = try {
                imageLabeler.process(inputImage).await()
                    .filter { it.confidence >= 0.55f }
                    .map { it.text }
            } catch (e: Exception) {
                Log.w(TAG, "Błąd etykietowania obrazu", e)
                emptyList()
            }

            data class TextCandidate(
                val text: String,
                val boxHeight: Int,
                val boxArea: Int
            )

            // Zbieramy WSZYSTKIE linie (przed filtrowaniem) jako fallback
            val allLines = mutableListOf<String>()
            val filteredCandidates = mutableListOf<TextCandidate>()

            for (block in visionText.textBlocks) {
                for (line in block.lines) {
                    val rawText = line.text.trim()
                    if (rawText.length < 2) continue

                    // Zbierz do puli wszystkich linii (do fallback)
                    allLines.add(rawText)

                    // Filtruj techniczne napisy
                    val isIgnored = IGNORED_PATTERNS.any { it.matches(rawText) }
                    if (isIgnored) continue

                    val box = line.boundingBox
                    val height = box?.height() ?: 0
                    val width = box?.width() ?: 0
                    filteredCandidates.add(TextCandidate(rawText, height, width * height))
                }
            }

            // Sortuj filtrowane kandydatury malejąco po wysokości (największe = marka/nazwa)
            val sortedFiltered = filteredCandidates
                .sortedWith(compareByDescending<TextCandidate> { it.boxHeight }.thenByDescending { it.boxArea })

            val query: String = when {
                // Scenariusz A: mamy filtrowane wyniki — bierzemy 1 lub 2 największe
                sortedFiltered.isNotEmpty() -> {
                    if (sortedFiltered.size >= 2) {
                        val first = sortedFiltered[0]
                        val second = sortedFiltered[1]
                        // Łącz dwa największe napisy jeśli podobnej wielkości i łącznie krótkie
                        if (first.boxHeight > 0
                            && second.boxHeight >= (first.boxHeight * 0.60f)
                            && (first.text.length + second.text.length < 28)
                        ) {
                            "${first.text} ${second.text}".trim()
                        } else {
                            first.text
                        }
                    } else {
                        sortedFiltered[0].text
                    }
                }

                // Scenariusz B: filtrowanie wyczyściło wszystko, użyj wszystkich linii (fallback 1)
                allLines.isNotEmpty() -> {
                    // Filtruj stopwords i bardzo krótkie słowa
                    val usefulWords = allLines
                        .flatMap { it.split(Regex("\\s+")) }
                        .filter { it.length >= 3 && it.lowercase() !in STOPWORDS }
                        .take(5)
                    if (usefulWords.isNotEmpty()) usefulWords.joinToString(" ") else allLines.take(2).joinToString(" ")
                }

                // Scenariusz C: brak tekstu w ogóle — użyj pierwszej etykiety ImageLabeling (fallback 2)
                labels.isNotEmpty() -> labels.first()

                // Scenariusz D: totalny brak danych
                else -> ""
            }

            FrontRecognitionResult(
                query = cleanQuery(query),
                categories = labels,
                rawCandidateWords = sortedFiltered.map { it.text }.ifEmpty { allLines }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Błąd rozpoznawania przodu produktu", e)
            FrontRecognitionResult(query = "")
        }
    }

    private fun cleanQuery(raw: String): String {
        return raw
            .replace(Regex("[^\\p{L}\\p{Nd}\\s\\-']"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(60) // ogranicz do 60 znaków
    }
}
