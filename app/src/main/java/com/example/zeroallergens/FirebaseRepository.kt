package com.example.zeroallergens

import com.google.firebase.firestore.FirebaseFirestore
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
}
