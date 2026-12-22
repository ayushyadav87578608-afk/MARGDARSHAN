package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.signOutUser
import com.example.data.CoachingCurriculum
import com.example.data.CoachingRepository
import com.example.data.QuizSet
import com.example.data.StudyMaterialItem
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
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.screens.TestsScreen
import com.example.ui.theme.MargdarshanTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(val tag: String, val labelRes: Int, val icon: ImageVector) {
    HOME("home", R.string.nav_home, Icons.Rounded.Home),
    LEARN("learn", R.string.nav_learn, Icons.Rounded.MenuBook),
    TESTS("tests", R.string.nav_tests, Icons.Rounded.Quiz),
    DOUBTS("doubts", R.string.nav_doubts, Icons.Rounded.Forum),
    ACCOUNT("dashboard", R.string.nav_dashboard, Icons.Rounded.AccountCircle)
}

private enum class OverlayScreen {
    ADMISSION,
    FEES,
    NOTICES,
    CLASSES_ROADMAP
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val dbId = getString(R.string.firestore_database_id)
        val firestore = FirebaseFirestore.getInstance(dbId)
        val repository = CoachingRepository(firestore)

        setContent {
            MargdarshanTheme {
                MargdarshanRoot(repository = repository)
            }
        }
    }
}

@Composable
private fun MargdarshanRoot(repository: CoachingRepository) {
    val auth = remember { Firebase.auth }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(auth.currentUser) }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUser = firebaseAuth.currentUser
        }
        auth.addAuthStateListener(listener)
        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = auth.currentUser
            }
        )
    } else {
        key(user.uid) {
            val viewModel: MargdarshanViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        MargdarshanViewModel(
                            repository = repository,
                            currentUserId = user.uid,
                            initialDisplayName = user.displayName ?: "Margdarshan Student",
                            userEmail = user.email.orEmpty()
                        )
                    }
                }
            )
            MargdarshanAppShell(viewModel = viewModel)
        }
    }
}

