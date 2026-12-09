package com.example.zeroallergens

import android.content.Context
import com.example.zeroallergens.db.AppDatabase
import com.example.zeroallergens.db.FavoriteProductEntity
import com.example.zeroallergens.db.toFavoriteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FavoritesRepository(context: Context) {

    private val dao = AppDatabase.getInstance(context.applicationContext).favoriteProductDao()

    fun getAllFavorites(): Flow<List<FavoriteProductEntity>> = dao.getAllFavorites()

    fun isFavorite(ean: String): Flow<Boolean> {
        return if (ean.isBlank()) flowOf(false) else dao.isFavorite(ean)
    }

    suspend fun toggleFavorite(product: Product, fallbackEan: String?): Boolean {
        val ean = resolveEan(product, fallbackEan)
        return dao.toggleFavorite(product.toFavoriteEntity(ean))
    }

    suspend fun removeFavorite(ean: String) {
        if (ean.isNotBlank()) {
            dao.deleteByEan(ean)
        }
    }

    companion object {
        fun resolveEan(product: Product, fallbackEan: String?): String {
            return product.code?.takeIf { it.isNotBlank() }
                ?: fallbackEan?.takeIf { it.isNotBlank() }
                ?: (product.productName ?: product.product_name ?: "unknown").hashCode().toString()
        }
    }
}
