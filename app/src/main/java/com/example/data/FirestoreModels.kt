package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val className: String = "Class 10",
    val medium: String = "Hindi",
    val rollNumber: String = "MC-2026-NEW",
    val readNotificationIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdmissionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val guardianName: String = "",
    val phone: String = "",
    val className: String = "",
    val medium: String = "Hindi",
    val subjects: List<String> = emptyList(),
    val admissionFeeInr: Int = 99,
    val paymentMode: String = "PhonePe",
    val upiIdPaidTo: String = "BHARATPE2Y0M0Z7I6M68845@unitype",
    val paymentReference: String = "",
    val status: String = "CONFIRMED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestResultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val quizId: String = "",
    val quizTitle: String = "",
    val subject: String = "",
    val testType: String = "DAILY_PRACTICE",
    val correctCount: Int = 0,
    val totalCount: Int = 1,
    val percentage: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeePaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val className: String = "",
    val monthLabel: String = "",
    val amountInr: Int = 0,
    val paymentMode: String = "UPI",
    val referenceNote: String = "",
    val status: String = "RECORDED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DoubtRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val className: String = "",
    val teacherName: String = "",
    val questionText: String = "",
    val status: String = "OPEN",
    val studentNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyProgressRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val resourceId: String = "",
    val resourceTitle: String = "",
    val resourceType: String = "VIDEO",
    val subject: String = "",
    val completed: Boolean = false,
    val bookmarked: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
