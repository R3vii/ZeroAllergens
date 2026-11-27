package com.example.zeroallergens

import com.google.gson.annotations.SerializedName

data class ProductResponse(
    @SerializedName("code")
    val code: String? = null,

    @SerializedName("status")
    val status: Int? = null,

    @SerializedName("status_verbose")
    val statusVerbose: String? = null,

    @SerializedName("product")
    val product: Product? = null
)

data class OpenFoodFactsSearchResponse(
    @SerializedName("count")
    val count: Int? = null,

    @SerializedName("page")
    val page: Int? = null,

    @SerializedName("products")
    val products: List<Product>? = null
)

data class Product(
    @SerializedName("code")
    val code: String? = null,

    @SerializedName("product_name")
    val productName: String? = null,

    @SerializedName("brands")
    val brands: String? = null,

    @SerializedName("ingredients_text")
    val ingredientsText: String? = null,

    @SerializedName("allergens_tags")
    val allergensTags: List<String>? = null,

    @SerializedName("image_url")
    val imageUrl: String? = null,

    @SerializedName("image_front_url")
    val imageFrontUrl: String? = null,

    val isVerified: Boolean = false,

    /**
     * Flaga z bazy Firebase. null oznacza brak wpisu (fallback do analizy składu).
     */
    val containsGluten: Boolean? = null,

    val isUserPending: Boolean = false
) {
    // Wygodne gettery dla alternatywnego zapisu zgodnego z kluczami JSON API
    val product_name: String? get() = productName
    val ingredients_text: String? get() = ingredientsText
    val allergens_tags: List<String>? get() = allergensTags
    val effectiveImageUrl: String? get() = imageFrontUrl ?: imageUrl
    val image_url: String? get() = effectiveImageUrl
}
