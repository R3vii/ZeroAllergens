package com.example.zeroallergens

data class ProductResult(
    val product: Product?,
    val source: String? = null
)

object ProductRepository {
    suspend fun getProduct(barcode: String): ProductResult {
        // 1. Sprawdź pamięć lokalną urządzenia (zgłoszenia użytkownika)
        val localSubmission = UserSubmissionsCache.getSubmission(barcode)
        if (localSubmission != null) {
            return ProductResult(product = localSubmission, source = "Twoje zgłoszenie (Oczekujące)")
        }

        // 2. Sprawdź główną kolekcję Firebase products
        val firebaseProduct = FirebaseRepository.getProduct(barcode)
        if (firebaseProduct != null) {
            return ProductResult(product = firebaseProduct, source = "Firebase")
        }

        // 3. Jeśli zwraca null, wywołaj RetrofitInstance.api.getProduct(barcode) z Open Food Facts
        return try {
            val response = RetrofitInstance.api.getProduct(barcode)
            if (response.status == 1 && response.product != null) {
                val resolvedProduct = if (response.product.imageUrl.isNullOrBlank() && !response.product.imageFrontUrl.isNullOrBlank()) {
                    response.product.copy(imageUrl = response.product.imageFrontUrl)
                } else {
                    response.product
                }
                ProductResult(product = resolvedProduct, source = "Open Food Facts")
            } else {
                ProductResult(product = null, source = null)
            }
        } catch (e: Exception) {
            ProductResult(product = null, source = null)
        }
    }
}
