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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.components.HindiText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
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

@Composable
fun DashboardScreen(
    profile: StudentProfile?,
    fallbackName: String,
    userEmail: String,
    admissions: List<AdmissionRecord>,
    testResults: List<TestResultRecord>,
    feePayments: List<FeePaymentRecord>,
    doubts: List<DoubtRecord>,
    progressRecords: List<StudyProgressRecord>,
    unreadNoticesCount: Int,
    onUpdateProfile: (studentName: String, className: String, medium: String) -> Unit,
    onOpenAdmission: () -> Unit,
    onOpenFees: () -> Unit,
    onOpenNotices: () -> Unit,
    onOpenClassesRoadmap: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeName = profile?.studentName?.ifBlank { fallbackName } ?: fallbackName
    val activeClass = profile?.className?.ifBlank { "Class 10" } ?: "Class 10"
    val activeMedium = profile?.medium?.ifBlank { "Hindi" } ?: "Hindi"
    val rollNumber = profile?.rollNumber?.ifBlank { "MC-2026-NEW" } ?: "MC-2026-NEW"

    var showEditDialog by remember { mutableStateOf(false) }
    var editName by remember(activeName) { mutableStateOf(activeName) }
    var editClass by remember(activeClass) { mutableStateOf(activeClass) }
    var editMedium by remember(activeMedium) { mutableStateOf(activeMedium) }

    val completedCount = progressRecords.count { it.completed }
    val avgScore = if (testResults.isEmpty()) 0 else testResults.map { it.percentage }.average().toInt()
    val hasConfirmedAdmission = admissions.any { it.status == "CONFIRMED" && it.admissionFeeInr == 99 }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Student Profile Card
        item {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = NavyPrimary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SaffronBright),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = Color(0xFF0F1D36),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = activeName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$activeClass • $activeMedium Medium • Roll: $rollNumber",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SaffronBright
                                )
                                if (userEmail.isNotBlank()) {
                                    Text(
                                        text = userEmail,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f)
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    editName = activeName
                                    editClass = activeClass
                                    editMedium = activeMedium
                                    showEditDialog = true
                                }
                                .testTag("edit_profile_button")
                        ) {
                            Box(
                                modifier = Modifier.padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit student profile",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    StatusPill(
                        label = if (hasConfirmedAdmission) {
                            "Admission Confirmed • ₹99 Paid"
                        } else {
                            "Admission Pending • Pay ₹99 to Confirm"
                        },
                        containerColor = if (hasConfirmedAdmission) EmeraldContainer else SaffronContainer,
                        contentColor = if (hasConfirmedAdmission) OnEmeraldContainer else OnSaffronContainer
                    )
                }
            }
        }

        // Student Progress Metrics
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Student Dashboard",
                    subtitleHindi = "आपकी पढ़ाई एवं प्रदर्शन सारांश"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CoachingStatTile(
                        value = "${testResults.size}",
                        label = "Tests Taken",
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    CoachingStatTile(
                        value = "$avgScore%",
                        label = "Avg Score",
                        accentColor = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    CoachingStatTile(
                        value = "$completedCount",
                        label = "Lessons Done",
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CoachingStatTile(
                        value = "${admissions.size}",
                        label = "Admissions",
                        accentColor = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    CoachingStatTile(
                        value = "${feePayments.size}",
                        label = "Fee Receipts",
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    CoachingStatTile(
                        value = "${doubts.size}",
                        label = "Doubts Asked",
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Center Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Coaching Services",
                    subtitleHindi = "नामांकन, शुल्क, सूचनाएँ एवं कक्षा विवरण"
                )
                AccountActionRow(
                    icon = Icons.Rounded.Badge,
                    title = "Online Admission (₹99 UPI / QR)",
                    subtitle = if (hasConfirmedAdmission) "Confirmed • View receipt or apply for sibling" else "Pay ₹99 via BharatPe QR, PhonePe, GPay, Paytm",
                    badgeText = if (hasConfirmedAdmission) "PAID" else "₹99",
                    onClick = onOpenAdmission,
                    testTag = "account_admission_row"
                )
                AccountActionRow(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "Fee Payment & Receipts",
                    subtitle = "${feePayments.size} saved monthly fee receipts",
                    onClick = onOpenFees,
                    testTag = "account_fees_row"
                )
                AccountActionRow(
                    icon = Icons.Rounded.Campaign,
                    title = "Coaching Notices & Alerts",
                    subtitle = if (unreadNoticesCount > 0) "$unreadNoticesCount unread notices" else "All notices read",
                    badgeText = if (unreadNoticesCount > 0) unreadNoticesCount.toString() else null,
                    onClick = onOpenNotices,
                    testTag = "account_notices_row"
                )
                AccountActionRow(
                    icon = Icons.Rounded.MenuBook,
                    title = "All Classes (1–12) & Teachers",
                    subtitle = "Fee structure, batch timings & special preparation",
                    onClick = onOpenClassesRoadmap,
                    testTag = "account_classes_row"
                )
                AccountActionRow(
                    icon = Icons.Rounded.Call,
                    title = "Coaching Helpline & Support",
                    subtitle = "Call / Contact: +91 ${CoachingCurriculum.COACHING_PHONE_NUMBER}",
                    badgeText = "CALL",
                    onClick = { dialCoachingPhone(context) },
                    testTag = "account_helpline_row"
                )
            }
        }

        // Sign Out Button
        item {
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = LiveCrimson),
                border = BorderStroke(1.dp, LiveCrimson.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.sign_out))
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Update Student Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Student Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Class", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CoachingCurriculum.allClasses.forEach { cls ->
                            FilterChip(
                                selected = editClass == cls,
                                onClick = { editClass = cls },
                                label = { Text(cls) }
                            )
                        }
                    }
                    Text("Medium", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Hindi", "English", "Bilingual").forEach { med ->
                            FilterChip(
                                selected = editMedium == med,
                                onClick = { editMedium = med },
                                label = { Text(med) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.trim().length in 2..60) {
                            onUpdateProfile(editName.trim(), editClass, editMedium)
                            showEditDialog = false
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AccountActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag(testTag)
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
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!badgeText.isNullOrBlank()) {
                StatusPill(
                    label = badgeText,
                    containerColor = SaffronContainer,
                    contentColor = OnSaffronContainer
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun NotificationsScreen(
    readIds: List<String>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenAdmission: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Coaching Notices",
            subtitleHindi = "जरूरी सूचनाएँ एवं बैच अपडेट",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${CoachingCurriculum.notices.size} Announcements",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = onMarkAllRead) {
                        Text("Mark all read")
                    }
                }
            }

            items(CoachingCurriculum.notices, key = { it.id }) { notice ->
                val isRead = notice.id in readIds
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(
                        1.dp,
                        if (!isRead && notice.urgent) LiveCrimson.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .clickable { onMarkRead(notice.id) }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = if (!isRead) "${notice.category} • NEW" else notice.category,
                                containerColor = if (notice.urgent && !isRead) LiveCrimsonContainer else SaffronContainer,
                                contentColor = if (notice.urgent && !isRead) OnLiveCrimsonContainer else OnSaffronContainer
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRead) Icons.Rounded.CheckCircle else Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (isRead) EmeraldPrimary else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = notice.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        HindiText(
                            text = notice.title,
                            fontSize = 15f,
                            fontWeight = FontWeight.Bold
                        )
                        HindiText(
                            text = notice.body,
                            fontSize = 13f,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (notice.id == "notice_admission_99") {
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = onOpenAdmission,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Pay ₹99 & Confirm Admission")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClassesRoadmapScreen(
    onSelectClassBandAndLearn: (String) -> Unit,
    onOpenAdmission: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "All Classes (1–12)",
            subtitleHindi = "कक्षा 1 से 12 तक • हिंदी, गणित एवं सभी विषय",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(CoachingCurriculum.classBands, key = { it.id }) { band ->
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = band.label,
                                containerColor = SaffronContainer,
                                contentColor = OnSaffronContainer
                            )
                            Text(
                                text = "₹${band.monthlyFeeInr}/month",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        HindiText(
                            text = band.rangeHindi,
                            fontSize = 15f,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Focus: ${band.focusSubjects}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSelectClassBandAndLearn(band.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Study Material")
                            }
                            Button(
                                onClick = onOpenAdmission,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Join ₹99")
                            }
                        }
                    }
                }
            }
        }
    }
}
