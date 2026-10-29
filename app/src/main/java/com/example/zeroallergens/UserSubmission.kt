package com.example.zeroallergens

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

enum class SubmissionStatus {
    PENDING,
    APPROVED,
    REJECTED
}

data class UserSubmission(
    val id: String = "",
    val barcode: String = "",
    val name: String = "",
    val brand: String = "",
    val ingredients: String = "",
    val containsGluten: Boolean? = null,
    val status: String = "PENDING",
    val userId: String = "",
    val rejectionReason: String? = null,
    val submittedAt: Timestamp? = null,
    val createdAt: Timestamp? = null
) {
    val submissionStatus: SubmissionStatus
        get() = when (status.uppercase(Locale.ROOT)) {
            "APPROVED" -> SubmissionStatus.APPROVED
            "REJECTED" -> SubmissionStatus.REJECTED
            else -> SubmissionStatus.PENDING
        }

    val formattedDate: String
        get() {
            val date = (createdAt ?: submittedAt)?.toDate() ?: return ""
            val formatter = SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault())
            return formatter.format(date)
        }
}
