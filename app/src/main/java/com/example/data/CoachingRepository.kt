package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CoachingRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.logFirestoreErrors(uid: String, operation: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, operation, path)
            }
            throw error
        }

    // --- Real-Time Streams ---

    fun observeProfile(expectedUid: String): Flow<StudentProfile?> = flow {
        val path = "users/$expectedUid/profiles/student_profile"
        emitAll(
            userRoot(expectedUid).collection("profiles").document("student_profile")
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        StudentProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(expectedUid, OperationType.GET, path)
        )
    }

    fun observeAdmissions(expectedUid: String): Flow<List<AdmissionRecord>> = flow {
        val path = "users/$expectedUid/admissions"
        emitAll(
            userRoot(expectedUid).collection("admissions")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        AdmissionRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(expectedUid, OperationType.LIST, path)
        )
    }

    fun observeTestResults(expectedUid: String): Flow<List<TestResultRecord>> = flow {
        val path = "users/$expectedUid/test_results"
        emitAll(
            userRoot(expectedUid).collection("test_results")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        TestResultRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(expectedUid, OperationType.LIST, path)
        )
    }

    fun observeFeePayments(expectedUid: String): Flow<List<FeePaymentRecord>> = flow {
        val path = "users/$expectedUid/fee_payments"
        emitAll(
            userRoot(expectedUid).collection("fee_payments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        FeePaymentRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(expectedUid, OperationType.LIST, path)
        )
    }

    fun observeDoubts(expectedUid: String): Flow<List<DoubtRecord>> = flow {
        val path = "users/$expectedUid/doubts"
        emitAll(
            userRoot(expectedUid).collection("doubts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        DoubtRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(expectedUid, OperationType.LIST, path)
        )
    }

    fun observeStudyProgress(expectedUid: String): Flow<List<StudyProgressRecord>> = flow {
        val path = "users/$expectedUid/study_progress"
        emitAll(
            userRoot(expectedUid).collection("study_progress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        StudyProgressRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .logFirestoreErrors(expectedUid, OperationType.LIST, path)
        )
    }

    // --- Profile Mutations ---

    suspend fun ensureProfileExists(
        expectedUid: String,
        displayName: String
    ): Result<Unit> {
        val path = "users/$expectedUid/profiles/student_profile"
        return try {
            val uid = requireUserId()
            check(uid == expectedUid) { "Account changed; aborting profile sync." }
            val ref = userRoot(uid).collection("profiles").document("student_profile")
            val existing = ref.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Student" }.take(60)
                val shortSuffix = uid.takeLast(3).uppercase().ifBlank { "101" }
                val payload = mapOf(
                    "userId" to uid,
                    "studentName" to safeName,
                    "className" to "Class 10",
                    "medium" to "Hindi",
                    "rollNumber" to "MC-2026-$shortSuffix",
                    "readNotificationIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        studentName: String,
        className: String,
        medium: String,
        readNotificationIds: List<String>
    ): Result<Unit> {
        var path = "users/unknown/profiles/student_profile"
        return try {
            val uid = requireUserId()
            val ref = userRoot(uid).collection("profiles").document("student_profile")
            path = ref.path
            val safeName = studentName.trim().ifBlank { "Student" }.take(60)
            val safeMedium = if (medium == "English") "English" else "Hindi"
            val boundedNotices = readNotificationIds.distinct().take(50)
            val snapshot = ref.get().await()
            if (snapshot.exists()) {
                ref.update(
                    mapOf(
                        "studentName" to safeName,
                        "className" to className.take(20),
                        "medium" to safeMedium,
                        "readNotificationIds" to boundedNotices,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val shortSuffix = uid.takeLast(3).uppercase().ifBlank { "101" }
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "studentName" to safeName,
                        "className" to className.take(20),
                        "medium" to safeMedium,
                        "rollNumber" to "MC-2026-$shortSuffix",
                        "readNotificationIds" to boundedNotices,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 1. Online Admission (₹99) ---

    suspend fun submitAdmission(
        studentName: String,
        guardianName: String,
        phone: String,
        className: String,
        medium: String,
        subjects: List<String>,
        paymentReference: String
    ): Result<Unit> {
        var path = "users/unknown/admissions"
        return try {
            val uid = requireUserId()
            val cleanStudent = studentName.trim()
            val cleanGuardian = guardianName.trim()
            val cleanPhone = phone.filter { it.isDigit() }
            require(cleanStudent.length in 2..60) { "Student name must be 2–60 characters." }
            require(cleanGuardian.length in 2..60) { "Guardian name must be 2–60 characters." }
            require(cleanPhone.matches(Regex("^[0-9]{10}$"))) { "Enter a valid 10-digit mobile number." }
            val cleanSubjects = subjects.distinct().take(8).ifEmpty { listOf("Hindi", "Mathematics") }
            val cleanRef = paymentReference.trim().take(80)
            val status = if (cleanRef.isNotBlank()) "PAID_SUBMITTED" else "REGISTERED"
            val docRef = userRoot(uid).collection("admissions").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "studentName" to cleanStudent,
                "guardianName" to cleanGuardian,
                "phone" to cleanPhone,
                "className" to className.take(20),
                "medium" to if (medium == "English") "English" else "Hindi",
                "subjects" to cleanSubjects,
                "amountInr" to 99,
                "paymentReference" to cleanRef,
                "paymentStatus" to status,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateAdmissionReference(
        admissionId: String,
        paymentReference: String
    ): Result<Unit> {
        var path = "users/unknown/admissions/$admissionId"
        return try {
            val uid = requireUserId()
            require(admissionId.isNotBlank()) { "Admission ID required." }
            val docRef = userRoot(uid).collection("admissions").document(admissionId)
            path = docRef.path
            val cleanRef = paymentReference.trim().take(80)
            val status = if (cleanRef.isNotBlank()) "PAID_SUBMITTED" else "REGISTERED"
            docRef.update(
                mapOf(
                    "paymentReference" to cleanRef,
                    "paymentStatus" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 6, 7, 8, 9. Test Results ---

    suspend fun saveTestResult(
        quiz: QuizSet,
        correctCount: Int
    ): Result<Unit> {
        var path = "users/unknown/test_results"
        return try {
            val uid = requireUserId()
            val total = quiz.questions.size.coerceAtLeast(1)
            val safeCorrect = correctCount.coerceIn(0, total)
            val wrong = total - safeCorrect
            val percentage = ((safeCorrect * 100.0) / total).toInt().coerceIn(0, 100)
            val docRef = userRoot(uid).collection("test_results").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "testId" to quiz.id.take(64),
                "testTitle" to quiz.title.take(120),
                "subject" to quiz.subject.take(40),
                "className" to quiz.classBand.take(30),
                "testType" to quiz.testType,
                "score" to safeCorrect,
                "totalQuestions" to total,
                "correctCount" to safeCorrect,
                "wrongCount" to wrong,
                "percentage" to percentage,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 10. Fee Payments ---

    suspend fun recordFeePayment(
        studentName: String,
        className: String,
        monthLabel: String,
        amountInr: Int,
        paymentMode: String,
        referenceNote: String
    ): Result<Unit> {
        var path = "users/unknown/fee_payments"
        return try {
            val uid = requireUserId()
            val cleanStudent = studentName.trim()
            val cleanMonth = monthLabel.trim()
            require(cleanStudent.length in 2..60) { "Student name must be 2–60 characters." }
            require(cleanMonth.length in 3..40) { "Please select a valid fee month." }
            require(amountInr in 1..50000) { "Fee amount must be between ₹1 and ₹50,000." }
            val allowedMode = if (paymentMode in listOf("UPI", "CARD", "NET_BANKING", "CASH_CENTER")) {
                paymentMode
            } else {
                "UPI"
            }
            val docRef = userRoot(uid).collection("fee_payments").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "studentName" to cleanStudent,
                "className" to className.take(20),
                "monthLabel" to cleanMonth,
                "amountInr" to amountInr,
                "paymentMode" to allowedMode,
                "referenceNote" to referenceNote.trim().take(80),
                "status" to "SUBMITTED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- 13. Student Doubts ---

    suspend fun submitDoubt(
        subject: String,
        className: String,
        teacherName: String,
        questionText: String
    ): Result<Unit> {
        var path = "users/unknown/doubts"
        return try {
            val uid = requireUserId()
            val cleanQuestion = questionText.trim()
            require(cleanQuestion.length in 5..500) { "Please write a question (5–500 characters)." }
            val allowedTeacher = if (teacherName == "Miss Nitu Yadav") {
                "Miss Nitu Yadav"
            } else {
                "Miss Shivani Yadav"
            }
            val docRef = userRoot(uid).collection("doubts").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "subject" to subject.trim().take(40).ifBlank { "Mathematics" },
                "className" to className.trim().take(20).ifBlank { "Class 10" },
                "teacherName" to allowedTeacher,
                "questionText" to cleanQuestion,
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDoubtStatus(
        doubtId: String,
        resolved: Boolean,
        studentNote: String? = null
    ): Result<Unit> {
        var path = "users/unknown/doubts/$doubtId"
        return try {
            val uid = requireUserId()
            require(doubtId.isNotBlank()) { "Doubt ID required." }
            val docRef = userRoot(uid).collection("doubts").document(doubtId)
            path = docRef.path
            val rawMap = mutableMapOf<String, Any?>(
                "status" to if (resolved) "RESOLVED" else "OPEN",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (studentNote != null) {
                rawMap["studentNote"] = studentNote.trim().take(300)
            }
            @Suppress("UNCHECKED_CAST")
            val payload = rawMap.filterValues { it != null } as Map<String, Any>
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDoubt(doubtId: String): Result<Unit> {
        var path = "users/unknown/doubts/$doubtId"
        return try {
            val uid = requireUserId()
            require(doubtId.isNotBlank()) { "Doubt ID required." }
            val docRef = userRoot(uid).collection("doubts").document(doubtId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- 2, 3, 4, 5. Study Progress (Bookmarks, Reminders, Completed Lessons) ---

    suspend fun upsertStudyProgress(
        resourceId: String,
        resourceTitle: String,
        resourceType: String,
        subject: String,
        completed: Boolean,
        bookmarked: Boolean
    ): Result<Unit> {
        var path = "users/unknown/study_progress/$resourceId"
        return try {
            val uid = requireUserId()
            val safeId = resourceId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
            require(safeId.isNotBlank()) { "Resource ID required." }
            val docRef = userRoot(uid).collection("study_progress").document(safeId)
            path = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "completed" to completed,
                        "bookmarked" to bookmarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val safeType = if (resourceType in listOf("VIDEO", "NOTE", "LIVE_CLASS")) {
                    resourceType
                } else {
                    "VIDEO"
                }
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "resourceId" to safeId.take(64),
                        "resourceTitle" to resourceTitle.trim().take(140),
                        "resourceType" to safeType,
                        "subject" to subject.trim().take(40),
                        "completed" to completed,
                        "bookmarked" to bookmarked,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
