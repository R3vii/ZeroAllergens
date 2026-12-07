package com.example.zeroallergens

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * Współdzielony singleton OkHttpClient z rozsądnymi timeoutami połączenia i odczytu,
 * dzięki czemu wszystkie moduły sieciowe dzielą tę samą pulę połączeń i wątków.
 */
object NetworkClient {
    val sharedOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }
}

interface OpenFoodFactsApi {
    @GET("api/v2/product/{barcode}.json")
    suspend fun getProduct(@Path("barcode") barcode: String): ProductResponse

    @GET("cgi/search.pl?search_simple=1&action=process&json=1&lc=pl&cc=pl")
    suspend fun searchProducts(@Query("search_terms") searchTerms: String): OpenFoodFactsSearchResponse
}

object RetrofitInstance {
    private const val BASE_URL = "https://world.openfoodfacts.org/"

    private val okHttpClient by lazy {
        NetworkClient.sharedOkHttpClient.newBuilder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "ZeroAllergensAndroidApp/1.0")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    val api: OpenFoodFactsApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsApi::class.java)
    }
}
