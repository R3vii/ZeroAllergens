package com.example.zeroallergens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel obsługujący logikę Panelu Administratora.
 * Pobiera na żywo listę zgłoszeń oczekujących na weryfikację
 * i udostępnia akcje zatwierdzenia / odrzucenia.
 *
 * Kluczowe zabezpieczenia przed crashem:
 *  • Flow jest opakowany w .catch{} – żaden wyjątek z Firestore nie propaguje się do UI.
 *  • _isLoading zmienia się na false po otrzymaniu pierwszej emisji (lub błędu).
 *  • Błędy są logowane i mapowane na czytelny komunikat w UI.
 */
class AdminViewModel : ViewModel() {

    /** Czy czekamy jeszcze na pierwsze dane (spinner w UI). */
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /** Lista zgłoszeń ze statusem PENDING pobierana na żywo z Firestore. */
    val pendingSubmissions: StateFlow<List<UserSubmission>> =
        FirebaseRepository.getPendingSubmissionsFlow()
            .onEach { _isLoading.value = false }   // po pierwszej emisji ukryj spinner
            .catch { e ->
                // Błąd nie crashuje ViewModelu – logujemy i emitujemy pustą listę
                Log.e("AdminViewModel", "Nieobsługiwany błąd flow zgłoszeń", e)
                _isLoading.value = false
                emit(emptyList())
            }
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
     * @param submission        Zgłoszenie z UI (z aktualnymi danymi do zapisu).
     * @param editedName        Edytowana nazwa produktu.
     * @param editedBrand       Edytowana marka / producent.
     * @param editedIngredients Edytowane składniki.
     * @param imageUrl          Link do zdjęcia produktu (może być pusty).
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
            runCatching {
                FirebaseRepository.approveSubmission(
                    barcode = submission.barcode,
                    name = editedName.trim(),
                    brand = editedBrand.trim(),
                    ingredients = editedIngredients.trim(),
                    imageUrl = imageUrl.trim()
                )
            }.fold(
                onSuccess = { result ->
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
                },
                onFailure = { e ->
                    Log.e("AdminViewModel", "Wyjątek podczas zatwierdzania", e)
                    _actionMessage.value = ActionMessage(
                        text = "❌ Nieoczekiwany błąd: ${e.localizedMessage}",
                        isError = true
                    )
                }
            )
            _isProcessing.value = false
        }
    }

    /**
     * Odrzuca zgłoszenie i zapisuje opcjonalny powód odrzucenia.
     */
    fun rejectSubmission(submission: UserSubmission, reason: String) {
        if (_isProcessing.value) return
        viewModelScope.launch {
            _isProcessing.value = true
            runCatching {
                FirebaseRepository.rejectSubmission(
                    barcode = submission.barcode,
                    reason = reason.trim()
                )
            }.fold(
                onSuccess = { result ->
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
                },
                onFailure = { e ->
                    Log.e("AdminViewModel", "Wyjątek podczas odrzucania", e)
                    _actionMessage.value = ActionMessage(
                        text = "❌ Nieoczekiwany błąd: ${e.localizedMessage}",
                        isError = true
                    )
                }
            )
            _isProcessing.value = false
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
