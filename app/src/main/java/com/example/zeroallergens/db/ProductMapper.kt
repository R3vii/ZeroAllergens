package com.example.zeroallergens.db

import com.example.zeroallergens.Product

/**
 * Konwertuje [Product] pobrany z sieci na [CachedProductEntity] gotową do zapisu w Room.
 */
fun Product.toCachedEntity(barcode: String) = CachedProductEntity(
    barcode = barcode,
    name = productName.orEmpty(),
    brand = brands.orEmpty(),
    ingredients = ingredientsText.orEmpty(),
    imageUrl = effectiveImageUrl,
    containsGluten = containsGluten,
    isVerified = isVerified
)

/**
 * Odtwarza [Product] z lokalnej encji Room.
 */
fun CachedProductEntity.toProduct() = Product(
    code = barcode,
    productName = name,
    brands = brand,
    ingredientsText = ingredients,
    imageUrl = imageUrl,
    containsGluten = containsGluten,
    isVerified = isVerified
)

