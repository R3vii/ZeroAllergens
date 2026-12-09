package com.example.zeroallergens.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Encja Room przechowująca ulubione produkty użytkownika lokalnie na urządzeniu (działa również offline).
 */
@Entity(tableName = "favorite_products")
data class FavoriteProductEntity(
    @PrimaryKey
    val ean: String,
    val name: String,
    val brand: String,
    val imageUrl: String?,
    val ingredients: String,
    val containsGluten: Boolean?,
    val isVerified: Boolean = false,
    val addedAt: Long = System.currentTimeMillis()
)
