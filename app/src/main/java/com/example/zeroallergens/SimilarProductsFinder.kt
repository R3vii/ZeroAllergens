package com.example.zeroallergens

import android.content.Context
import android.util.Log
import com.example.zeroallergens.db.AppDatabase
import com.example.zeroallergens.db.toProduct

/**
 * Model prezentujący znaleziony podobny produkt wraz z oceną podobieństwa i statusem glutenu.
 */
data class SimilarProduct(
    val barcode: String,
    val name: String,
    val brand: String,
    val imageUrl: String?,
    val product: Product,
    val glutenStatus: GlutenStatus,
    val matchScore: Int,
    val matchReason: String
)

object SimilarProductsFinder {
    private const val TAG = "SimilarProductsFinder"

    private val STOP_WORDS = setOf(
        "i", "w", "z", "ze", "na", "do", "dla", "oraz", "lub", "albo", "ani",
        "nie", "może", "moze", "zawierać", "zawierac", "składniki", "skladniki",
        "skład", "sklad", "procent", "masa", "netto", "produkt", "bez", "jak",
        "zawartość", "zawartosc", "wartość", "wartosc", "odżywcza", "odzywcza",
        "tłuszcz", "tluszcz", "cukier", "sól", "sol", "białko", "bialko", "kcal",
        "kj", "itd", "itp", "np", "and", "with", "contains", "ingredients",
        "około", "okolo", "jest", "są", "sa", "się", "sie", "od", "po", "przez",
        "pod", "za", "tym", "ten", "ta", "to", "te", "ich", "jego", "jej",
        "nas", "was", "co", "czy", "tak", "spożyć", "spozyc", "przed", "najlepiej",
        "partia", "nr", "kod", "opakowanie", "przechowywać", "przechowywac",
        "miejsce", "chłodne", "suche", "informacja", "alergeny", "energia"
    )

    private val NOTABLE_INGREDIENTS = setOf(
        "mąka", "maka", "skrobia", "ryż", "ryz", "kukurydza", "kukurydziana",
        "owies", "owsiana", "pszenica", "pszenna", "żyto", "zyto", "żytnia",
        "jęczmień", "jeczmien", "jęczmienna", "orkisz", "orkiszowa", "proso",
        "jagła", "gryka", "gryczana", "soja", "sojowa", "mleko", "czekolada",
        "kakao", "orzechy", "orzeszki", "migdały", "migdaly", "kokos", "sezam",
        "ziemniaki", "ziemniaczana", "jabłko", "jablko", "truskawka", "truskawki",
        "cukier", "olej", "drożdże", "drozdze", "syrop", "błonnik", "blonnik",
        "masło", "maslo", "ser", "twaróg", "twarog", "makaron", "chleb", "bułka",
        "bulka", "wafel", "wafle", "ciastko", "ciastka", "płatki", "platki",
        "kaszka", "kasza", "kuskus", "herbata", "kawa", "napój", "napoj", "sok",
        "jogurt", "kefir", "maślanka", "szynka", "wędlina", "kurczak", "indyk",
        "ryba", "łosoś", "losos", "pomidor", "marchew", "cebula", "czosnek",
        "papryka", "ogórek", "ogorek", "oliwa", "ocet", "musztarda", "majonez",
        "sos", "przyprawa", "cynamon", "wanilia", "chia", "siemię", "siemie", "len",
        "nasiona", "pestki", "słonecznik", "slonecznik", "dynia"
    )

    /**
     * Wyciąga oczyszczone słowa kluczowe z tekstu.
     */
    fun extractKeywords(text: String): Set<String> {
        val normalized = text.lowercase()
            .replace(Regex("[^\\p{L}\\p{Nd}\\s]"), " ")

        return normalized.split(Regex("\\s+"))
            .map { it.trim() }
            .filter { token ->
                token.length >= 3 &&
                !STOP_WORDS.contains(token) &&
                !token.all { it.isDigit() }
            }
            .toSet()
    }

    /**
     * Wyszukuje podobne produkty na podstawie rozpoznanego tekstu (np. ze zdjęcia etykiety).
     */
    suspend fun findSimilarByText(
        context: Context,
        queryText: String,
        excludeBarcode: String? = null,
        maxResults: Int = 6
    ): List<SimilarProduct> {
        val queryKeywords = extractKeywords(queryText)
        if (queryKeywords.isEmpty()) {
            return emptyList()
        }

        return findSimilarByKeywords(
            context = context,
            queryKeywords = queryKeywords,
            excludeBarcode = excludeBarcode,
            maxResults = maxResults
        )
    }

