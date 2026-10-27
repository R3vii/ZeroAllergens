package com.example.zeroallergens

object AllergenChecker {

    /**
     * Mapuje słowo kluczowe glutenu na czytelne wyjaśnienie dla użytkownika.
     */
    val GLUTEN_EXPLANATIONS: Map<String, String> = mapOf(
        "pszenica"  to "Pszenica jest zbożem glutenowym. Osoby z celiakią i nietolerancją glutenu powinny jej unikać.",
        "żyto"      to "Żyto zawiera gluten. Produkty żytnie mogą powodować reakcje u osób z celiakią.",
        "jęczmień"  to "Jęczmień jest zbożem glutenowym. Osoby z celiakią i nietolerancją powinny go unikać.",
        "owies"     to "Owies może zawierać gluten (zanieczyszczenie krzyżowe). Bezpieczne są tylko owsy certyfikowane jako bezglutenowe.",
        "orkisz"    to "Orkisz (spelta) to stara odmiana pszenicy — zawiera gluten i jest niebezpieczny dla osób z celiakią.",
        "gluten"    to "Produkt bezpośrednio zawiera gluten lub jego pochodne.",
        "słód"      to "Słód jest zazwyczaj produkowany z jęczmienia — zboża glutenowego.",
        "wheat"     to "Wheat (pszenica) jest zbożem glutenowym niebezpiecznym dla osób z celiakią.",
        "barley"    to "Barley (jęczmień) zawiera gluten i jest przeciwwskazany przy celiakii.",
        "rye"       to "Rye (żyto) zawiera gluten — osoby nietolerujące glutenu powinny go unikać.",
        "oats"      to "Oats (owies) może zawierać gluten przez zanieczyszczenie krzyżowe podczas przetwarzania.",
        "malt"      to "Malt (słód) pochodzi zazwyczaj z glutenowego jęczmienia."
    )

    /**
     * Lista słów kluczowych wskazujących na obecność glutenu.
     */
    private val GLUTEN_KEYWORDS = GLUTEN_EXPLANATIONS.keys.toList()

    /**
     * Sprawdza, czy dany tekst składnika zawiera słowo kluczowe glutenu.
     *
     * @return Pasujące słowo kluczowe lub null jeśli składnik jest bezpieczny.
     */
    fun findGlutenKeyword(ingredientName: String): String? =
        GLUTEN_KEYWORDS.firstOrNull { keyword ->
            ingredientName.contains(keyword, ignoreCase = true)
        }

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
