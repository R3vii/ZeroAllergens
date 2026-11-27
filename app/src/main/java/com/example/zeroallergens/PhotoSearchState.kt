package com.example.zeroallergens

/**
 * Model stanu dla wyszukiwania produktów ze zdjęcia (przodu opakowania).
 */
sealed class PhotoSearchState {
    object Idle : PhotoSearchState()
    object Loading : PhotoSearchState()
    data class Success(val query: String, val products: List<Product>) : PhotoSearchState()
    data class Empty(val query: String) : PhotoSearchState()
    data class Error(val message: String) : PhotoSearchState()
}