    /**
     * Wyszukuje podobne produkty na podstawie istniejącego produktu (np. po zeskanowaniu kodu EAN).
     */
    suspend fun findSimilarByProduct(
        context: Context,
        product: Product,
        currentBarcode: String? = null,
        maxResults: Int = 6
    ): List<SimilarProduct> {
        val textToAnalyze = "${product.productName ?: ""} ${product.brands ?: ""} ${product.ingredientsText ?: ""}"
        val queryKeywords = extractKeywords(textToAnalyze)
        if (queryKeywords.isEmpty()) {
            return emptyList()
        }

        return findSimilarByKeywords(
            context = context,
            queryKeywords = queryKeywords,
            excludeBarcode = currentBarcode,
            maxResults = maxResults
        )
    }

    private suspend fun findSimilarByKeywords(
        context: Context,
        queryKeywords: Set<String>,
        excludeBarcode: String?,
        maxResults: Int
    ): List<SimilarProduct> {
        // 1. Zbierz kandydatów ze wszystkich źródeł (lokalna Room DB, zgłoszenia użytkownika, Firebase)
        val candidates = mutableMapOf<String, Product>()

        try {
            // A. Lokalna baza danych Room
            val db = AppDatabase.getInstance(context)
            val cachedEntities = db.productDao().getAllProducts()
            for (entity in cachedEntities) {
                if (entity.barcode != excludeBarcode) {
                    candidates[entity.barcode] = entity.toProduct()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Błąd odczytu z Room DB", e)
        }

        // B. Zgłoszenia użytkownika w pamięci
        try {
            val userSubs = UserSubmissionsCache.getAllSubmissionsWithBarcodes()
            for ((barcode, product) in userSubs) {
                if (barcode != excludeBarcode && !candidates.containsKey(barcode)) {
                    candidates[barcode] = product
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Błąd odczytu z UserSubmissionsCache", e)
        }

        // C. Firebase Firestore (produkty zweryfikowane)
        try {
            val firestoreProducts = FirebaseRepository.getAllProducts(limit = 60)
            for ((barcode, product) in firestoreProducts) {
                if (barcode != excludeBarcode && !candidates.containsKey(barcode)) {
                    candidates[barcode] = product
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Błąd odczytu z Firestore", e)
        }

        if (candidates.isEmpty()) {
            return emptyList()
        }

        // 2. Oblicz podobieństwo dla każdego kandydata
        val scoredList = mutableListOf<SimilarProduct>()

        for ((barcode, candidate) in candidates) {
            val candidateNameKeywords = extractKeywords(candidate.productName ?: "")
            val candidateIngredientsKeywords = extractKeywords(candidate.ingredientsText ?: "")
            val candidateAllKeywords = candidateNameKeywords + candidateIngredientsKeywords

            val matchedKeywords = queryKeywords.intersect(candidateAllKeywords)
            if (matchedKeywords.isEmpty()) continue

            // Punktacja:
            // - Dopasowanie w nazwie = 4 pkt
            // - Dopasowanie ze składnika wyróżniającego = 3 pkt
            // - Zwykłe dopasowanie słowa = 1 pkt
            var score = 0
            val highlightWords = mutableListOf<String>()

            for (kw in matchedKeywords) {
                val inName = candidateNameKeywords.contains(kw)
                val isNotable = NOTABLE_INGREDIENTS.contains(kw)

                if (inName) {
                    score += 4
                    highlightWords.add(kw)
                } else if (isNotable) {
                    score += 3
                    highlightWords.add(kw)
                } else {
                    score += 1
                }
            }

            if (score <= 0) continue

            val glutenStatus = AllergenChecker.checkGluten(candidate)

            // Powód dopasowania
            val reasonWords = (highlightWords + matchedKeywords).distinct().take(3)
            val matchReason = if (reasonWords.isNotEmpty()) {
                "Wspólne składniki: ${reasonWords.joinToString(", ")}"
            } else {
                "Podobny profil produktu"
            }

            scoredList.add(
                SimilarProduct(
                    barcode = barcode,
                    name = candidate.productName ?: "Produkt bez nazwy",
                    brand = candidate.brands ?: "",
                    imageUrl = candidate.effectiveImageUrl,
                    product = candidate,
                    glutenStatus = glutenStatus,
                    matchScore = score,
                    matchReason = matchReason
                )
            )
        }

        // 3. Posortuj malejąco po punktacji i weź top pozycje
        return scoredList
            .sortedByDescending { it.matchScore }
            .take(maxResults)
    }
}
