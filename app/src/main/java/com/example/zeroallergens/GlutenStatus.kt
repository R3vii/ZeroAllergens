package com.example.zeroallergens

sealed class GlutenStatus {
    /** Produkt nie zawiera wybranych alergenów */
    object Safe : GlutenStatus()

    /** Produkt zawiera wybrane alergeny – lista wykrytych źródeł oraz typów alergenów */
    data class Dangerous(
        val foundGlutenSources: List<String>,
        val detectedAllergens: List<AllergenType> = listOf(AllergenType.GLUTEN)
    ) : GlutenStatus()

    /** Produkt może zawierać alergeny – lista potencjalnych źródeł / śladowych ilości */
    data class MayContain(
        val uncertainIngredients: List<String>,
        val mayContainAllergens: List<AllergenType> = listOf(AllergenType.GLUTEN)
    ) : GlutenStatus()

    /** Brak wystarczających danych, aby ocenić bezpieczeństwo */
    object Unknown : GlutenStatus()
}
