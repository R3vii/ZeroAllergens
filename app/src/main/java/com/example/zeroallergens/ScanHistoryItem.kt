package com.example.zeroallergens

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Model pojedynczego wpisu w historii skanowania użytkownika.
 * Przechowywany pod ścieżką: users/{userId}/scan_history/{barcode}
 */
data class ScanHistoryItem(
    val barcode: String = "",
    val productName: String = "",
    val brand: String = "",
    val imageUrl: String? = null,
    val ingredients: String = "",
    val scannedAt: Timestamp? = null
) {
    val formattedDate: String
        get() {
            val date = scannedAt?.toDate() ?: return ""
            val formatter = SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault())
            return formatter.format(date)
        }
}
