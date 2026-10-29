package com.example.zeroallergens

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class AuthViewModel : ViewModel() {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isSigningIn = MutableStateFlow(false)
    val isSigningIn: StateFlow<Boolean> = _isSigningIn.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // Strumień zgłoszeń użytkownika pobierany na żywo z Firebase
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val userSubmissions: StateFlow<List<UserSubmission>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                FirebaseRepository.getUserSubmissionsFlow(user.uid)
            } else {
                flowOf(emptyList())
            }
        }
        .catch { e ->
            Log.e("AuthViewModel", "Błąd strumienia zgłoszeń", e)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Strumień historii skanowania użytkownika pobierany na żywo z Firebase
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val scanHistory: StateFlow<List<ScanHistoryItem>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) {
                HistoryRepository.getUserScanHistory(user.uid)
            } else {
                flowOf(emptyList())
            }
        }
        .catch { e ->
            Log.e("AuthViewModel", "Błąd strumienia historii skanowania", e)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser
        }
    }

    /**
     * Logowanie kontem Google za pomocą Credential Manager.
     */
    fun signInWithGoogle(context: Context, onSuccess: () -> Unit = {}, onFailure: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isSigningIn.value = true
            _authError.value = null

            try {
                val credentialManager = CredentialManager.create(context)

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false) // Pozwala nowym użytkownikom zarejestrować się dowolnym kontem z telefonu
                    .setServerClientId(context.getString(R.string.default_web_client_id)) // Pobierane automatycznie z google-services.json
                    .setAutoSelectEnabled(false)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(context, request)
                val credential = result.credential

                if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                    val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)

                    val authResult = suspendCancellableCoroutine<Result<FirebaseUser>> { continuation ->
                        auth.signInWithCredential(authCredential)
                            .addOnSuccessListener { signInResult ->
                                val user = signInResult.user
                                if (user != null && continuation.isActive) {
                                    continuation.resume(Result.success(user))
                                } else if (continuation.isActive) {
                                    continuation.resume(Result.failure(Exception("Brak obiektu użytkownika")))
                                }
                            }
                            .addOnFailureListener { error ->
                                if (continuation.isActive) {
                                    continuation.resume(Result.failure(error))
                                }
                            }
                    }

                    if (authResult.isSuccess) {
                        _currentUser.value = authResult.getOrNull()
                        onSuccess()
                    } else {
                        val msg = authResult.exceptionOrNull()?.localizedMessage ?: "Błąd uwierzytelniania w Firebase"
                        _authError.value = msg
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        onFailure(msg)
                    }
                } else {
                    val msg = "Nieobsługiwany typ poświadczenia"
                    _authError.value = msg
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    onFailure(msg)
                }
            } catch (e: GetCredentialCancellationException) {
                // Użytkownik anulował okno wyboru konta Google - brak błędu
                _authError.value = null
            } catch (e: NoCredentialException) {
                val friendlyMsg = "Nie znaleziono konta Google. Upewnij się, że jesteś zalogowany na swoim telefonie."
                _authError.value = friendlyMsg
                Toast.makeText(context, friendlyMsg, Toast.LENGTH_LONG).show()
                onFailure(friendlyMsg)
            } catch (e: GetCredentialException) {
                val friendlyMsg = if (e.message?.contains("No credentials available", ignoreCase = true) == true) {
                    "Nie znaleziono konta Google. Upewnij się, że jesteś zalogowany na swoim telefonie."
                } else {
                    e.localizedMessage ?: "Błąd podczas logowania przez Google"
                }
                _authError.value = friendlyMsg
                Toast.makeText(context, friendlyMsg, Toast.LENGTH_LONG).show()
                onFailure(friendlyMsg)
            } catch (e: Exception) {
                val friendlyMsg = if (e.message?.contains("No credentials available", ignoreCase = true) == true) {
                    "Nie znaleziono konta Google. Upewnij się, że jesteś zalogowany na swoim telefonie."
                } else {
                    e.localizedMessage ?: "Nie udało się zalogować przez Google"
                }
                _authError.value = friendlyMsg
                Toast.makeText(context, friendlyMsg, Toast.LENGTH_LONG).show()
                onFailure(friendlyMsg)
            } finally {
                _isSigningIn.value = false
            }
        }
    }

    /**
     * Wylogowanie z konta Firebase.
     */
    fun signOut() {
        auth.signOut()
        _currentUser.value = null
    }

    /**
     * Zapisuje produkt w historii skanowania zalogowanego użytkownika.
     * Uruchamiana asynchronicznie w tle — błędy są logowane, nie crashują UI.
     */
    fun saveToHistory(barcode: String, product: Product) {
        val uid = _currentUser.value?.uid ?: return
        viewModelScope.launch {
            runCatching {
                HistoryRepository.saveToHistory(uid, barcode, product)
            }.onFailure { e ->
                Log.e("AuthViewModel", "Nieoczekiwany błąd zapisu historii", e)
            }
        }
    }

    fun clearError() {
        _authError.value = null
    }
}
