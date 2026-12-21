package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CoachingRepository(private val db: FirebaseFirestore) {

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before continuing.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(expectedUid: String): Flow<StudentProfile?> = flow {
        val uid = requireUserId()
        require(uid == expectedUid && uid.isNotBlank()) { "Invalid session user." }
        val path = "users/$uid"
        emitAll(
            userDoc(uid).snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(StudentProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamFailureIfOwnerActive(error, uid, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeAdmissions(expectedUid: String): Flow<List<AdmissionRecord>> =
        observeUserCollection(
            expectedUid = expectedUid,
            collectionName = "admissions",
            clazz = AdmissionRecord::class.java,
            orderByCreatedAtDesc = true
        )

    fun observeTestResults(expectedUid: String): Flow<List<TestResultRecord>> =
        observeUserCollection(
            expectedUid = expectedUid,
            collectionName = "testResults",
            clazz = TestResultRecord::class.java,
            orderByCreatedAtDesc = true
        )

    fun observeFeePayments(expectedUid: String): Flow<List<FeePaymentRecord>> =
        observeUserCollection(
            expectedUid = expectedUid,
            collectionName = "feePayments",
            clazz = FeePaymentRecord::class.java,
            orderByCreatedAtDesc = true
        )

    fun observeDoubts(expectedUid: String): Flow<List<DoubtRecord>> =
        observeUserCollection(
            expectedUid = expectedUid,
            collectionName = "doubts",
            clazz = DoubtRecord::class.java,
            orderByCreatedAtDesc = true
        )

    fun observeStudyProgress(expectedUid: String): Flow<List<StudyProgressRecord>> =
        observeUserCollection(
            expectedUid = expectedUid,
            collectionName = "studyProgress",
            clazz = StudyProgressRecord::class.java,
            orderByCreatedAtDesc = false
        )

    private fun <T> observeUserCollection(
        expectedUid: String,
        collectionName: String,
        clazz: Class<T>,
        orderByCreatedAtDesc: Boolean
    ): Flow<List<T>> = flow {
        val uid = requireUserId()
        require(uid == expectedUid && uid.isNotBlank()) { "Invalid session user." }
        val path = "users/$uid/$collectionName"
        val base = userDoc(uid).collection(collectionName)
        val query: Query = if (orderByCreatedAtDesc) {
            base.orderBy("createdAt", Query.Direction.DESCENDING)
        } else {
            base
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    logStreamFailureIfOwnerActive(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    private fun logStreamFailureIfOwnerActive(
        error: Throwable,
        uid: String,
        op: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }

    suspend fun ensureProfileExists(uid: String, defaultName: String): Result<Unit> {
        val docPath = "users/$uid"
        return try {
            val activeUid = requireUserId()
            require(activeUid == uid) { "Session mismatch." }
            val ref = userDoc(activeUid)
            val snap = ref.get().await()
            if (!snap.exists()) {
                val cleanName = defaultName.trim().take(60).let {
                    if (it.length >= 2) it else "Margdarshan Student"
                }
                val suffix = activeUid.takeLast(4).uppercase()
                val payload = mapOf(
                    "userId" to activeUid,
                    "studentName" to cleanName,
                    "className" to "Class 10",
                    "medium" to "Hindi",
                    "rollNumber" to "MC-2026-$suffix",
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
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        studentName: String,
        className: String,
        medium: String,
        readNotificationIds: List<String>
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = studentName.trim()
            require(cleanName.length in 2..60) { "Student name must be 2–60 characters." }
            require(className.isNotBlank() && className.length <= 30) { "Invalid class selection." }
            require(medium in listOf("Hindi", "English", "Bilingual")) { "Invalid medium selection." }

            val ref = userDoc(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "studentName" to cleanName,
                    "className" to className,
                    "medium" to medium,
                    "readNotificationIds" to readNotificationIds.distinct().take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitAdmission(
        studentName: String,
        guardianName: String,
        phone: String,
        className: String,
        medium: String,
        subjects: List<String>,
        paymentMode: String,
        paymentReference: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/admissions"
        return try {
            val uid = requireUserId()
            val cleanStudent = studentName.trim()
            val cleanGuardian = guardianName.trim()
            val cleanPhone = phone.filter { it.isDigit() }
            val cleanRef = paymentReference.trim().uppercase()
            val cleanMode = if (paymentMode in listOf("PhonePe", "Google Pay", "Paytm", "UPI / QR", "BharatPe QR")) {
                paymentMode
            } else {
                "UPI / QR"
            }

            require(cleanStudent.length in 2..60) { "Enter a valid student name (2–60 characters)." }
            require(cleanGuardian.length in 2..60) { "Enter a valid guardian name (2–60 characters)." }
            require(cleanPhone.length in 10..15) { "Enter a valid 10-digit mobile number." }
            require(subjects.isNotEmpty() && subjects.size <= 10) { "Select at least 1 subject." }
            require(cleanRef.length in 8..40) { "Please pay ₹99 via UPI and enter a valid UTR / Transaction ID (8–40 characters)." }

            val docRef = userDoc(uid).collection("admissions").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "studentName" to cleanStudent,
                "guardianName" to cleanGuardian,
                "phone" to cleanPhone,
                "className" to className,
                "medium" to medium,
                "subjects" to subjects,
                "admissionFeeInr" to CoachingCurriculum.ADMISSION_FEE_INR,
                "paymentMode" to cleanMode,
                "upiIdPaidTo" to CoachingCurriculum.COACHING_UPI_ID,
                "paymentReference" to cleanRef,
                "status" to "CONFIRMED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveTestResult(
        quiz: QuizSet,
        correctCount: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/testResults"
        return try {
            val uid = requireUserId()
            val total = quiz.questions.size.coerceAtLeast(1)
            val safeCorrect = correctCount.coerceIn(0, total)
            val pct = ((safeCorrect * 100f) / total).toInt().coerceIn(0, 100)

            val docRef = userDoc(uid).collection("testResults").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "quizId" to quiz.id,
                "quizTitle" to quiz.title.take(120),
                "subject" to quiz.subject.take(60),
                "testType" to quiz.testType,
                "correctCount" to safeCorrect,
                "totalCount" to total,
                "percentage" to pct,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun recordFeePayment(
        studentName: String,
        className: String,
        monthLabel: String,
        amountInr: Int,
        paymentMode: String,
        referenceNote: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/feePayments"
        return try {
            val uid = requireUserId()
            val cleanStudent = studentName.trim()
            val cleanRef = referenceNote.trim()
            require(cleanStudent.length in 2..60) { "Enter a valid student name." }
            require(amountInr in 1..50000) { "Fee amount must be between ₹1 and ₹50,000." }
            require(cleanRef.length in 4..60) { "Enter a valid receipt/UPI reference (4–60 chars)." }

            val docRef = userDoc(uid).collection("feePayments").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "studentName" to cleanStudent,
                "className" to className,
                "monthLabel" to monthLabel.trim().take(30),
                "amountInr" to amountInr,
                "paymentMode" to paymentMode.trim().take(30),
                "referenceNote" to cleanRef,
                "status" to "RECORDED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitDoubt(
        subject: String,
        className: String,
        teacherName: String,
        questionText: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/doubts"
        return try {
            val uid = requireUserId()
            val cleanQuestion = questionText.trim()
            require(cleanQuestion.length in 5..500) { "Question must be 5–500 characters." }

            val docRef = userDoc(uid).collection("doubts").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "subject" to subject.trim().take(60),
                "className" to className.trim().take(30),
                "teacherName" to teacherName.trim().take(60),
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
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateDoubtStatus(
        doubtId: String,
        resolved: Boolean,
        studentNote: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/doubts/$doubtId"
        return try {
            val uid = requireUserId()
            require(doubtId.isNotBlank()) { "Missing doubt ID." }
            val docRef = userDoc(uid).collection("doubts").document(doubtId)
            docPath = docRef.path
            val updates = buildMap<String, Any> {
                put("status", if (resolved) "RESOLVED" else "OPEN")
                put("updatedAt", FieldValue.serverTimestamp())
                val trimmedNote = studentNote?.trim()
                if (!trimmedNote.isNullOrEmpty()) {
                    put("studentNote", trimmedNote.take(300))
                }
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteDoubt(doubtId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/doubts/$doubtId"
        return try {
            val uid = requireUserId()
            require(doubtId.isNotBlank()) { "Missing doubt ID." }
            val docRef = userDoc(uid).collection("doubts").document(doubtId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertStudyProgress(
        resourceId: String,
        resourceTitle: String,
        resourceType: String,
        subject: String,
        completed: Boolean,
        bookmarked: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/studyProgress/$resourceId"
        return try {
            val uid = requireUserId()
            require(resourceId.isNotBlank() && resourceId.length <= 80) { "Invalid resource ID." }
            require(resourceType in listOf("LIVE_CLASS", "VIDEO", "NOTE")) { "Invalid resource type." }
            val docRef = userDoc(uid).collection("studyProgress").document(resourceId)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "resourceId" to resourceId,
                    "resourceTitle" to resourceTitle.trim().take(140),
                    "resourceType" to resourceType,
                    "subject" to subject.trim().take(60),
                    "completed" to completed,
                    "bookmarked" to bookmarked,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "completed" to completed,
                        "bookmarked" to bookmarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
