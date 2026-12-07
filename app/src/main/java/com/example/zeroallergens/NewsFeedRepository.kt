package com.example.zeroallergens

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CacheControl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

data class RelatedProductItem(
    val ean: String = "",
    val name: String = "",
    val brand: String = ""
)

data class NewsArticle(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val summary: String = "",
    val content: String = "",
    val imageUrl: String = "",
    val publishedAt: String = "",
    val relatedProducts: List<RelatedProductItem> = emptyList()
)

data class FeedLoadResult(
    val articles: List<NewsArticle>,
    val isFromCache: Boolean,
    val isOffline: Boolean,
    val lastFetchedAt: Long
)

private data class CachedFeedWrapper(
    val lastFetchedAt: Long = 0L,
    val articles: List<NewsArticle> = emptyList()
)

class NewsFeedRepository(private val context: Context) {

    companion object {
        const val FEED_URL = "https://r3vii.github.io/zeroallergens-feed/feed.json"
        private const val CACHE_FILE_NAME = "news_feed_cache.json"
        private const val CACHE_TTL_MS = 15L * 60L * 1000L // 15 minut
        private const val TAG = "NewsFeedRepository"
    }

    private val gson = Gson()
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val cacheFile: File
        get() = File(context.cacheDir, CACHE_FILE_NAME)

    /**
     * Zwraca natychmiast zapisane wpisy z lokalnego cache (lub dane fallback, jeśli cache jest pusty).
     */
    suspend fun getCachedOrFallbackArticles(): List<NewsArticle> = withContext(Dispatchers.IO) {
        val cached = readCache()
        if (cached != null && cached.articles.isNotEmpty()) {
            cached.articles
        } else {
            FALLBACK_ARTICLES
        }
    }

    /**
     * Pobiera wpisy z uwzględnieniem 15-minutowego cache lub wymusza pobranie z sieci (forceRefresh = true).
     * W razie braku internetu lub błędu sieciowego nie nadpisuje istniejącego cache pustą listą.
     */
    suspend fun loadArticles(forceRefresh: Boolean = false): FeedLoadResult = withContext(Dispatchers.IO) {
        val cached = readCache()
        val now = System.currentTimeMillis()
        val isOnline = context.isNetworkAvailable()

        val hasValidCache = cached != null && cached.articles.isNotEmpty()
        val isCacheFresh = hasValidCache && (now - cached!!.lastFetchedAt) < CACHE_TTL_MS

        if (!forceRefresh && isCacheFresh) {
            return@withContext FeedLoadResult(
                articles = cached!!.articles,
                isFromCache = true,
                isOffline = !isOnline,
                lastFetchedAt = cached.lastFetchedAt
            )
        }

        if (!isOnline) {
            return@withContext FeedLoadResult(
                articles = if (hasValidCache) cached!!.articles else FALLBACK_ARTICLES,
                isFromCache = hasValidCache,
                isOffline = true,
                lastFetchedAt = cached?.lastFetchedAt ?: 0L
            )
        }

        // Próba pobrania świeżego feed.json po HTTPS
        val fetched = fetchFromNetwork(forceRefresh = forceRefresh)
        if (fetched != null && fetched.isNotEmpty()) {
            saveCache(CachedFeedWrapper(lastFetchedAt = now, articles = fetched))
            return@withContext FeedLoadResult(
                articles = fetched,
                isFromCache = false,
                isOffline = false,
                lastFetchedAt = now
            )
        }

        // Błąd sieci lub plik jeszcze niedostępny -> zachowaj istniejący cache lub pokaż fallback
        return@withContext FeedLoadResult(
            articles = if (hasValidCache) cached!!.articles else FALLBACK_ARTICLES,
            isFromCache = hasValidCache,
            isOffline = false,
            lastFetchedAt = cached?.lastFetchedAt ?: 0L
        )
    }

