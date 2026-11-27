package com.example.zeroallergens

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.concurrent.ConcurrentHashMap

/**
 * Pamięć lokalna przechowująca produkty zgłoszone przez użytkownika na tym urządzeniu.
 * Zapewnia natychmiastowy dostęp w pamięci podręcznej oraz trwałość w SharedPreferences.
 */
object UserSubmissionsCache {
    private const val PREFS_NAME = "zero_allergens_user_submissions"
    private const val KEY_SUBMISSIONS = "submissions_map"

    private val gson = Gson()
    private var prefs: SharedPreferences? = null
    private val memoryCache = ConcurrentHashMap<String, Product>()

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            loadFromPrefs()
        }
    }

    private fun loadFromPrefs() {
        try {
            val json = prefs?.getString(KEY_SUBMISSIONS, null) ?: return
            val type = object : TypeToken<Map<String, Product>>() {}.type
            val map: Map<String, Product> = gson.fromJson(json, type) ?: return
            memoryCache.putAll(map)
        } catch (_: Exception) {
            // Ignorujemy błędy odczytu pamięci podręcznej
        }
    }

    private fun saveToPrefs() {
        try {
            val json = gson.toJson(memoryCache)
            prefs?.edit()?.putString(KEY_SUBMISSIONS, json)?.apply()
        } catch (_: Exception) {
            // Ignorujemy ewentualne błędy zapisu
        }
    }

    /**
     * Zapisuje produkt zgłoszony przez użytkownika w pamięci lokalnej.
     */
    fun saveSubmission(barcode: String, product: Product) {
        memoryCache[barcode] = product
        saveToPrefs()
    }

    /**
     * Zwraca produkt ze zgłoszeń użytkownika dla danego kodu kreskowego lub null.
     */
    fun getSubmission(barcode: String): Product? {
        return memoryCache[barcode]
    }

    /**
     * Zwraca listę wszystkich lokalnych zgłoszeń użytkownika.
     */
    fun getAllSubmissions(): List<Product> {
        return memoryCache.values.toList()
    }

    /**
     * Zwraca mapę wszystkich lokalnych zgłoszeń użytkownika wraz z ich kodami EAN.
     */
    fun getAllSubmissionsWithBarcodes(): Map<String, Product> {
        return memoryCache.toMap()
    }
}
