package com.example.zeroallergens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel obsługujący logikę Panelu Administratora.
 * Pobiera na żywo listę zgłoszeń oczekujących na weryfikację
 * i udostępnia akcje zatwierdzenia / odrzucenia.
 */
class AdminViewModel : ViewModel() {

    /** Lista zgłoszeń ze statusem PENDING pobierana na żywo z Firestore. */
    val pendingSubmissions: StateFlow<List<UserSubmission>> =
        FirebaseRepository.getPendingSubmissionsFlow()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    /** Stan globalnego ładowania (zatwierdzanie / odrzucanie). */
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    /** Ostatni komunikat błędu lub sukcesu (null = brak). */
    private val _actionMessage = MutableStateFlow<ActionMessage?>(null)
    val actionMessage: StateFlow<ActionMessage?> = _actionMessage.asStateFlow()

    /**
     * Zatwierdza zgłoszenie i przenosi produkt do kolekcji `products`.
     *
     * @param submission Zatwierdzone zgłoszenie (odczytany stan z UI).
     * @param editedName    Aktualna (edytowana) nazwa produktu.
     * @param editedBrand   Aktualna marka / producent.
     * @param editedIngredients Aktualne składniki.
     * @param imageUrl      Link do zdjęcia produktu (może być pusty).
     */
    fun approveSubmission(
        submission: UserSubmission,
        editedName: String,
        editedBrand: String,
        editedIngredients: String,
        imageUrl: String
    ) {
        if (_isProcessing.value) return
        viewModelScope.launch {
            _isProcessing.value = true
            val result = FirebaseRepository.approveSubmission(
                barcode = submission.barcode,
                name = editedName.trim(),
                brand = editedBrand.trim(),
                ingredients = editedIngredients.trim(),
                imageUrl = imageUrl.trim()
            )
            _isProcessing.value = false
            _actionMessage.value = if (result.isSuccess) {
                ActionMessage(
                    text = "✅ Produkt \"${editedName.trim()}\" został zatwierdzony i dodany do bazy.",
                    isError = false
                )
            } else {
                ActionMessage(
                    text = "❌ Błąd: ${result.exceptionOrNull()?.localizedMessage ?: "Nieznany błąd"}",
                    isError = true
                )
            }
        }
    }

    /**
     * Odrzuca zgłoszenie i zapisuje opcjonalny powód odrzucenia.
     */
    fun rejectSubmission(submission: UserSubmission, reason: String) {
        if (_isProcessing.value) return
        viewModelScope.launch {
            _isProcessing.value = true
            val result = FirebaseRepository.rejectSubmission(
                barcode = submission.barcode,
                reason = reason.trim()
            )
            _isProcessing.value = false
            _actionMessage.value = if (result.isSuccess) {
                ActionMessage(
                    text = "🚫 Zgłoszenie \"${submission.name}\" zostało odrzucone.",
                    isError = false
                )
            } else {
                ActionMessage(
                    text = "❌ Błąd: ${result.exceptionOrNull()?.localizedMessage ?: "Nieznany błąd"}",
                    isError = true
                )
            }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }
}

data class ActionMessage(
    val text: String,
    val isError: Boolean
)