    private fun fetchFromNetwork(forceRefresh: Boolean): List<NewsArticle>? {
        return try {
            val requestBuilder = Request.Builder().url(FEED_URL)
            if (forceRefresh) {
                requestBuilder
                    .header("Cache-Control", "no-cache")
                    .cacheControl(CacheControl.FORCE_NETWORK)
            }

            httpClient.newCall(requestBuilder.build()).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "Nieudane pobieranie feed.json: HTTP ${response.code}")
                    return null
                }
                val body = response.body?.string() ?: return null
                parseArticlesJson(body)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Błąd podczas pobierania feed.json", e)
            null
        }
    }

    private fun parseArticlesJson(json: String): List<NewsArticle>? {
        return try {
            val trimmed = json.trim()
            if (trimmed.isEmpty()) return null

            val listType = object : TypeToken<List<NewsArticle>>() {}.type
            val element = JsonParser.parseString(trimmed)
            when {
                element.isJsonArray -> gson.fromJson<List<NewsArticle>>(element, listType)
                element.isJsonObject && element.asJsonObject.has("articles") -> {
                    gson.fromJson<List<NewsArticle>>(element.asJsonObject.get("articles"), listType)
                }
                else -> null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Błąd parsowania JSON z feed.json", e)
            null
        }
    }

    private fun readCache(): CachedFeedWrapper? {
        return try {
            if (!cacheFile.exists()) return null
            val content = cacheFile.readText()
            if (content.isBlank()) return null
            gson.fromJson(content, CachedFeedWrapper::class.java)
        } catch (e: Exception) {
            Log.e(TAG, "Błąd odczytu cache aktualności", e)
            null
        }
    }

    private fun saveCache(wrapper: CachedFeedWrapper) {
        try {
            cacheFile.writeText(gson.toJson(wrapper))
        } catch (e: Exception) {
            Log.e(TAG, "Błąd zapisu cache aktualności", e)
        }
    }

    private val FALLBACK_ARTICLES = listOf(
        NewsArticle(
            id = "poradnik-etykiety-gluten",
            title = "Jak czytać etykiety produktów bezglutenowych w 2026 roku?",
            category = "Poradnik zakupowy",
            summary = "Poznaj najważniejsze oznaczenia alergenów na opakowaniach oraz ukryte źródła glutenu i laktozy, na które warto uważać podczas codziennych zakupów.",
            content = "Czytanie etykiet to podstawa bezpiecznych zakupów przy celiakii i alergiach pokarmowych.\n\n" +
                "1. Zwracaj uwagę na pogrubione składniki – zgodnie z prawem UE najczęstsze alergeny (pszenica, żyto, jęczmień, owies, mleko, orzechy, soja, jaja, sezam) muszą być wyróżnione w składzie.\n\n" +
                "2. Uważaj na klauzulę „Może zawierać śladowe ilości...” – oznacza ona ryzyko zanieczyszczenia krzyżowego na linii produkcyjnej.\n\n" +
                "3. Szukaj certyfikowanego znaku Przekreślonego Kłosa oraz korzystaj ze skanera ZeroAllergens, aby błyskawicznie zweryfikować produkt przed włożeniem go do koszyka.",
            imageUrl = "https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=900&q=80",
            publishedAt = "07.12.2026",
            relatedProducts = listOf(
                RelatedProductItem(
                    ean = "5900020001238",
                    name = "Płatki kukurydziane Corn Flakes",
                    brand = "Nestlé"
                ),
                RelatedProductItem(
                    ean = "5900820000103",
                    name = "Napój owsiany Barista",
                    brand = "Oatly"
                )
            )
        ),
        NewsArticle(
            id = "ostrzezenie-ukryty-gluten-sosy",
            title = "Uwaga na ukryty gluten w gotowych sosach i przyprawach",
            category = "Ostrzeżenia",
            summary = "Mieszanki przypraw, sosy sojowe i buliony bardzo często zawierają mąkę pszenną lub ekstrakt słodu jęczmiennego jako zagęstnik.",
            content = "Wiele produktów, które z pozoru nie kojarzą się ze zbożami, może zawierać gluten.\n\n" +
                "Szczególną ostrożność należy zachować przy zakupie:\n" +
                "• klasycznych sosów sojowych (tradycyjnie warzonych z pszenicą),\n" +
                "• gotowych sosów sałatkowych i musztard smakowych,\n" +
                "• mieszanek przypraw typu gyros, grill czy fix,\n" +
                "• wędlin i parówek z dodatkiem błonnika pszennego.\n\n" +
                "Zawsze skanuj kod kreskowy produktu w zakładce Skaner, aby natychmiast sprawdzić analizę składu pod kątem Twoich wybranych alergenów.",
            imageUrl = "https://images.unsplash.com/photo-1596040033229-a9821ebd058d?auto=format&fit=crop&w=900&q=80",
            publishedAt = "05.12.2026",
            relatedProducts = listOf(
                RelatedProductItem(
                    ean = "8712100462856",
                    name = "Sos sojowy klasyczny",
                    brand = "Kikkoman"
                )
            )
        ),
        NewsArticle(
            id = "nowosci-wieloskładnikowy-filtr-alergenow",
            title = "Nowość w ZeroAllergens: własne profile alergenów i tryb offline",
            category = "Nowości",
            summary = "Teraz możesz wybrać dokładnie te alergeny, których unikasz – od glutenu i laktozy po orzechy, soję, jaja i sezam.",
            content = "W najnowszej aktualizacji ZeroAllergens rozszerzyliśmy silnik analizy składu o pełne wsparcie dla wielu alergenów jednocześnie.\n\n" +
                "W zakładce Ustawienia → Moje alergeny możesz zaznaczyć dowolną kombinację składników:\n" +
                "• Gluten\n" +
                "• Laktoza i mleko\n" +
                "• Orzechy i arachidy\n" +
                "• Soja\n" +
                "• Jaja\n" +
                "• Sezam\n\n" +
                "Dodatkowo dzięki lokalnej bazie Room zeskanowane wcześniej produkty oraz ten aktualnościowy kanał działają błyskawicznie nawet wtedy, gdy w sklepie nie masz zasięgu.",
            imageUrl = "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=900&q=80",
            publishedAt = "02.12.2026",
            relatedProducts = listOf(
                RelatedProductItem(
                    ean = "5449000000996",
                    name = "Napój gazowany Coca-Cola",
                    brand = "Coca-Cola"
                ),
                RelatedProductItem(
                    ean = "5900512320014",
                    name = "Mleko UHT 3,2%",
                    brand = "Łaciate"
                )
            )
        )
    )
}