@Composable
private fun MargdarshanAppShell(viewModel: MargdarshanViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val admissionsState by viewModel.admissionsState.collectAsStateWithLifecycle()
    val testResultsState by viewModel.testResultsState.collectAsStateWithLifecycle()
    val feePaymentsState by viewModel.feePaymentsState.collectAsStateWithLifecycle()
    val doubtsState by viewModel.doubtsState.collectAsStateWithLifecycle()
    val progressState by viewModel.progressState.collectAsStateWithLifecycle()
    val selectedClassBand by viewModel.selectedClassBand.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val profile = (profileState as? UiState.Success)?.data
    val admissions = (admissionsState as? UiState.Success)?.data.orEmpty()
    val testResults = (testResultsState as? UiState.Success)?.data.orEmpty()
    val feePayments = (feePaymentsState as? UiState.Success)?.data.orEmpty()
    val doubts = (doubtsState as? UiState.Success)?.data.orEmpty()
    val progressRecords = (progressState as? UiState.Success)?.data.orEmpty()

    val studentName = profile?.studentName?.ifBlank { viewModel.initialDisplayName } ?: viewModel.initialDisplayName
    val studentClass = profile?.className?.ifBlank { "Class 10" } ?: "Class 10"
    val studentMedium = profile?.medium?.ifBlank { "Hindi" } ?: "Hindi"
    val readIds = profile?.readNotificationIds.orEmpty()
    val unreadNoticesCount = CoachingCurriculum.notices.count { it.id !in readIds }

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var learnTabIndex by remember { mutableIntStateOf(0) }
    var testsTabIndex by remember { mutableIntStateOf(0) }
    var activeQuiz by remember { mutableStateOf<QuizSet?>(null) }
    var preselectedDoubtTeacher by remember { mutableStateOf<String?>(null) }
    var overlayScreen by remember { mutableStateOf<OverlayScreen?>(null) }
    var activePdfMaterial by remember { mutableStateOf<StudyMaterialItem?>(null) }

    val progressById = remember(progressRecords) { progressRecords.associateBy { it.resourceId } }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp
        val showChrome = activePdfMaterial == null && overlayScreen == null && activeQuiz == null

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail && showChrome) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        MainTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = {
                                    activeTab = tab
                                    overlayScreen = null
                                    activeQuiz = null
                                },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_item_${tab.tag}")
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
                if (useRail && showChrome) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        MainTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = activeTab == tab,
                                onClick = {
                                    activeTab = tab
                                    overlayScreen = null
                                    activeQuiz = null
                                },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("rail_item_${tab.tag}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = if (useRail) 920.dp else 640.dp)

                    val pdfToShow = activePdfMaterial
                    when {
                        pdfToShow != null -> {
                            val record = progressById[pdfToShow.id]
                            PdfViewerScreen(
                                material = pdfToShow,
                                isCompleted = record?.completed == true,
                                isBookmarked = record?.bookmarked == true,
                                onToggleCompleted = {
                                    viewModel.toggleProgressCompleted(
                                        resourceId = pdfToShow.id,
                                        resourceTitle = pdfToShow.title,
                                        resourceType = "NOTE",
                                        subject = pdfToShow.subject,
                                        existing = record
                                    )
                                },
                                onToggleBookmark = {
                                    viewModel.toggleProgressBookmark(
                                        resourceId = pdfToShow.id,
                                        resourceTitle = pdfToShow.title,
                                        resourceType = "NOTE",
                                        subject = pdfToShow.subject,
                                        existing = record
                                    )
                                },
                                onBack = { activePdfMaterial = null },
                                modifier = contentModifier
                            )
                        }

                        overlayScreen == OverlayScreen.ADMISSION -> {
                            OnlineAdmissionScreen(
                                admissions = admissions,
                                defaultStudentName = studentName,
                                defaultClassName = studentClass,
                                defaultMedium = studentMedium,
                                isSubmitting = isSubmitting,
                                onSubmitAdmission = viewModel::submitAdmission,
                                onShowMessage = viewModel::showMessage,
                                onBack = { overlayScreen = null },
                                modifier = contentModifier,
                                onOpenMonthlyFees = { overlayScreen = OverlayScreen.FEES }
                            )
                        }

                        overlayScreen == OverlayScreen.FEES -> {
                            FeePaymentScreen(
                                feePayments = feePayments,
                                defaultStudentName = studentName,
                                defaultClassName = studentClass,
                                isSubmitting = isSubmitting,
                                onRecordFee = viewModel::recordFeePayment,
                                onShowMessage = viewModel::showMessage,
                                onBack = { overlayScreen = null },
                                modifier = contentModifier,
                                onOpenAdmission = { overlayScreen = OverlayScreen.ADMISSION }
                            )
                        }

                        overlayScreen == OverlayScreen.NOTICES -> {
                            NotificationsScreen(
                                readIds = readIds,
                                onMarkRead = viewModel::markNotificationRead,
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onOpenAdmission = { overlayScreen = OverlayScreen.ADMISSION },
                                onBack = { overlayScreen = null },
                                modifier = contentModifier
                            )
                        }

                        overlayScreen == OverlayScreen.CLASSES_ROADMAP -> {
                            ClassesRoadmapScreen(
                                onSelectClassBandAndLearn = { bandId ->
                                    viewModel.selectClassBand(bandId)
                                    learnTabIndex = 1
                                    overlayScreen = null
                                    activeTab = MainTab.LEARN
                                },
                                onOpenAdmission = { overlayScreen = OverlayScreen.ADMISSION },
                                onBack = { overlayScreen = null },
                                modifier = contentModifier
                            )
                        }

                        else -> {
                            when (activeTab) {
                                MainTab.HOME -> {
                                    HomeScreen(
                                        profile = profile,
                                        fallbackName = viewModel.initialDisplayName,
                                        selectedClassBand = selectedClassBand,
                                        unreadNoticesCount = unreadNoticesCount,
                                        onSelectClassBand = viewModel::selectClassBand,
                                        onOpenAdmission = { overlayScreen = OverlayScreen.ADMISSION },
                                        onOpenLearnTab = { idx ->
                                            learnTabIndex = idx
                                            activeTab = MainTab.LEARN
                                        },
                                        onOpenTestsTab = { idx ->
                                            testsTabIndex = idx
                                            activeQuiz = null
                                            activeTab = MainTab.TESTS
                                        },
                                        onStartQuiz = { quiz ->
                                            activeQuiz = quiz
                                            activeTab = MainTab.TESTS
                                        },
                                        onOpenDoubts = { teacher ->
                                            preselectedDoubtTeacher = teacher
                                            activeTab = MainTab.DOUBTS
                                        },
                                        onOpenFees = { overlayScreen = OverlayScreen.FEES },
                                        onOpenNotices = { overlayScreen = OverlayScreen.NOTICES },
                                        onOpenClassesRoadmap = { overlayScreen = OverlayScreen.CLASSES_ROADMAP },
                                        onOpenDashboard = { activeTab = MainTab.ACCOUNT },
                                        onOpenPdf = { item -> activePdfMaterial = item },
                                        modifier = contentModifier
                                    )
                                }

                                MainTab.LEARN -> {
                                    LearnScreen(
                                        selectedTab = learnTabIndex,
                                        onSelectTab = { learnTabIndex = it },
                                        selectedClassBand = selectedClassBand,
                                        onSelectClassBand = viewModel::selectClassBand,
                                        progressRecords = progressRecords,
                                        onToggleBookmark = viewModel::toggleProgressBookmark,
                                        onToggleCompleted = viewModel::toggleProgressCompleted,
                                        onAskTeacherDoubt = { teacher ->
                                            preselectedDoubtTeacher = teacher
                                            activeTab = MainTab.DOUBTS
                                        },
                                        onOpenPdf = { item -> activePdfMaterial = item },
                                        modifier = contentModifier
                                    )
                                }

                                MainTab.TESTS -> {
                                    TestsScreen(
                                        selectedTab = testsTabIndex,
                                        onSelectTab = { testsTabIndex = it },
                                        results = testResults,
                                        activeQuiz = activeQuiz,
                                        onStartQuiz = { activeQuiz = it },
                                        onCloseQuiz = { activeQuiz = null },
                                        onSaveResult = viewModel::saveTestResult,
                                        modifier = contentModifier
                                    )
                                }

                                MainTab.DOUBTS -> {
                                    DoubtsScreen(
                                        doubts = doubts,
                                        defaultClassName = studentClass,
                                        preselectedTeacher = preselectedDoubtTeacher,
                                        onClearPreselectedTeacher = { preselectedDoubtTeacher = null },
                                        isSubmitting = isSubmitting,
                                        onSubmitDoubt = viewModel::submitDoubt,
                                        onToggleResolved = viewModel::toggleDoubtResolved,
                                        onSaveNote = viewModel::addDoubtFollowUpNote,
                                        onDeleteDoubt = viewModel::deleteDoubt,
                                        modifier = contentModifier
                                    )
                                }

                                MainTab.ACCOUNT -> {
                                    DashboardScreen(
                                        profile = profile,
                                        fallbackName = viewModel.initialDisplayName,
                                        userEmail = viewModel.userEmail,
                                        admissions = admissions,
                                        testResults = testResults,
                                        feePayments = feePayments,
                                        doubts = doubts,
                                        progressRecords = progressRecords,
                                        unreadNoticesCount = unreadNoticesCount,
                                        onUpdateProfile = viewModel::updateStudentProfile,
                                        onOpenAdmission = { overlayScreen = OverlayScreen.ADMISSION },
                                        onOpenFees = { overlayScreen = OverlayScreen.FEES },
                                        onOpenNotices = { overlayScreen = OverlayScreen.NOTICES },
                                        onOpenClassesRoadmap = { overlayScreen = OverlayScreen.CLASSES_ROADMAP },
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
    }
}
