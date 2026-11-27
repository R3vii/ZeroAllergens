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
     * Zwraca wszystkie zbuforowane produkty z lokalnej bazy Room.
     */
    @Query("SELECT * FROM cached_products")
    suspend fun getAllProducts(): List<CachedProductEntity>

    /**
<<<<<<< HEAD
     * Wyszukuje produkty po nazwie lub marce.
     */
    @Query("SELECT * FROM cached_products WHERE name LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%'")
    suspend fun searchProductsByName(query: String): List<CachedProductEntity>

    /**
=======
>>>>>>> ebf129a (USUWANIE: Usunięcie funkcji znalezienia produktu po zdjęciu (przyczyna: Optymalizacja projektu))
     * Zapisuje (lub nadpisuje) produkt w lokalnym cache.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: CachedProductEntity)
}

