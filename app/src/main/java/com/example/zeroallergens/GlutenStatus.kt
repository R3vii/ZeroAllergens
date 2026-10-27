package com.example.zeroallergens

sealed class GlutenStatus {
    /** Produkt nie zawiera glutenu */
    object Safe : GlutenStatus()

    /** Produkt zawiera gluten – lista wykrytych źródeł */
    data class Dangerous(val foundGlutenSources: List<String>) : GlutenStatus()

    /** Produkt może zawierać gluten – lista potencjalnych źródeł / niepewnych składników */
    data class MayContain(val uncertainIngredients: List<String>) : GlutenStatus()

    /** Brak wystarczających danych, aby ocenić bezpieczeństwo */
    object Unknown : GlutenStatus()
}
