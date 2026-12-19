package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdmissionRecord
import com.example.data.CoachingCurriculum
import com.example.data.CoachingRepository
import com.example.data.DoubtRecord
import com.example.data.FeePaymentRecord
import com.example.data.QuizSet
import com.example.data.StudentProfile
import com.example.data.StudyProgressRecord
import com.example.data.TestResultRecord
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MargdarshanViewModel(
    private val repository: CoachingRepository,
    val currentUserId: String,
    val initialDisplayName: String,
    val userEmail: String
) : ViewModel() {

    private fun <T> Flow<T>.asUiStateFlow(label: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.message ?: "Unable to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<StudentProfile?>> =
        repository.observeProfile(currentUserId).asUiStateFlow("profile")

    val admissionsState: StateFlow<UiState<List<AdmissionRecord>>> =
        repository.observeAdmissions(currentUserId).asUiStateFlow("admissions")

    val testResultsState: StateFlow<UiState<List<TestResultRecord>>> =
        repository.observeTestResults(currentUserId).asUiStateFlow("test results")

    val feePaymentsState: StateFlow<UiState<List<FeePaymentRecord>>> =
        repository.observeFeePayments(currentUserId).asUiStateFlow("fee payments")

    val doubtsState: StateFlow<UiState<List<DoubtRecord>>> =
        repository.observeDoubts(currentUserId).asUiStateFlow("doubts")

    val progressState: StateFlow<UiState<List<StudyProgressRecord>>> =
        repository.observeStudyProgress(currentUserId).asUiStateFlow("study progress")

    private val _selectedClassBand = MutableStateFlow("ALL")
    val selectedClassBand: StateFlow<String> = _selectedClassBand.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, initialDisplayName)
        }
    }

    fun selectClassBand(bandId: String) {
        _selectedClassBand.value = bandId
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun markNotificationRead(noticeId: String) {
        val current = (profileState.value as? UiState.Success)?.data
        val updatedRead = (current?.readNotificationIds ?: emptyList()) + noticeId
        viewModelScope.launch {
            repository.updateProfilePreferences(
                studentName = current?.studentName ?: initialDisplayName,
                className = current?.className ?: "Class 10",
                medium = current?.medium ?: "Hindi",
                readNotificationIds = updatedRead.distinct()
            )
        }
    }

    fun markAllNotificationsRead() {
        val current = (profileState.value as? UiState.Success)?.data
        val allIds = CoachingCurriculum.notices.map { it.id }
        viewModelScope.launch {
            val result = repository.updateProfilePreferences(
                studentName = current?.studentName ?: initialDisplayName,
                className = current?.className ?: "Class 10",
                medium = current?.medium ?: "Hindi",
                readNotificationIds = allIds
            )
            result.onSuccess { _snackbarMessage.value = "All notices marked as read." }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not update notices." }
        }
    }

    fun updateStudentProfile(studentName: String, className: String, medium: String) {
        val current = (profileState.value as? UiState.Success)?.data
        _isSubmitting.value = true
        viewModelScope.launch {
            val result = repository.updateProfilePreferences(
                studentName = studentName,
                className = className,
                medium = medium,
                readNotificationIds = current?.readNotificationIds ?: emptyList()
            )
            _isSubmitting.value = false
            result.onSuccess { _snackbarMessage.value = "Student profile updated!" }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not save profile." }
        }
    }

    fun submitAdmission(
        studentName: String,
        guardianName: String,
        phone: String,
        className: String,
        medium: String,
        subjects: List<String>,
        paymentReference: String,
        onSuccess: () -> Unit
    ) {
        _isSubmitting.value = true
        viewModelScope.launch {
            val result = repository.submitAdmission(
                studentName, guardianName, phone, className, medium, subjects, paymentReference
            )
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessage.value = "Admission saved! मात्र ₹99 ऑनलाइन नामांकन दर्ज हो गया।"
                onSuccess()
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Admission could not be saved."
            }
        }
    }

    fun updateAdmissionReference(admissionId: String, paymentReference: String) {
        _isSubmitting.value = true
        viewModelScope.launch {
            val result = repository.updateAdmissionReference(admissionId, paymentReference)
            _isSubmitting.value = false
            result.onSuccess { _snackbarMessage.value = "Admission payment reference updated." }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Update failed." }
        }
    }

    fun saveTestResult(quiz: QuizSet, correctCount: Int) {
        viewModelScope.launch {
            val result = repository.saveTestResult(quiz, correctCount)
            result.onSuccess {
                _snackbarMessage.value = "Result saved! Score: $correctCount/${quiz.questions.size}"
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Could not save test result."
            }
        }
    }

    fun recordFeePayment(
        studentName: String,
        className: String,
        monthLabel: String,
        amountInr: Int,
        paymentMode: String,
        referenceNote: String,
        onSuccess: () -> Unit
    ) {
        _isSubmitting.value = true
        viewModelScope.launch {
            val result = repository.recordFeePayment(
                studentName, className, monthLabel, amountInr, paymentMode, referenceNote
            )
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessage.value = "Fee receipt for $monthLabel (₹$amountInr) saved."
                onSuccess()
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Could not save fee record."
            }
        }
    }

    fun submitDoubt(
        subject: String,
        className: String,
        teacherName: String,
        questionText: String,
        onSuccess: () -> Unit
    ) {
        _isSubmitting.value = true
        viewModelScope.launch {
            val result = repository.submitDoubt(subject, className, teacherName, questionText)
            _isSubmitting.value = false
            result.onSuccess {
                _snackbarMessage.value = "Doubt sent to $teacherName!"
                onSuccess()
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Could not submit doubt."
            }
        }
    }

    fun toggleDoubtResolved(doubt: DoubtRecord) {
        viewModelScope.launch {
            val nextResolved = doubt.status != "RESOLVED"
            val result = repository.updateDoubtStatus(doubt.id, nextResolved)
            result.onSuccess {
                _snackbarMessage.value = if (nextResolved) "Doubt marked as resolved." else "Doubt reopened."
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Failed to update doubt."
            }
        }
    }

    fun addDoubtFollowUpNote(doubt: DoubtRecord, note: String) {
        viewModelScope.launch {
            val result = repository.updateDoubtStatus(
                doubtId = doubt.id,
                resolved = doubt.status == "RESOLVED",
                studentNote = note
            )
            result.onSuccess { _snackbarMessage.value = "Follow-up note saved." }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not save note." }
        }
    }

    fun deleteDoubt(doubtId: String) {
        viewModelScope.launch {
            val result = repository.deleteDoubt(doubtId)
            result.onSuccess { _snackbarMessage.value = "Doubt removed." }
                .onFailure { _snackbarMessage.value = it.localizedMessage ?: "Could not delete doubt." }
        }
    }

    fun toggleProgressBookmark(
        resourceId: String,
        resourceTitle: String,
        resourceType: String,
        subject: String,
        existing: StudyProgressRecord?
    ) {
        val nextBookmarked = !(existing?.bookmarked ?: false)
        viewModelScope.launch {
            val result = repository.upsertStudyProgress(
                resourceId = resourceId,
                resourceTitle = resourceTitle,
                resourceType = resourceType,
                subject = subject,
                completed = existing?.completed ?: false,
                bookmarked = nextBookmarked
            )
            result.onSuccess {
                _snackbarMessage.value = if (nextBookmarked) "Saved to bookmarks!" else "Removed from bookmarks."
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Could not update bookmark."
            }
        }
    }

    fun toggleProgressCompleted(
        resourceId: String,
        resourceTitle: String,
        resourceType: String,
        subject: String,
        existing: StudyProgressRecord?
    ) {
        val nextCompleted = !(existing?.completed ?: false)
        viewModelScope.launch {
            val result = repository.upsertStudyProgress(
                resourceId = resourceId,
                resourceTitle = resourceTitle,
                resourceType = resourceType,
                subject = subject,
                completed = nextCompleted,
                bookmarked = existing?.bookmarked ?: false
            )
            result.onSuccess {
                _snackbarMessage.value = if (nextCompleted) "Marked as completed!" else "Marked as incomplete."
            }.onFailure {
                _snackbarMessage.value = it.localizedMessage ?: "Could not update progress."
            }
        }
    }

    private companion object {
        const val TAG = "MargdarshanVM"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
