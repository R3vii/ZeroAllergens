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
     * Zwraca wszystkie zbuforowane produkty z lokalnej bazy Room (od najnowszych).
     */
    @Query("SELECT * FROM cached_products ORDER BY cachedAt DESC")
    suspend fun getAllProducts(): List<CachedProductEntity>

    /**
     * Wyszukuje produkty po nazwie lub marce.
     */
    @Query("SELECT * FROM cached_products WHERE name LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%'")
    suspend fun searchProductsByName(query: String): List<CachedProductEntity>

    /**
     * Zapisuje (lub nadpisuje) produkt w lokalnym cache.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: CachedProductEntity)

    /**
     * Ogranicza liczbę produktów w lokalnym cache Room do maksymalnie [maxCount] najnowszych wpisów,
     * usuwając najstarsze rekordy, aby baza nie rosła bez końca.
     */
    @Query("DELETE FROM cached_products WHERE barcode NOT IN (SELECT barcode FROM cached_products ORDER BY cachedAt DESC LIMIT :maxCount)")
    suspend fun trimOldProducts(maxCount: Int = 250)
}
