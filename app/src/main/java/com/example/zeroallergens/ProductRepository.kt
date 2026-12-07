package com.example.zeroallergens

import android.content.Context
import android.util.Log
import com.example.zeroallergens.db.CachedProductEntity
import com.example.zeroallergens.db.ProductDao
import com.example.zeroallergens.db.toCachedEntity
import com.example.zeroallergens.db.toProduct

/**
 * Wewnętrzny wynik repozytorium — bogatsza semantyka niż prosty Product?.
 */
sealed interface FetchResult {
    /** Produkt znaleziony (z cache lub sieci). */
    data class Found(val product: Product, val source: String) : FetchResult

    /** Produkt nie istnieje w żadnej bazie, urządzenie jest ONLINE. */
    data class NotFound(val barcode: String) : FetchResult

    /** Urządzenie OFFLINE i brak produktu w cache (lub cache pusty). */
    data class Offline(val barcode: String) : FetchResult

    /** Nieoczekiwany błąd — sieć niedostępna lub wyjątek. */
    data class NetworkError(val message: String) : FetchResult
}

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
 * 4. Brak w cache + offline → FetchResult.Offline
 */
class ProductRepository(
    private val productDao: ProductDao,
    private val context: Context
) {

    companion object {
        /**
         * Czas ważności cache: 24 godziny.
         * Po tym czasie produkt jest ponownie pobierany z sieci (jeśli dostępna),
         * aby odebrać ewentualne zmiany danych (edycja przez admina, nowe informacje).
         */
        const val CACHE_TTL_MS = 24 * 60 * 60 * 1000L // 24h
        const val MAX_CACHED_PRODUCTS = 250

        private const val TAG = "ProductRepository"
    }

    suspend fun getProduct(barcode: String): FetchResult {

        // 1. Zgłoszenia użytkownika (oczekujące na moderację) — zawsze aktualne
        val localSubmission = UserSubmissionsCache.getSubmission(barcode)
        if (localSubmission != null) {
            return FetchResult.Found(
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
            return FetchResult.Found(
                product = cached!!.toProduct(),
                source = "Lokalny cache"
            )
        }

        // 2b / 3. Cache przeterminowany lub brak → najpierw sprawdź dostępność sieci
        val isOnline = context.isNetworkAvailable()

        if (!isOnline) {
            // Urządzenie offline
            return if (cached != null) {
                // Mamy przestarzały cache — użyj go z adnotacją
                Log.d(TAG, "Offline, używam przestarzałego cache (${formatAge(cacheAge)}): $barcode")
                FetchResult.Found(
                    product = cached.toProduct(),
                    source = "Lokalny cache (offline · dane sprzed ${formatAge(cacheAge)})"
                )
            } else {
                // Brak cache i brak sieci — nie można pobrać produktu
                Log.w(TAG, "Offline i brak cache dla: $barcode")
                FetchResult.Offline(barcode)
            }
        }

        // Online → pobierz z sieci
        return try {
            val networkResult = fetchFromNetwork(barcode)

            if (networkResult != null) {
                // Produkt znaleziony w sieci → zaktualizuj cache i zwróć
                saveToCache(barcode, networkResult.product)
                networkResult
            } else if (isCacheStale) {
                // Sieć nie zna produktu, ale mamy przestarzały cache — użyj go
                Log.d(TAG, "Brak w sieci, używam przestarzałego cache: $barcode")
                FetchResult.Found(
                    product = cached!!.toProduct(),
                    source = "Lokalny cache (dane sprzed ${formatAge(cacheAge)})"
                )
            } else {
                // Online, ale produkt nie istnieje w żadnej bazie
                Log.d(TAG, "Produkt nie znaleziony online: $barcode")
                FetchResult.NotFound(barcode)
            }

        } catch (e: java.net.UnknownHostException) {
            handleNetworkException(barcode, cached, cacheAge, e)
        } catch (e: java.net.SocketTimeoutException) {
            handleNetworkException(barcode, cached, cacheAge, e)
        } catch (e: retrofit2.HttpException) {
            handleNetworkException(barcode, cached, cacheAge, e)
        } catch (e: Exception) {
            Log.e(TAG, "Nieznany błąd pobierania: $barcode", e)
            if (isCacheStale) {
                FetchResult.Found(
                    product = cached!!.toProduct(),
                    source = "Lokalny cache (dane sprzed ${formatAge(cacheAge)})"
                )
            } else {
                FetchResult.NetworkError("Wystąpił błąd podczas pobierania danych produktu.")
            }
        }
    }

    /**
     * Pobiera produkt z Firebase (priorytet) lub Open Food Facts (fallback).
     * Zwraca null jeśli produkt nie istnieje w żadnym źródle sieciowym.
     */
    private suspend fun fetchFromNetwork(barcode: String): FetchResult.Found? {
        // Firebase — produkty zweryfikowane przez administratora
        val firebaseProduct = FirebaseRepository.getProduct(barcode)
        if (firebaseProduct != null) {
            Log.d(TAG, "Pobrano z Firebase: $barcode")
            return FetchResult.Found(product = firebaseProduct, source = "Firebase")
        }

        // Open Food Facts API — publiczna baza produktów
        val response = RetrofitInstance.api.getProduct(barcode)
        if (response.status == 1 && response.product != null) {
            val resolvedProduct = resolveImageUrl(response.product)
            Log.d(TAG, "Pobrano z Open Food Facts: $barcode")
            return FetchResult.Found(product = resolvedProduct, source = "Open Food Facts")
        }

        return null
    }

    /**
     * Obsługuje wyjątki sieciowe:
     * - Jeśli jest cache (przestarzały) → użyj go
     * - Jeśli brak cache → FetchResult.Offline
     */
    private fun handleNetworkException(
        barcode: String,
        cached: CachedProductEntity?,
        cacheAge: Long,
        e: Exception
    ): FetchResult {
        Log.w(TAG, "Błąd sieciowy dla $barcode: ${e.javaClass.simpleName}")
        return if (cached != null) {
            FetchResult.Found(
                product = cached.toProduct(),
                source = "Lokalny cache (offline · dane sprzed ${formatAge(cacheAge)})"
            )
        } else {
            FetchResult.Offline(barcode)
        }
    }

    /** Zapisuje produkt do lokalnego cache Room i przycina najstarsze wpisy ponad limit. */
    private suspend fun saveToCache(barcode: String, product: Product) {
        try {
            productDao.insertProduct(product.toCachedEntity(barcode))
            productDao.trimOldProducts(MAX_CACHED_PRODUCTS)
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

    /**
     * Wyszukuje produkty po nazwie / marce:
     * - Baza lokalna Room
     * - Zgłoszenia użytkownika
     * - Firebase Firestore (jeśli online)
     * - Open Food Facts Search API (jeśli online)
     * Zwraca połączone, unikalne wyniki.
     */
    suspend fun searchProductsByName(query: String): List<Product> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()

        val resultsMap = mutableMapOf<String, Product>()

        // 1. Przeszukaj lokalną bazę Room
        try {
            val roomResults = productDao.searchProductsByName(trimmed)
            for (entity in roomResults) {
                val prod = entity.toProduct()
                val key = entity.barcode.ifBlank { prod.productName ?: "" }
                if (key.isNotBlank()) {
                    resultsMap[key] = prod
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Błąd wyszukiwania w Room DB dla '$trimmed'", e)
        }

        // 2. Przeszukaj zgłoszenia użytkownika
        try {
            val userSubmissions = UserSubmissionsCache.getAllSubmissionsWithBarcodes()
            for ((barcode, prod) in userSubmissions) {
                val matchesName = prod.productName?.contains(trimmed, ignoreCase = true) == true
                val matchesBrand = prod.brands?.contains(trimmed, ignoreCase = true) == true
                if (matchesName || matchesBrand) {
                    val key = barcode.ifBlank { prod.productName ?: "" }
                    if (key.isNotBlank() && !resultsMap.containsKey(key)) {
                        resultsMap[key] = prod.copy(code = barcode)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Błąd wyszukiwania w UserSubmissionsCache", e)
        }

        // 3. Jeśli urządzenie jest online, przeszukaj Firestore oraz Open Food Facts API
        if (context.isNetworkAvailable()) {
            // A. Firestore
            try {
                val firestoreProducts = FirebaseRepository.getAllProducts(limit = 80)
                for ((barcode, prod) in firestoreProducts) {
                    val matchesName = prod.productName?.contains(trimmed, ignoreCase = true) == true
                    val matchesBrand = prod.brands?.contains(trimmed, ignoreCase = true) == true
                    if (matchesName || matchesBrand) {
                        val key = barcode.ifBlank { prod.productName ?: "" }
                        if (key.isNotBlank() && !resultsMap.containsKey(key)) {
                            val resolved = resolveImageUrl(prod.copy(code = barcode))
                            resultsMap[key] = resolved
                            saveToCache(barcode, resolved)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Błąd wyszukiwania w Firestore dla '$trimmed'", e)
            }

            // B. Open Food Facts Search API
            try {
                val offResponse = RetrofitInstance.api.searchProducts(trimmed)
                val offProducts = offResponse.products ?: emptyList()
                for (offProd in offProducts) {
                    val barcode = offProd.code.orEmpty()
                    val key = barcode.ifBlank { offProd.productName ?: "" }
                    if (key.isNotBlank() && !resultsMap.containsKey(key)) {
                        val resolved = resolveImageUrl(offProd)
                        resultsMap[key] = resolved
                        if (barcode.isNotBlank()) {
                            saveToCache(barcode, resolved)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Błąd wyszukiwania w Open Food Facts dla '$trimmed'", e)
            }
        }

        return resultsMap.values.toList().ifEmpty {
            // Fallback: wyszukaj po najdłuższym pojedynczym słowie z zapytania
            val longestWord = trimmed.split(Regex("\\s+"))
                .filter { it.length >= 3 }
                .maxByOrNull { it.length }
            if (longestWord != null && longestWord != trimmed) {
                Log.d(TAG, "Fallback: wyszukiwanie po słowie '$longestWord' zamiast '$trimmed'")
                searchProductsByName(longestWord)
            } else {
                emptyList()
            }
        }
    }
}
