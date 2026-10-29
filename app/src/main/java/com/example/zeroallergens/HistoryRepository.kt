package com.example.zeroallergens

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Repozytorium historii skanowania użytkownika.
 *
 * Ścieżka Firestore: users/{userId}/scan_history/{barcode}
 *
 * Każdy skan nadpisuje poprzedni dla tego samego kodu EAN (upsert),
 * co aktualizuje datę scannedAt i zapobiega duplikatom.
 */
object HistoryRepository {

    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    /**
     * Zapisuje (lub nadpisuje) produkt w historii skanowania zalogowanego użytkownika.
     * Operacja jest "fire-and-forget" — błędy są logowane, nie propagowane.
     */
    suspend fun saveToHistory(userId: String, barcode: String, product: Product) {
        if (userId.isBlank() || barcode.isBlank()) return

        suspendCancellableCoroutine { continuation ->
            val data = hashMapOf<String, Any?>(
                "barcode" to barcode,
                "productName" to (product.productName ?: product.product_name ?: ""),
                "brand" to (product.brands ?: ""),
                "imageUrl" to (product.imageUrl ?: product.effectiveImageUrl),
                "ingredients" to (product.ingredientsText ?: product.ingredients_text ?: ""),
                "scannedAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("users")
                .document(userId)
                .collection("scan_history")
                .document(barcode)           // upsert: ten sam barcode = aktualizacja daty
                .set(data)
                .addOnSuccessListener {
                    if (continuation.isActive) continuation.resume(Unit)
                }
                .addOnFailureListener { e ->
                    Log.e("HistoryRepo", "Błąd zapisu historii dla barcode=$barcode", e)
                    if (continuation.isActive) continuation.resume(Unit)
                }
        }
    }

    /**
     * Pobiera historię skanowania na żywo (Flow).
     * Sortowanie odbywa się po stronie klienta (najnowsze na górze),
     * aby uniknąć konieczności tworzenia indeksu złożonego w Firebase.
     * Błędy nasłuchiwania są logowane — Flow NIE jest zamykany.
     */
    fun getUserScanHistory(userId: String): Flow<List<ScanHistoryItem>> = callbackFlow {
        if (userId.isBlank()) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }

        val listener = firestore.collection("users")
            .document(userId)
            .collection("scan_history")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("HistoryRepo", "Błąd pobierania historii skanowania", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val items = snapshot?.documents?.mapNotNull { doc ->
                    runCatching {
                        ScanHistoryItem(
                            barcode = doc.getString("barcode") ?: doc.id,
                            productName = doc.getString("productName") ?: "",
                            brand = doc.getString("brand") ?: "",
                            imageUrl = doc.getString("imageUrl"),
                            ingredients = doc.getString("ingredients") ?: "",
                            scannedAt = doc.getTimestamp("scannedAt")
                        )
                    }.onFailure { e ->
                        Log.e("HistoryRepo", "Błąd konwersji dokumentu ${doc.id}", e)
                    }.getOrNull()
                }
                    // Sortuj po stronie klienta: najnowsze na górze
                    ?.sortedByDescending { it.scannedAt?.seconds ?: 0L }
                    ?: emptyList()

                trySend(items)
            }

        awaitClose { listener.remove() }
    }
}
