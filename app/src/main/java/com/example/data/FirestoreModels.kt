package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class StudentProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val className: String = "Class 10",
    val medium: String = "Hindi",
    val rollNumber: String = "MC-2026-001",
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
    val className: String = "Class 10",
    val medium: String = "Hindi",
    val subjects: List<String> = emptyList(),
    val amountInr: Long = 99L,
    val paymentReference: String = "",
    val paymentStatus: String = "REGISTERED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestResultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val subject: String = "",
    val className: String = "",
    val testType: String = "DAILY_PRACTICE",
    val score: Long = 0L,
    val totalQuestions: Long = 0L,
    val correctCount: Long = 0L,
    val wrongCount: Long = 0L,
    val percentage: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeePaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val studentName: String = "",
    val className: String = "Class 10",
    val monthLabel: String = "",
    val amountInr: Long = 0L,
    val paymentMode: String = "UPI",
    val referenceNote: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DoubtRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "Mathematics",
    val className: String = "Class 10",
    val teacherName: String = "Miss Shivani Yadav",
    val questionText: String = "",
    val status: String = "OPEN",
    val studentNote: String = "",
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
