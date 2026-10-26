package com.example.zeroallergens

sealed interface ProductUiState {
    data object Idle : ProductUiState
    data object Loading : ProductUiState
    data class Success(val product: Product, val source: String? = null) : ProductUiState
    data class Error(val message: String) : ProductUiState
}
