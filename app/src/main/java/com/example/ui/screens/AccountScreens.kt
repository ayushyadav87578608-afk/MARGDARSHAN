package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayLesson
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdmissionRecord
import com.example.data.CoachingCurriculum
import com.example.data.DoubtRecord
import com.example.data.FeePaymentRecord
import com.example.data.StudentProfile
import com.example.data.StudyProgressRecord
import com.example.data.TestResultRecord
import com.example.ui.components.CoachingStatTile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HindiText
import com.example.ui.components.StatusPill
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LiveCrimsonContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnLiveCrimsonContainer
import com.example.ui.theme.OnSaffronContainer
import com.example.ui.theme.SaffronBright
import com.example.ui.theme.SaffronContainer
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun DashboardScreen(
    profile: StudentProfile?,
    fallbackName: String,
    userEmail: String,
    admissions: List<AdmissionRecord>,
    results: List<TestResultRecord>,
    doubts: List<DoubtRecord>,
    progress: List<StudyProgressRecord>,
    unreadNoticesCount: Int,
    onOpenAdmission: () -> Unit,
    onOpenFees: () -> Unit,
    onOpenNotices: () -> Unit,
    onOpenClassesRoadmap: () -> Unit,
    onUpdateClassPreference: (String, String, String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val studentName = profile?.studentName?.ifBlank { fallbackName } ?: fallbackName
    val currentClass = profile?.className ?: "Class 10"
    val rollNumber = profile?.rollNumber ?: "MC-2026-NEW"
    val avgScore = if (results.isEmpty()) "—" else "${results.map { it.percentage }.average().toInt()}%"
    val completedLessons = progress.count { it.completed }
    val openDoubts = doubts.count { it.status == "OPEN" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Student Profile Header
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = NavyPrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(SaffronBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = studentName.take(1).uppercase().ifBlank { "S" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = NavyPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = studentName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userEmail.ifBlank { "Margdarshan Student" },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(currentClass, Color.White.copy(alpha = 0.16f), Color.White)
                            StatusPill(rollNumber, SaffronBright, NavyPrimary)
                        }
                    }
                }
            }
        }

        // Student Dashboard KPIs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Student Dashboard", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CoachingStatTile("Tests Taken", results.size.toString(), Icons.Rounded.Star, MaterialTheme.colorScheme.secondary, SaffronContainer, Modifier.weight(1f))
                    CoachingStatTile("Avg Score", avgScore, Icons.Rounded.School, EmeraldPrimary, EmeraldContainer, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CoachingStatTile("Lessons Done", completedLessons.toString(), Icons.Rounded.PlayLesson, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f))
                    CoachingStatTile("Open Doubts", openDoubts.toString(), Icons.Rounded.Forum, LiveCrimson, LiveCrimsonContainer, Modifier.weight(1f))
                }
            }
        }

        // Preferred Class Quick Switch
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("My Enrolled Class (1–12)", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CoachingCurriculum.allClasses.forEach { cls ->
                            FilterChip(
                                selected = currentClass == cls,
                                onClick = {
                                    onUpdateClassPreference(studentName, cls, profile?.medium ?: "Hindi")
                                },
                                label = { Text(cls) }
                            )
                        }
                    }
                }
            }
        }

        // Menu Navigation Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DashboardMenuRow(
                    icon = Icons.Rounded.Badge,
                    title = "Online Admission (₹99)",
                    subtitle = if (admissions.isEmpty()) "मात्र ₹99 में ऑनलाइन नामांकन करें" else "${admissions.size} saved registration(s)",
                    onClick = onOpenAdmission
                )
                DashboardMenuRow(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "Online Fee Payment",
                    subtitle = "ऑनलाइन फीस जमा करें एवं रसीद देखें",
                    onClick = onOpenFees
                )
                DashboardMenuRow(
                    icon = Icons.Rounded.Campaign,
                    title = "Notifications & Notices",
                    subtitle = if (unreadNoticesCount > 0) "$unreadNoticesCount unread coaching notice(s)" else "All caught up",
                    badgeText = if (unreadNoticesCount > 0) unreadNoticesCount.toString() else null,
                    onClick = onOpenNotices
                )
                DashboardMenuRow(
                    icon = Icons.Rounded.MenuBook,
                    title = "All Classes (1–12) & Special Prep",
                    subtitle = "हिंदी, गणित एवं सभी विषयों का पाठ्यक्रम",
                    onClick = onOpenClassesRoadmap
                )
            }
        }

        // Sign Out
        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.sign_out))
            }
        }
    }
}

