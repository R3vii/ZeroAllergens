package com.example.zeroallergens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _photoSearchState = MutableStateFlow<PhotoSearchState>(PhotoSearchState.Idle)
    val photoSearchState: StateFlow<PhotoSearchState> = _photoSearchState.asStateFlow()

    fun searchByQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return

        _photoSearchState.value = PhotoSearchState.Loading
        Log.d("PhotoSearch", "Ręczne wyszukiwanie dla zapytania: '$trimmed'")

        viewModelScope.launch {
            try {
                val products = productRepository.searchProductsByName(trimmed)
                Log.d("PhotoSearch", "Wynik wyszukiwania dla '$trimmed': ${products.size} pozycji")
                if (products.isEmpty()) {
                    _photoSearchState.value = PhotoSearchState.Empty(trimmed)
                } else {
                    _photoSearchState.value = PhotoSearchState.Success(trimmed, products)
                }
            } catch (e: Exception) {
                Log.e("PhotoSearch", "Błąd wyszukiwania po frazie '$trimmed'", e)
                _photoSearchState.value = PhotoSearchState.Error("Błąd: ${e.localizedMessage ?: "nieznany błąd"}")
            }
        }
    }

    fun setPhotoError(errorMessage: String) {
        Log.e("PhotoSearch", "Błąd zgłoszony do HomeViewModel: $errorMessage")
        _photoSearchState.value = PhotoSearchState.Error(errorMessage)
    }

    fun dismissPhotoSearch() {
        _photoSearchState.value = PhotoSearchState.Idle
    }
}
