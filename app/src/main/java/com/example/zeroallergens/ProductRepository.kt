package com.example.zeroallergens

import android.util.Log
import com.example.zeroallergens.db.CachedProductEntity
import com.example.zeroallergens.db.ProductDao
import com.example.zeroallergens.db.toCachedEntity
import com.example.zeroallergens.db.toProduct

data class ProductResult(
    val product: Product?,
    val source: String? = null,
    val errorMessage: String? = null
)

/**
 * Repozytorium produktów z logiką Offline-First + odświeżaniem cache (TTL).
 *
 * Priorytety i strategia cache:
 *
 * 1. Zgłoszenia użytkownika (UserSubmissionsCache) — zawsze najwyższy priorytet
 * 2. Lokalny cache Room:
 *    a) Świeży (< CACHE_TTL_MS) → zwracamy natychmiast bez zapytania sieciowego
 *    b) Przeterminowany (≥ CACHE_TTL_MS):
 *       - Jeśli internet dostępny → pobieramy z sieci, aktualizujemy cache, zwracamy świeże dane
 *       - Jeśli offline → zwracamy przestarzały cache z adnotacją "dane mogą być nieaktualne"
 * 3. Brak w cache + internet → Firebase → Open Food Facts → zapisz do cache
 * 4. Brak w cache + offline → czytelny komunikat błędu po polsku
 */
class ProductRepository(private val productDao: ProductDao) {

    companion object {
        /**
         * Czas ważności cache: 24 godziny.
         * Po tym czasie produkt jest ponownie pobierany z sieci (jeśli dostępna),
         * aby odebrać ewentualne zmiany danych (edycja przez admina, nowe informacje).
         */
        private const val CACHE_TTL_MS = 24 * 60 * 60 * 1000L // 24h

        private const val TAG = "ProductRepository"
    }

    suspend fun getProduct(barcode: String): ProductResult {

        // 1. Zgłoszenia użytkownika (oczekujące na moderację) — zawsze aktualne
        val localSubmission = UserSubmissionsCache.getSubmission(barcode)
        if (localSubmission != null) {
            return ProductResult(
                product = localSubmission,
                source = "Twoje zgłoszenie (Oczekujące)"
            )
        }

        // 2. Sprawdź lokalny cache Room
        val cached = productDao.getProductByBarcode(barcode)
        val cacheAge = cached?.let { System.currentTimeMillis() - it.cachedAt } ?: Long.MAX_VALUE
        val isCacheFresh = cacheAge < CACHE_TTL_MS
        val isCacheStale = cached != null && !isCacheFresh

        if (cached != null) {
            Log.d(TAG, "Cache hit: $barcode | wiek: ${cacheAge / 1000 / 60} min | świeży: $isCacheFresh")
        }

        // 2a. Cache świeży → zwróć natychmiast, bez zapytania sieciowego
        if (isCacheFresh) {
            return ProductResult(
                product = cached!!.toProduct(),
                source = "Lokalny cache"
            )
        }

        // 2b / 3. Cache przeterminowany lub brak → spróbuj pobrać z sieci
        return try {
            val freshResult = fetchFromNetwork(barcode)

            if (freshResult != null) {
                // Zapisz/zaktualizuj cache świeżymi danymi z sieci
                saveToCache(barcode, freshResult.product!!)
                freshResult
            } else if (isCacheStale) {
                // Sieć nie zwróciła produktu, ale mamy przestarzały cache — użyj go
                Log.d(TAG, "Brak w sieci, używam przestarzałego cache: $barcode")
                ProductResult(
                    product = cached!!.toProduct(),
                    source = "Lokalny cache (dane sprzed ${formatAge(cacheAge)})"
                )
            } else {
                ProductResult(product = null, source = null)
            }

        } catch (e: java.net.UnknownHostException) {
            handleOffline(barcode, cached, cacheAge)
        } catch (e: java.net.SocketTimeoutException) {
            handleOffline(barcode, cached, cacheAge)
        } catch (e: retrofit2.HttpException) {
            handleOffline(barcode, cached, cacheAge)
        } catch (e: Exception) {
            Log.e(TAG, "Nieznany błąd pobierania: $barcode", e)
            // Fallback do cache jeśli dostępny
            if (isCacheStale) {
                ProductResult(
                    product = cached!!.toProduct(),
                    source = "Lokalny cache (dane sprzed ${formatAge(cacheAge)})"
                )
            } else {
                ProductResult(product = null, source = null)
            }
        }
    }

    /**
     * Pobiera produkt z Firebase (priorytet) lub Open Food Facts (fallback).
     * Zwraca null jeśli produkt nie istnieje w żadnym źródle sieciowym.
     */
    private suspend fun fetchFromNetwork(barcode: String): ProductResult? {
        // 3. Firebase — produkty zweryfikowane przez administratora
        val firebaseProduct = FirebaseRepository.getProduct(barcode)
        if (firebaseProduct != null) {
            Log.d(TAG, "Pobrano z Firebase: $barcode")
            return ProductResult(product = firebaseProduct, source = "Firebase")
        }

        // 4. Open Food Facts API — publiczna baza produktów
        val response = RetrofitInstance.api.getProduct(barcode)
        if (response.status == 1 && response.product != null) {
            val resolvedProduct = resolveImageUrl(response.product)
            Log.d(TAG, "Pobrano z Open Food Facts: $barcode")
            return ProductResult(product = resolvedProduct, source = "Open Food Facts")
        }

        return null
    }

    /**
     * Obsługuje scenariusz offline:
     * - Jeśli jest cache (świeży lub przestarzały) → użyj go z odpowiednią adnotacją
     * - Jeśli brak cache → zwróć czytelny komunikat błędu
     */
    private fun handleOffline(
        barcode: String,
        cached: CachedProductEntity?,
        cacheAge: Long
    ): ProductResult {
        return if (cached != null) {
            Log.d(TAG, "Offline, używam cache (wiek: ${formatAge(cacheAge)}): $barcode")
            ProductResult(
                product = cached.toProduct(),
                source = "Lokalny cache (offline · dane sprzed ${formatAge(cacheAge)})"
            )
        } else {
            Log.w(TAG, "Offline i brak cache dla: $barcode")
            ProductResult(
                product = null,
                source = "offline",
                errorMessage = "Brak połączenia z siecią. Zeskanuj ten produkt ponownie po połączeniu z internetem."
            )
        }
    }

    /** Zapisuje produkt do lokalnego cache Room. Błędy są tylko logowane. */
    private suspend fun saveToCache(barcode: String, product: Product) {
        try {
            productDao.insertProduct(product.toCachedEntity(barcode))
            Log.d(TAG, "Cache zaktualizowany: $barcode")
        } catch (e: Exception) {
            Log.e(TAG, "Błąd zapisu do cache: $barcode", e)
        }
    }

    /** Uzupełnia imageUrl z imageFrontUrl jeśli główne pole jest puste. */
    private fun resolveImageUrl(product: Product): Product {
        return if (product.imageUrl.isNullOrBlank() && !product.imageFrontUrl.isNullOrBlank()) {
            product.copy(imageUrl = product.imageFrontUrl)
        } else {
            product
        }
    }

    /** Formatuje wiek cache w czytelny sposób (minuty / godziny / dni). */
    private fun formatAge(ageMs: Long): String {
        val minutes = ageMs / 1000 / 60
        return when {
            minutes < 60   -> "$minutes min"
            minutes < 1440 -> "${minutes / 60} godz."
            else           -> "${minutes / 1440} dni"
        }
    }
}