@Composable
private fun DashboardMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                HindiText(subtitle, fontSize = 12f, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (badgeText != null) {
                StatusPill(badgeText, LiveCrimsonContainer, OnLiveCrimsonContainer)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun OnlineAdmissionScreen(
    defaultStudentName: String,
    defaultClassName: String,
    admissions: List<AdmissionRecord>,
    isSubmitting: Boolean,
    onSubmitAdmission: (
        studentName: String, guardianName: String, phone: String,
        className: String, medium: String, subjects: List<String>, paymentRef: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var studentName by remember { mutableStateOf(defaultStudentName) }
    var guardianName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var className by remember { mutableStateOf(defaultClassName) }
    var medium by remember { mutableStateOf("Hindi") }
    var paymentRef by remember { mutableStateOf("") }
    val selectedSubjects = remember { mutableStateListOf("Hindi", "Mathematics") }

    val canSubmit = studentName.trim().length >= 2 &&
        guardianName.trim().length >= 2 &&
        phone.filter { it.isDigit() }.length == 10 &&
        selectedSubjects.isNotEmpty() && !isSubmitting

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SubScreenTopBar(
                title = "Online Admission",
                subtitleHindi = "मात्र ₹99 में ऑनलाइन नामांकन • Bhagwatpur, Supaul",
                onBack = onBack
            )
        }
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Admission Fee", style = MaterialTheme.typography.labelLarge, color = OnSaffronContainer)
                        Text(
                            text = stringResource(R.string.payment_disclaimer),
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSaffronContainer.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("₹99", style = MaterialTheme.typography.displaySmall, color = OnSaffronContainer)
                }
            }
        }
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { if (it.length <= 60) studentName = it },
                        label = { Text("Student Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admission_student_name")
                    )
                    OutlinedTextField(
                        value = guardianName,
                        onValueChange = { if (it.length <= 60) guardianName = it },
                        label = { Text("Father / Guardian Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admission_guardian_name")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { raw -> phone = raw.filter { it.isDigit() }.take(10) },
                        label = { Text("10-Digit Mobile Number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("admission_phone")
                    )
                    Text("Select Class (1–12)", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CoachingCurriculum.allClasses.forEach { cls ->
                            FilterChip(
                                selected = className == cls,
                                onClick = { className = cls },
                                label = { Text(cls) }
                            )
                        }
                    }
                    Text("Medium", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Hindi", "English").forEach { m ->
                            FilterChip(
                                selected = medium == m,
                                onClick = { medium = m },
                                label = { Text(m) }
                            )
                        }
                    }
                    Text("Subjects", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CoachingCurriculum.allSubjects.forEach { sub ->
                            val picked = selectedSubjects.contains(sub)
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    if (picked && selectedSubjects.size > 1) selectedSubjects.remove(sub)
                                    else if (!picked && selectedSubjects.size < 8) selectedSubjects.add(sub)
                                },
                                label = { Text(sub) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = paymentRef,
                        onValueChange = { if (it.length <= 80) paymentRef = it },
                        label = { Text("UPI / Receipt Reference (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSubmitAdmission(
                                studentName, guardianName, phone, className, medium,
                                selectedSubjects.toList(), paymentRef
                            ) {
                                guardianName = ""
                                phone = ""
                                paymentRef = ""
                            }
                        },
                        enabled = canSubmit,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admission_submit_button")
                    ) {
                        Text(if (isSubmitting) "Saving…" else "Submit Admission (₹99)")
                    }
                }
            }
        }
        if (admissions.isNotEmpty()) {
            item { Text("Saved Admission Slips", style = MaterialTheme.typography.titleMedium) }
            items(admissions.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }, key = { it.id.ifBlank { it.phone } }) { adm ->
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(adm.studentName, style = MaterialTheme.typography.titleSmall)
                            StatusPill(
                                if (adm.paymentStatus == "PAID_SUBMITTED") "₹99 Ref Saved" else "Registered ₹99",
                                EmeraldContainer, OnEmeraldContainer
                            )
                        }
                        Text("${adm.className} • ${adm.medium} Medium • +91 ${adm.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Guardian: ${adm.guardianName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Subjects: ${adm.subjects.joinToString(", ")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        if (adm.paymentReference.isNotBlank()) {
                            Text("Ref: ${adm.paymentReference}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeePaymentScreen(
    defaultStudentName: String,
    defaultClassName: String,
    payments: List<FeePaymentRecord>,
    isSubmitting: Boolean,
    onRecordPayment: (
        studentName: String, className: String, monthLabel: String,
        amountInr: Int, paymentMode: String, referenceNote: String, onSuccess: () -> Unit
    ) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var studentName by remember { mutableStateOf(defaultStudentName) }
    var className by remember { mutableStateOf(defaultClassName) }
    var monthLabel by remember { mutableStateOf("December 2026") }
    var amountText by remember { mutableStateOf("600") }
    var mode by remember { mutableStateOf("UPI") }
    var refNote by remember { mutableStateOf("") }

    val amountInt = amountText.toIntOrNull() ?: 0
    val canSubmit = studentName.trim().length >= 2 && amountInt in 1..50000 && !isSubmitting

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SubScreenTopBar(
                title = "Online Fee Payment",
                subtitleHindi = "ऑनलाइन फीस जमा करें एवं रसीद रिकॉर्ड रखें",
                onBack = onBack
            )
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CoachingCurriculum.classBands.forEach { band ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                amountText = band.monthlyFeeInr.toString()
                                className = band.classes.last()
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(band.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text("₹${band.monthlyFeeInr}/mo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Log Fee Payment Receipt", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = stringResource(R.string.payment_disclaimer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { if (it.length <= 60) studentName = it },
                        label = { Text("Student Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = monthLabel,
                        onValueChange = { if (it.length <= 40) monthLabel = it },
                        label = { Text("Fee Month (e.g. December 2026)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { raw -> amountText = raw.filter { it.isDigit() }.take(5) },
                        label = { Text("Amount (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().testTag("fee_amount_input")
                    )
                    Text("Payment Mode", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("UPI", "CARD", "NET_BANKING", "CASH_CENTER").forEach { m ->
                            FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m.replace("_", " ")) })
                        }
                    }
                    OutlinedTextField(
                        value = refNote,
                        onValueChange = { if (it.length <= 80) refNote = it },
                        label = { Text("UTR / Receipt Note") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onRecordPayment(studentName, className, monthLabel, amountInt, mode, refNote) {
                                refNote = ""
                            }
                        },
                        enabled = canSubmit,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("fee_submit_button")
                    ) {
                        Text(if (isSubmitting) "Saving…" else "Save Fee Receipt (₹$amountInt)")
                    }
                }
            }
        }
        item { Text("Payment History", style = MaterialTheme.typography.titleMedium) }
        if (payments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.ReceiptLong,
                    title = "No fee receipts recorded yet",
                    description = "Save your monthly tuition fee payment references here to keep an organized ledger."
                )
            }
        } else {
            val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            items(payments.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }, key = { it.id.ifBlank { "${it.monthLabel}_${it.amountInr}" } }) { p ->
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("${p.monthLabel} • ${p.className}", style = MaterialTheme.typography.titleSmall)
                            Text("${p.paymentMode.replace("_", " ")} • ${fmt.format((p.createdAt ?: Timestamp.now()).toDate())}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (p.referenceNote.isNotBlank()) {
                                Text("Ref: ${p.referenceNote}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("₹${p.amountInr}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            StatusPill(p.status, EmeraldContainer, OnEmeraldContainer)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    readIds: List<String>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SubScreenTopBar(
                title = "Notifications",
                subtitleHindi = "जरूरी सूचनाएँ एवं बैच अपडेट",
                onBack = onBack,
                trailing = {
                    TextButton(onClick = onMarkAllRead) { Text("Mark all read") }
                }
            )
        }
        items(CoachingCurriculum.notices, key = { it.id }) { notice ->
            val isRead = readIds.contains(notice.id)
            Surface(
                shape = MaterialTheme.shapes.large,
                color = if (isRead) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, if (notice.urgent && !isRead) LiveCrimson.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable { if (!isRead) onMarkRead(notice.id) }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(
                            notice.category,
                            if (notice.urgent) LiveCrimsonContainer else MaterialTheme.colorScheme.primaryContainer,
                            if (notice.urgent) OnLiveCrimsonContainer else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (isRead) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(14.dp))
                            }
                            Text(notice.dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    HindiText(notice.title, fontSize = 15f, fontWeight = FontWeight.SemiBold)
                    HindiText(notice.body, fontSize = 13f, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
fun ClassesRoadmapScreen(
    onOpenAdmission: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SubScreenTopBar(
                title = "All Classes (1–12)",
                subtitleHindi = "हिंदी, गणित एवं सभी विषयों की विशेष तैयारी",
                onBack = onBack
            )
        }
        items(CoachingCurriculum.classBands, key = { it.id }) { band ->
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(band.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        StatusPill("₹${band.monthlyFeeInr}/month", SaffronContainer, OnSaffronContainer)
                    }
                    HindiText(band.rangeHindi, fontSize = 13f, color = MaterialTheme.colorScheme.secondary)
                    Text(band.focusSubjects, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Button(
                onClick = onOpenAdmission,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Enroll Now – Online Admission ₹99")
            }
        }
    }
}

@Composable
private fun SubScreenTopBar(
    title: String,
    subtitleHindi: String,
    onBack: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            HindiText(subtitleHindi, fontSize = 12f, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Normal)
        }
        trailing?.invoke()
    }
}
