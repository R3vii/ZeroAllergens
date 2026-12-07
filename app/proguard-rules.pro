# Reguły ProGuard / R8 dla ZeroAllergens

# Zachowaj nazwy plików źródłowych i numery linii do czytelnych stack trace'ów
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Gson & modele danych serializowane przez refleksję (Open Food Facts, NewsFeed, cache)
-keepattributes Signature
-keepattributes *Annotation*

-keep class com.example.zeroallergens.ProductResponse { *; }
-keep class com.example.zeroallergens.Product { *; }
-keep class com.example.zeroallergens.OpenFoodFactsSearchResponse { *; }
-keep class com.example.zeroallergens.NewsArticle { *; }
-keep class com.example.zeroallergens.RelatedProductItem { *; }
-keep class com.example.zeroallergens.FeedLoadResult { *; }
-keep class com.example.zeroallergens.CachedFeedWrapper { *; }
-keep class com.example.zeroallergens.UserSubmission { *; }
-keep class com.example.zeroallergens.ScanHistoryItem { *; }

# Room Database (encje i DAO)
-keep class com.example.zeroallergens.db.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Firebase Firestore / Auth
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# Retrofit & OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keepattributes Exceptions,InnerClasses
-keep interface com.example.zeroallergens.OpenFoodFactsApi { *; }

# Coil & Compose
-dontwarn coil.**
-dontwarn kotlinx.coroutines.**

# ML Kit Barcode Scanning
-dontwarn com.google.mlkit.**
