package com.example.zeroallergens

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object FirebaseRepository {
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    suspend fun getProduct(barcode: String): Product? = suspendCancellableCoroutine { continuation ->
        try {
            firestore.collection("products")
                .document(barcode)
                .get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot != null && snapshot.exists()) {
                        val name = snapshot.getString("name") ?: snapshot.getString("product_name")
                        val brand = snapshot.getString("brand") ?: snapshot.getString("brands")
                        val ingredients = snapshot.getString("ingredients") ?: snapshot.getString("ingredients_text")
                        val isVerified = snapshot.getBoolean("verified") ?: false
                        val containsGluten = snapshot.getBoolean("containsGluten")
                        val imageUrl = snapshot.getString("imageUrl") ?: snapshot.getString("image_url") ?: snapshot.getString("imageFrontUrl") ?: snapshot.getString("image_front_url")

                        val product = Product(
                            productName = name,
                            brands = brand,
                            ingredientsText = ingredients,
                            imageUrl = imageUrl,
                            isVerified = isVerified,
                            containsGluten = containsGluten
                        )
                        continuation.resume(product)
                    } else {
                        continuation.resume(null)
                    }
                }
                .addOnFailureListener {
                    // W przypadku błędu (np. brak sieci, uprawnień) zwracamy null,
                    // aby umożliwić fallback do kolejnego źródła (Open Food Facts)
                    continuation.resume(null)
                }
        } catch (e: Exception) {
            continuation.resume(null)
        }
    }

    /**
     * Pobiera listę produktów z kolekcji Firestore (do wyszukiwania podobnych produktów).
     */
    suspend fun getAllProducts(limit: Long = 60): List<Pair<String, Product>> = suspendCancellableCoroutine { continuation ->
        try {
            firestore.collection("products")
                .limit(limit)
                .get()
                .addOnSuccessListener { querySnapshot ->
                    val list = querySnapshot.documents.mapNotNull { doc ->
                        try {
                            val barcode = doc.id
                            val name = doc.getString("name") ?: doc.getString("product_name")
                            val brand = doc.getString("brand") ?: doc.getString("brands")
                            val ingredients = doc.getString("ingredients") ?: doc.getString("ingredients_text")
                            val isVerified = doc.getBoolean("verified") ?: false
                            val containsGluten = doc.getBoolean("containsGluten")
                            val imageUrl = doc.getString("imageUrl") ?: doc.getString("image_url") ?: doc.getString("imageFrontUrl") ?: doc.getString("image_front_url")

                            val product = Product(
                                productName = name,
                                brands = brand,
                                ingredientsText = ingredients,
                                imageUrl = imageUrl,
                                isVerified = isVerified,
                                containsGluten = containsGluten
                            )
                            barcode to product
                        } catch (_: Exception) {
                            null
                        }
                    }
                    if (continuation.isActive) {
                        continuation.resume(list)
                    }
                }
                .addOnFailureListener { exception ->
                    Log.e("FirebaseRepository", "Błąd pobierania listy produktów", exception)
                    if (continuation.isActive) {
                        continuation.resume(emptyList())
                    }
                }
        } catch (e: Exception) {
            Log.e("FirebaseRepository", "Wyjątek podczas pobierania produktów", e)
            if (continuation.isActive) {
                continuation.resume(emptyList())
            }
        }
    }

    suspend fun addProduct(
        barcode: String,
        name: String,
        brand: String,
        ingredients: String,
        containsGluten: Boolean
    ): Result<Unit> = suspendCancellableCoroutine { continuation ->
        try {
            val productData = hashMapOf(
                "name" to name,
                "brand" to brand,
                "ingredients" to ingredients,
                "containsGluten" to containsGluten,
                "verified" to false
            )

            firestore.collection("products")
                .document(barcode)
                .set(productData)
                .addOnSuccessListener {
                    if (continuation.isActive) {
                        continuation.resume(Result.success(Unit))
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(exception))
                    }
                }
        } catch (e: Exception) {
            if (continuation.isActive) {
                continuation.resume(Result.failure(e))
            }
        }
    }

    suspend fun submitProductForReview(
        barcode: String,
        name: String,
        brand: String,
        ingredients: String,
        userId: String,
        containsGluten: Boolean? = null
    ): Result<Unit> = suspendCancellableCoroutine { continuation ->
        try {
            val submissionData = hashMapOf<String, Any?>(
                "barcode" to barcode,
                "name" to name,
                "brand" to brand,
                "ingredients" to ingredients,
                "containsGluten" to containsGluten,
                "status" to "PENDING",
                "userId" to userId,
                "submittedAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("pending_products")
                .document(barcode)
                .set(submissionData)
                .addOnSuccessListener {
                    if (continuation.isActive) {
                        continuation.resume(Result.success(Unit))
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resume(Result.failure(exception))
                    }
                }
        } catch (e: Exception) {
            if (continuation.isActive) {
                continuation.resume(Result.failure(e))
            }
        }
    }

    /**
     * Pobiera w czasie rzeczywistym listę zgłoszeń należących do danego użytkownika.
     */
    fun getUserSubmissionsFlow(userId: String): Flow<List<UserSubmission>> = callbackFlow {
        val listener = firestore.collection("pending_products")
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val submissions = snapshot.documents.mapNotNull { doc ->
                        try {
                            UserSubmission(
                                id = doc.id,
                                barcode = doc.getString("barcode") ?: doc.id,
                                name = doc.getString("name") ?: "",
                                brand = doc.getString("brand") ?: "",
                                ingredients = doc.getString("ingredients") ?: "",
                                containsGluten = doc.getBoolean("containsGluten"),
                                status = doc.getString("status") ?: "PENDING",
                                userId = doc.getString("userId") ?: "",
                                rejectionReason = doc.getString("rejectionReason") ?: doc.getString("reason"),
                                submittedAt = doc.getTimestamp("submittedAt"),
                                createdAt = doc.getTimestamp("createdAt")
                            )
                        } catch (_: Exception) {
                            null
                        }
                    }.sortedByDescending { it.createdAt ?: it.submittedAt }
                    trySend(submissions)
                }
            }
        awaitClose { listener.remove() }
    }

    /**
     * Pobiera w czasie rzeczywistym listę zgłoszeń oczekujących na weryfikację
     * (status == "PENDING"), posortowanych malejąco po dacie przesłania.
     * Przeznaczone wyłącznie dla administratora.
     *
     * Sortowanie odbywa się po stronie klienta (bez orderBy), aby uniknąć crashu
     * spowodowanego brakującym indeksem złożonym lub dokumentami bez pola submittedAt.
     * Błędy nasłuchiwania są logowane – Flow NIE jest zamykany, co zapobiega crashowi panelu.
     */
    fun getPendingSubmissionsFlow(): Flow<List<UserSubmission>> = callbackFlow {
        val listener = firestore.collection("pending_products")
            .whereEqualTo("status", "PENDING")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Logujemy błąd, ale NIE zamykamy flow – panel pozostaje otwarty
                    Log.e("AdminPanel", "Błąd pobierania zgłoszeń z Firestore", error)
                    // Emitujemy pustą listę, aby UI pokazało stan "brak danych"
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val submissions = snapshot?.documents?.mapNotNull { doc ->
                    runCatching {
                        UserSubmission(
                            id = doc.id,
                            barcode = doc.getString("barcode") ?: doc.id,
                            name = doc.getString("name") ?: "",
                            brand = doc.getString("brand") ?: "",
                            ingredients = doc.getString("ingredients") ?: "",
                            containsGluten = doc.getBoolean("containsGluten"),
                            status = doc.getString("status") ?: "PENDING",
                            userId = doc.getString("userId") ?: "",
                            rejectionReason = doc.getString("rejectionReason"),
                            submittedAt = doc.getTimestamp("submittedAt"),
                            createdAt = doc.getTimestamp("createdAt")
                        )
                    }.onFailure { e ->
                        Log.e("AdminPanel", "Błąd konwersji dokumentu ${doc.id}", e)
                    }.getOrNull()
                }
                    // Sortowanie po stronie klienta: najnowsze na górze
                    ?.sortedByDescending { it.submittedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                    ?: emptyList()

                trySend(submissions)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Zatwierdza zgłoszenie przez administratora:
     * 1. Tworzy / nadpisuje dokument w kolekcji `products` (id = barcode).
     * 2. Aktualizuje status dokumentu w `pending_products` na APPROVED.
     */
    suspend fun approveSubmission(
        barcode: String,
        name: String,
        brand: String,
        ingredients: String,
        imageUrl: String
    ): Result<Unit> = suspendCancellableCoroutine { continuation ->
        try {
            val batch = firestore.batch()

            // 1. Zapisz produkt w kolekcji products
            val productRef = firestore.collection("products").document(barcode)
            val productData = hashMapOf<String, Any?>(
                "name" to name,
                "brand" to brand,
                "ingredients" to ingredients,
                "imageUrl" to imageUrl.ifBlank { null },
                "verified" to true,
                "updatedByAdmin" to true,
                "approvedAt" to FieldValue.serverTimestamp()
            )
            batch.set(productRef, productData)

            // 2. Zaktualizuj status w pending_products
            val pendingRef = firestore.collection("pending_products").document(barcode)
            batch.update(pendingRef, mapOf(
                "status" to "APPROVED",
                "approvedAt" to FieldValue.serverTimestamp()
            ))

            batch.commit()
                .addOnSuccessListener {
                    if (continuation.isActive) continuation.resume(Result.success(Unit))
                }
                .addOnFailureListener { e ->
                    if (continuation.isActive) continuation.resume(Result.failure(e))
                }
        } catch (e: Exception) {
            if (continuation.isActive) continuation.resume(Result.failure(e))
        }
    }

    /**
     * Odrzuca zgłoszenie przez administratora:
     * Aktualizuje status dokumentu w `pending_products` na REJECTED
     * i opcjonalnie zapisuje powód odrzucenia.
     */
    suspend fun rejectSubmission(
        barcode: String,
        reason: String
    ): Result<Unit> = suspendCancellableCoroutine { continuation ->
        try {
            val update = mutableMapOf<String, Any?>(
                "status" to "REJECTED",
                "rejectedAt" to FieldValue.serverTimestamp()
            )
            if (reason.isNotBlank()) {
                update["rejectionReason"] = reason
            }

            firestore.collection("pending_products")
                .document(barcode)
                .update(update)
                .addOnSuccessListener {
                    if (continuation.isActive) continuation.resume(Result.success(Unit))
                }
                .addOnFailureListener { e ->
                    if (continuation.isActive) continuation.resume(Result.failure(e))
                }
        } catch (e: Exception) {
            if (continuation.isActive) continuation.resume(Result.failure(e))
        }
    }
}
