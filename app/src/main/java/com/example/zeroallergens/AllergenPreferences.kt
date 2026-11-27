package com.example.zeroallergens

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Zarządza preferencjami wybranych alergenów użytkownika.
 * Zapisuje dane w SharedPreferences i udostępnia reaktywny StateFlow.
 * Domyślnie wybrany jest AllergenType.GLUTEN.
 */
object AllergenPreferences {
    private const val PREFS_NAME = "allergen_preferences"
    private const val KEY_SELECTED_ALLERGENS = "selected_allergens"

    private var prefs: SharedPreferences? = null

    private val _selectedAllergens = MutableStateFlow<Set<AllergenType>>(setOf(AllergenType.GLUTEN))
    val selectedAllergens: StateFlow<Set<AllergenType>> = _selectedAllergens.asStateFlow()

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp

        val savedNames = sp.getStringSet(KEY_SELECTED_ALLERGENS, null)
        val initial = if (savedNames != null) {
            val parsed = savedNames.mapNotNull { name ->
                try {
                    AllergenType.valueOf(name)
                } catch (e: Exception) {
                    null
                }
            }.toSet()
            if (parsed.isNotEmpty()) parsed else setOf(AllergenType.GLUTEN)
        } else {
            setOf(AllergenType.GLUTEN)
        }
        _selectedAllergens.value = initial
    }

    /**
     * Przełącza wybór danego alergenu.
     * @return true jeśli zmiana została zapisana, false jeśli użytkownik próbował odznaczyć ostatni aktywny alergen.
     */
    fun toggleAllergen(allergen: AllergenType): Boolean {
        val current = _selectedAllergens.value
        return if (current.contains(allergen)) {
            if (current.size <= 1) {
                // Zabezpieczenie: co najmniej jeden alergen musi być wybrany
                false
            } else {
                val updated = current - allergen
                save(updated)
                true
            }
        } else {
            val updated = current + allergen
            save(updated)
            true
        }
    }

    fun isSelected(allergen: AllergenType): Boolean {
        return _selectedAllergens.value.contains(allergen)
    }

    private fun save(allergens: Set<AllergenType>) {
        _selectedAllergens.value = allergens
        prefs?.edit()?.putStringSet(KEY_SELECTED_ALLERGENS, allergens.map { it.name }.toSet())?.apply()
    }
}
