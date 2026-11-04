package com.example.zeroallergens.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Encja Room reprezentująca lokalnie zbuforowany produkt.
 * Klucz główny to kod kreskowy EAN produktu.
 */
@Entity(tableName = "cached_products")
data class CachedProductEntity(
    @PrimaryKey
    val barcode: String,
    val name: String,
    val brand: String,
    val ingredients: String,
    val imageUrl: String?,
    /** true = produkt zawiera gluten wg Firebase, false = bezpieczny, null = brak wpisu (analiza składu) */
    val containsGluten: Boolean?,
    val isVerified: Boolean,
    /** Znacznik czasu zapisania do cache (ms od epoch) */
    val cachedAt: Long = System.currentTimeMillis()
)

