package com.example.zeroallergens.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteProductEntity)

    @Query("DELETE FROM favorite_products WHERE ean = :ean")
    suspend fun deleteByEan(ean: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_products WHERE ean = :ean)")
    fun isFavorite(ean: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_products WHERE ean = :ean)")
    suspend fun isFavoriteOnce(ean: String): Boolean

    @Query("SELECT * FROM favorite_products ORDER BY addedAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteProductEntity>>

    @Transaction
    suspend fun toggleFavorite(favorite: FavoriteProductEntity): Boolean {
        return if (isFavoriteOnce(favorite.ean)) {
            deleteByEan(favorite.ean)
            false
        } else {
            insertFavorite(favorite)
            true
        }
    }
}
