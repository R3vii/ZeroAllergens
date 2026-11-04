package com.example.zeroallergens.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ProductDao {

    /**
     * Zwraca zbuforowany produkt po kodzie kreskowym lub null, jeśli nie ma go w cache.
     */
    @Query("SELECT * FROM cached_products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): CachedProductEntity?

    /**
     * Zapisuje (lub nadpisuje) produkt w lokalnym cache.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: CachedProductEntity)
}

