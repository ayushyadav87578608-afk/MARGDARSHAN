package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.CoachingCurriculum
import com.example.data.CoachingRepository
import com.example.data.QuizSet
import com.example.data.UiState
import com.example.ui.MargdarshanViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClassesRoadmapScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DoubtsScreen
import com.example.ui.screens.FeePaymentScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OnlineAdmissionScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.theme.MargdarshanTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MargdarshanTheme {
                MargdarshanAppRoot()
            }
        }
    }
}

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    LEARN("Learn", Icons.Rounded.PlayCircle, Icons.Outlined.PlayCircle, "nav_learn"),
    TESTS("Tests", Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_tests"),
    DOUBTS("Doubts", Icons.Rounded.Forum, Icons.Outlined.Forum, "nav_doubts"),
    ACCOUNT("Account", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_account")
}

private sealed interface OverlayDestination {
    data object Admission : OverlayDestination
    data object Fees : OverlayDestination
    data object Notices : OverlayDestination
    data object ClassesRoadmap : OverlayDestination
}

@Composable
private fun MargdarshanAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            val viewModel: MargdarshanViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        MargdarshanViewModel(
                            repository = CoachingRepository(db),
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName.orEmpty().ifBlank { "Student" },
                            userEmail = user.email.orEmpty()
                        )
                    }
                }
            )
            MargdarshanShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun MargdarshanShell(viewModel: MargdarshanViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val admissionsState by viewModel.admissionsState.collectAsStateWithLifecycle()
    val testResultsState by viewModel.testResultsState.collectAsStateWithLifecycle()
    val feePaymentsState by viewModel.feePaymentsState.collectAsStateWithLifecycle()
    val doubtsState by viewModel.doubtsState.collectAsStateWithLifecycle()
    val progressState by viewModel.progressState.collectAsStateWithLifecycle()
    val selectedClassBand by viewModel.selectedClassBand.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val admissions = (admissionsState as? UiState.Success)?.data ?: emptyList()
    val results = (testResultsState as? UiState.Success)?.data ?: emptyList()
    val payments = (feePaymentsState as? UiState.Success)?.data ?: emptyList()
    val doubts = (doubtsState as? UiState.Success)?.data ?: emptyList()
    val progress = (progressState as? UiState.Success)?.data ?: emptyList()

    val readNoticeIds = profile?.readNotificationIds ?: emptyList()
    val unreadNoticesCount = CoachingCurriculum.notices.count { !readNoticeIds.contains(it.id) }

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var learnSubTab by remember { mutableIntStateOf(0) }
    var testsSubTab by remember { mutableIntStateOf(0) }
    var activeQuiz by remember { mutableStateOf<QuizSet?>(null) }
    var preselectedDoubtTeacher by remember { mutableStateOf<String?>(null) }
    var overlay by remember { mutableStateOf<OverlayDestination?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val openDoubtsForTeacher: (String?) -> Unit = { teacher ->
        overlay = null
        activeQuiz = null
        preselectedDoubtTeacher = teacher
        activeTab = MainTab.DOUBTS
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedWidth = maxWidth >= 840.dp
        val showChrome = overlay == null && activeQuiz == null

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showChrome && !isExpandedWidth) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    activeQuiz = null
                                    overlay = null
                                    activeTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && isExpandedWidth) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    activeQuiz = null
                                    overlay = null
                                    activeTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier.widthIn(max = 820.dp)
                    val currentOverlay = overlay
                    if (currentOverlay != null) {
                        when (currentOverlay) {
                            OverlayDestination.Admission -> OnlineAdmissionScreen(
                                defaultStudentName = profile?.studentName ?: viewModel.initialDisplayName,
                                defaultClassName = profile?.className ?: "Class 10",
                                admissions = admissions,
                                isSubmitting = isSubmitting,
                                onSubmitAdmission = viewModel::submitAdmission,
                                onBack = { overlay = null },
                                modifier = contentModifier
                            )
                            OverlayDestination.Fees -> FeePaymentScreen(
                                defaultStudentName = profile?.studentName ?: viewModel.initialDisplayName,
                                defaultClassName = profile?.className ?: "Class 10",
                                payments = payments,
                                isSubmitting = isSubmitting,
                                onRecordPayment = viewModel::recordFeePayment,
                                onBack = { overlay = null },
                                modifier = contentModifier
                            )
                            OverlayDestination.Notices -> NotificationsScreen(
                                readIds = readNoticeIds,
                                onMarkRead = viewModel::markNotificationRead,
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onBack = { overlay = null },
                                modifier = contentModifier
                            )
                            OverlayDestination.ClassesRoadmap -> ClassesRoadmapScreen(
                                onOpenAdmission = { overlay = OverlayDestination.Admission },
                                onBack = { overlay = null },
                                modifier = contentModifier
                            )
                        }
                    } else {
                        when (activeTab) {
                            MainTab.HOME -> HomeScreen(
                                profile = profile,
                                fallbackName = viewModel.initialDisplayName,
                                selectedClassBand = selectedClassBand,
                                unreadNoticesCount = unreadNoticesCount,
                                onSelectClassBand = viewModel::selectClassBand,
                                onOpenAdmission = { overlay = OverlayDestination.Admission },
                                onOpenLearnTab = { tabIdx ->
                                    learnSubTab = tabIdx
                                    activeTab = MainTab.LEARN
                                },
                                onOpenTestsTab = { tabIdx ->
                                    testsSubTab = tabIdx
                                    activeTab = MainTab.TESTS
                                },
                                onStartQuiz = { quiz ->
                                    activeQuiz = quiz
                                    activeTab = MainTab.TESTS
                                },
                                onOpenDoubts = openDoubtsForTeacher,
                                onOpenFees = { overlay = OverlayDestination.Fees },
                                onOpenNotices = { overlay = OverlayDestination.Notices },
                                onOpenClassesRoadmap = { overlay = OverlayDestination.ClassesRoadmap },
                                onOpenDashboard = { activeTab = MainTab.ACCOUNT },
                                modifier = contentModifier
                            )
                            MainTab.LEARN -> LearnScreen(
                                selectedTab = learnSubTab,
                                onSelectTab = { learnSubTab = it },
                                selectedClassBand = selectedClassBand,
                                onSelectClassBand = viewModel::selectClassBand,
                                progressRecords = progress,
                                onToggleBookmark = viewModel::toggleProgressBookmark,
                                onToggleCompleted = viewModel::toggleProgressCompleted,
                                onAskTeacherDoubt = openDoubtsForTeacher,
                                modifier = contentModifier
                            )
                            MainTab.TESTS -> TestsScreen(
                                selectedTab = testsSubTab,
                                onSelectTab = { testsSubTab = it },
                                results = results,
                                activeQuiz = activeQuiz,
                                onStartQuiz = { activeQuiz = it },
                                onCloseQuiz = { activeQuiz = null },
                                onSaveResult = viewModel::saveTestResult,
                                modifier = contentModifier
                            )
                            MainTab.DOUBTS -> DoubtsScreen(
                                doubts = doubts,
                                defaultClassName = profile?.className ?: "Class 10",
                                preselectedTeacher = preselectedDoubtTeacher,
                                onClearPreselectedTeacher = { preselectedDoubtTeacher = null },
                                isSubmitting = isSubmitting,
                                onSubmitDoubt = viewModel::submitDoubt,
                                onToggleResolved = viewModel::toggleDoubtResolved,
                                onSaveNote = viewModel::addDoubtFollowUpNote,
                                onDeleteDoubt = viewModel::deleteDoubt,
                                modifier = contentModifier
                            )
                            MainTab.ACCOUNT -> DashboardScreen(
                                profile = profile,
                                fallbackName = viewModel.initialDisplayName,
                                userEmail = viewModel.userEmail,
                                admissions = admissions,
                                results = results,
                                doubts = doubts,
                                progress = progress,
                                unreadNoticesCount = unreadNoticesCount,
                                onOpenAdmission = { overlay = OverlayDestination.Admission },
                                onOpenFees = { overlay = OverlayDestination.Fees },
                                onOpenNotices = { overlay = OverlayDestination.Notices },
                                onOpenClassesRoadmap = { overlay = OverlayDestination.ClassesRoadmap },
                                onUpdateClassPreference = viewModel::updateStudentProfile,
                                onSignOut = {
                                    signOutUser(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    )
                                },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
}
