package com.example.zeroallergens

sealed interface ProductUiState {
    data object Idle : ProductUiState
    data object Loading : ProductUiState
    data class Success(val product: Product, val source: String? = null) : ProductUiState

    /** Produkt nie znaleziony, ale urządzenie jest ONLINE — pokazuj przycisk zgłaszania. */
    data class ProductNotFound(val barcode: String) : ProductUiState

    /** Produkt nie znaleziony i urządzenie jest OFFLINE — blokuj przycisk zgłaszania. */
    data class OfflineNotFound(val barcode: String) : ProductUiState

    /** Ogólny błąd (np. wyjątek sieciowy, nieoczekiwany problem). */
    data class Error(val message: String) : ProductUiState
}
