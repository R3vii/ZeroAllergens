package com.example.zeroallergens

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
}
