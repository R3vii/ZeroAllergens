package com.example.zeroallergens

object AllergenChecker {

    /**
     * Lista słów kluczowych wskazujących na obecność glutenu.
     * Obejmuje nazwy polskie i angielskie.
     */
    private val GLUTEN_KEYWORDS = listOf(
        "pszenica", "żyto", "jęczmień", "owies", "orkisz",
        "gluten", "słód",
        "wheat", "barley", "rye", "oats", "malt"
    )

    /**
     * Sprawdza status glutenu dla danego produktu.
     *
     * Priorytet decyzji:
     * 1. Flaga [Product.containsGluten] z bazy Firebase (jeśli dostępna).
     * 2. Analiza tekstu składu [Product.ingredientsText].
     * 3. Gdy brak składu → [GlutenStatus.Unknown].
     *
     * @param product produkt do sprawdzenia
     * @return [GlutenStatus.Safe], [GlutenStatus.Dangerous] lub [GlutenStatus.Unknown]
     */
    fun checkGluten(product: Product): GlutenStatus {
        // --- 1. Flaga z Firebase ---
        product.containsGluten?.let { firebaseFlag ->
            return if (firebaseFlag) {
                GlutenStatus.Dangerous(listOf("Wpis w bazie Firebase"))
            } else {
                GlutenStatus.Safe
            }
        }

        // --- 2. Analiza tekstu składu ---
        val ingredients = product.ingredientsText?.takeIf { it.isNotBlank() }
            ?: return GlutenStatus.Unknown

        val foundKeywords = GLUTEN_KEYWORDS.filter { keyword ->
            ingredients.contains(keyword, ignoreCase = true)
        }

        return if (foundKeywords.isNotEmpty()) {
            GlutenStatus.Dangerous(foundKeywords)
        } else {
            GlutenStatus.Safe
        }
    }
}
