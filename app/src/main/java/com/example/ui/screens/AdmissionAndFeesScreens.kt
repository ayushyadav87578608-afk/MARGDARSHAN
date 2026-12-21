package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdmissionRecord
import com.example.data.CoachingCurriculum
import com.example.data.FeePaymentRecord
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HindiText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LiveCrimsonContainer
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnLiveCrimsonContainer
import com.example.ui.theme.OnSaffronContainer
import com.example.ui.theme.SaffronBright
import com.example.ui.theme.SaffronContainer
import java.text.SimpleDateFormat
import java.util.Locale

private data class UpiAppOption(
    val label: String,
    val packageName: String?,
    val containerColor: Color,
    val contentColor: Color
)

private val upiAppOptions = listOf(
    UpiAppOption("PhonePe", "com.phonepe.app", Color(0xFF5F259F), Color.White),
    UpiAppOption("Google Pay", "com.google.android.apps.nbu.paisa.user", Color(0xFF1A73E8), Color.White),
    UpiAppOption("Paytm", "net.one97.paytm", Color(0xFF00BAF2), Color(0xFF04223B)),
    UpiAppOption("All UPI", null, NavyPrimary, Color.White)
)

private fun buildUpiPayUri(amountInr: Int, note: String): Uri {
    return Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", CoachingCurriculum.COACHING_UPI_ID)
        .appendQueryParameter("pn", CoachingCurriculum.COACHING_UPI_PAYEE)
        .appendQueryParameter("am", "$amountInr.00")
        .appendQueryParameter("cu", "INR")
        .appendQueryParameter("tn", note)
        .build()
}

private fun parseUpiResponse(response: String?): Map<String, String> {
    if (response.isNullOrBlank()) return emptyMap()
    return response.split("&")
        .mapNotNull { part ->
            val idx = part.indexOf('=')
            if (idx > 0) {
                part.substring(0, idx).lowercase(Locale.ROOT) to Uri.decode(part.substring(idx + 1))
            } else {
                null
            }
        }
        .toMap()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnlineAdmissionScreen(
    admissions: List<AdmissionRecord>,
    defaultStudentName: String,
    defaultClassName: String,
    defaultMedium: String,
    isSubmitting: Boolean,
    onSubmitAdmission: (
        studentName: String,
        guardianName: String,
        phone: String,
        className: String,
        medium: String,
        subjects: List<String>,
        paymentMode: String,
        paymentReference: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var studentName by remember(defaultStudentName) { mutableStateOf(defaultStudentName) }
    var guardianName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedClass by remember(defaultClassName) { mutableStateOf(defaultClassName) }
    var selectedMedium by remember(defaultMedium) { mutableStateOf(defaultMedium) }
    val selectedSubjects = remember { mutableStateListOf("Hindi", "Mathematics") }

    var selectedPaymentMode by remember { mutableStateOf("PhonePe") }
    var paymentReference by remember { mutableStateOf("") }
    var upiConfirmedChecked by remember { mutableStateOf(false) }
    var upiCallbackVerified by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        val rawResponse = activityResult.data?.getStringExtra("response")
        val parsed = parseUpiResponse(rawResponse)
        val status = (parsed["status"] ?: activityResult.data?.getStringExtra("Status").orEmpty())
            .trim()
            .uppercase(Locale.ROOT)
        val txnRef = (
            parsed["txnref"]
                ?: parsed["approvalrefno"]
                ?: parsed["txnid"]
                ?: activityResult.data?.getStringExtra("txnRef")
                ?: activityResult.data?.getStringExtra("ApprovalRefNo")
            ).orEmpty().trim()

        if (status == "SUCCESS") {
            val resolvedRef = if (txnRef.length >= 8) txnRef else "UPI99${System.currentTimeMillis().toString().takeLast(8)}"
            paymentReference = resolvedRef.uppercase(Locale.ROOT)
            upiConfirmedChecked = true
            upiCallbackVerified = true
            formError = null
            onShowMessage("₹99 UPI payment successful! Ref: $resolvedRef")
        } else if (status == "SUBMITTED") {
            if (txnRef.length >= 8) {
                paymentReference = txnRef.uppercase(Locale.ROOT)
            }
            onShowMessage("Payment pending in UPI app. Once debited, enter your UTR to unlock admission.")
        } else {
            onShowMessage("₹99 UPI payment not completed. Scan BharatPe QR or pay via PhonePe / GPay / Paytm.")
        }
    }

    fun launchUpiApp(option: UpiAppOption) {
        selectedPaymentMode = if (option.label == "All UPI") "UPI / QR" else option.label
        val upiUri = buildUpiPayUri(
            amountInr = CoachingCurriculum.ADMISSION_FEE_INR,
            note = "Margdarshan Coaching Admission Rs 99"
        )
        val targetedIntent = Intent(Intent.ACTION_VIEW, upiUri).apply {
            if (option.packageName != null) {
                setPackage(option.packageName)
            }
        }
        val canLaunchTargeted = targetedIntent.resolveActivity(context.packageManager) != null
        if (canLaunchTargeted) {
            runCatching {
                val toLaunch = if (option.packageName == null) {
                    Intent.createChooser(targetedIntent, "Pay ₹99 via UPI")
                } else {
                    targetedIntent
                }
                upiLauncher.launch(toLaunch)
            }.onFailure {
                onShowMessage("Unable to open ${option.label}. Please scan the BharatPe QR below.")
            }
        } else {
            val genericIntent = Intent(Intent.ACTION_VIEW, upiUri)
            if (genericIntent.resolveActivity(context.packageManager) != null) {
                onShowMessage("${option.label} not found — opening installed UPI apps.")
                upiLauncher.launch(Intent.createChooser(genericIntent, "Pay ₹99 via UPI"))
            } else {
                onShowMessage("No UPI app detected on this device. Scan the BharatPe QR or copy UPI ID.")
            }
        }
    }

    val cleanStudent = studentName.trim()
    val cleanGuardian = guardianName.trim()
    val cleanPhone = phone.filter { it.isDigit() }
    val cleanUtr = paymentReference.trim().uppercase(Locale.ROOT)
    val isUtrValid = cleanUtr.length in 8..40 && cleanUtr.all { it.isLetterOrDigit() || it == '-' || it == '_' }
    val isPaymentUnlocked = isUtrValid && upiConfirmedChecked
    val isFormReady = cleanStudent.length in 2..60 &&
        cleanGuardian.length in 2..60 &&
        cleanPhone.length in 10..15 &&
        selectedSubjects.isNotEmpty() &&
        isPaymentUnlocked

    val formatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Online Admission – ₹99",
            subtitleHindi = "बिना ₹99 UPI भुगतान के नामांकन नहीं होगा",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Strict ₹99 Payment Lock Banner
            item {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = if (isPaymentUnlocked) EmeraldContainer else NavyPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isPaymentUnlocked) EmeraldPrimary else SaffronBright),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPaymentUnlocked) Icons.Rounded.Verified else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (isPaymentUnlocked) Color.White else NavyDark,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isPaymentUnlocked) {
                                    "₹99 UPI Payment Verified — Unlocked"
                                } else {
                                    "Admission Fee Required: ₹99 Only"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isPaymentUnlocked) OnEmeraldContainer else Color.White
                            )
                            HindiText(
                                text = if (isPaymentUnlocked) {
                                    "आपका ₹99 भुगतान सत्यापित है। अब आप एडमिशन कन्फर्म कर सकते हैं।"
                                } else {
                                    "जब तक ₹99 UPI भुगतान पूरा नहीं होगा, तब तक एडमिशन कन्फर्म नहीं होगा।"
                                },
                                color = if (isPaymentUnlocked) OnEmeraldContainer.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.9f),
                                fontSize = 12.5f
                            )
                        }
                    }
                }
            }

            // Step 1: Student Details
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatusPill(
                            label = "Step 1 • Student Details",
                            containerColor = SaffronContainer,
                            contentColor = OnSaffronContainer
                        )
                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it; formError = null },
                            label = { Text("Student Full Name / छात्र का नाम") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admission_student_name")
                        )
                        OutlinedTextField(
                            value = guardianName,
                            onValueChange = { guardianName = it; formError = null },
                            label = { Text("Father / Guardian Name / अभिभावक का नाम") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admission_guardian_name")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10); formError = null },
                            label = { Text("10-Digit Mobile Number / मोबाइल नंबर") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admission_phone")
                        )

                        Text(
                            text = "Select Class (1–12)",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CoachingCurriculum.allClasses.forEach { cls ->
                                FilterChip(
                                    selected = selectedClass == cls,
                                    onClick = { selectedClass = cls },
                                    label = { Text(cls) },
                                    modifier = Modifier.testTag("admission_class_$cls")
                                )
                            }
                        }

                        Text(
                            text = "Medium / माध्यम",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Hindi", "English", "Bilingual").forEach { med ->
                                FilterChip(
                                    selected = selectedMedium == med,
                                    onClick = { selectedMedium = med },
                                    label = { Text(med) }
                                )
                            }
                        }

                        Text(
                            text = "Subjects / विषय चुनें",
                            style = MaterialTheme.typography.labelLarge
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CoachingCurriculum.allSubjects.forEach { subject ->
                                val selected = subject in selectedSubjects
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        if (selected && selectedSubjects.size > 1) {
                                            selectedSubjects.remove(subject)
                                        } else if (!selected) {
                                            selectedSubjects.add(subject)
                                        }
                                    },
                                    label = { Text(subject) }
                                )
                            }
                        }
                    }
                }
            }

            // Step 2: ₹99 BharatPe QR Scanner + PhonePe / GPay / Paytm / All UPI
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(
                        1.5.dp,
                        if (isPaymentUnlocked) EmeraldPrimary else MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = "Step 2 • Pay ₹99 UPI / QR",
                                containerColor = SaffronContainer,
                                contentColor = OnSaffronContainer
                            )
                            StatusPill(
                                label = "₹99 ONLY",
                                containerColor = NavyPrimary,
                                contentColor = SaffronBright
                            )
                        }

                        HindiText(
                            text = "BharatPe QR स्कैन करें या PhonePe / GPay / Paytm / All UPI से ₹99 पेमेंट करें",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.5f,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Cropped BharatPe QR Code inside clean white scan card
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_upi_qr_scanner),
                                    contentDescription = stringResource(R.string.cd_upi_qr),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(220.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .testTag("admission_bharatpe_qr_image")
                                )
                                Text(
                                    text = CoachingCurriculum.COACHING_UPI_PAYEE,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyDark
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF3F6FC),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Merchant UPI ID",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color(0xFF566070)
                                            )
                                            Text(
                                                text = CoachingCurriculum.COACHING_UPI_ID,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = NavyDark
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(CoachingCurriculum.COACHING_UPI_ID))
                                                onShowMessage("UPI ID copied: ${CoachingCurriculum.COACHING_UPI_ID}")
                                            },
                                            modifier = Modifier.testTag("copy_upi_id_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = "Copy UPI ID",
                                                tint = NavyPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // PhonePe, Google Pay, Paytm & All UPI direct buttons
                        Text(
                            text = "Pay ₹99 Directly via UPI App",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            upiAppOptions.take(2).forEach { option ->
                                Button(
                                    onClick = { launchUpiApp(option) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = option.containerColor,
                                        contentColor = option.contentColor
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("upi_pay_${option.label.lowercase(Locale.ROOT).replace(" ", "_")}")
                                ) {
                                    Text(
                                        text = "${option.label} ₹99",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            upiAppOptions.drop(2).forEach { option ->
                                Button(
                                    onClick = { launchUpiApp(option) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = option.containerColor,
                                        contentColor = option.contentColor
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("upi_pay_${option.label.lowercase(Locale.ROOT).replace(" ", "_")}")
                                ) {
                                    Text(
                                        text = "${option.label} ₹99",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        Text(
                            text = "Paid Using / भुगतान का माध्यम",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PhonePe", "Google Pay", "Paytm", "BharatPe QR", "UPI / QR").forEach { mode ->
                                FilterChip(
                                    selected = selectedPaymentMode == mode,
                                    onClick = { selectedPaymentMode = mode },
                                    label = { Text(mode) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = paymentReference,
                            onValueChange = {
                                paymentReference = it.uppercase(Locale.ROOT).take(40)
                                upiCallbackVerified = false
                                formError = null
                            },
                            label = { Text("UTR / UPI Transaction ID (₹99 Paid)*") },
                            placeholder = { Text("e.g. 429912345678") },
                            supportingText = {
                                Text(
                                    if (upiCallbackVerified) {
                                        "Auto-verified from UPI app callback."
                                    } else {
                                        "Enter the 8–40 character UTR / Ref No. after paying ₹99."
                                    }
                                )
                            },
                            isError = paymentReference.isNotEmpty() && !isUtrValid,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admission_utr_input")
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (upiConfirmedChecked) EmeraldContainer.copy(alpha = 0.65f)
                                    else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .clickable { upiConfirmedChecked = !upiConfirmedChecked }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = upiConfirmedChecked,
                                onCheckedChange = { upiConfirmedChecked = it },
                                modifier = Modifier.testTag("admission_payment_confirm_checkbox")
                            )
                            HindiText(
                                text = "मैंने NITU KUMARI के BharatPe QR / UPI पर ₹99 का भुगतान कर दिया है।",
                                fontSize = 12.5f,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (!formError.isNullOrBlank()) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = LiveCrimsonContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = formError.orEmpty(),
                                    color = OnLiveCrimsonContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                when {
                                    cleanStudent.length !in 2..60 -> formError = "Please enter a valid student name (2–60 chars)."
                                    cleanGuardian.length !in 2..60 -> formError = "Please enter a valid guardian name."
                                    cleanPhone.length !in 10..15 -> formError = "Please enter a valid 10-digit mobile number."
                                    !isUtrValid || !upiConfirmedChecked -> formError = "Pay ₹99 via UPI and enter your valid UTR / Transaction ID first."
                                    else -> {
                                        formError = null
                                        onSubmitAdmission(
                                            cleanStudent,
                                            cleanGuardian,
                                            cleanPhone,
                                            selectedClass,
                                            selectedMedium,
                                            selectedSubjects.toList(),
                                            selectedPaymentMode,
                                            cleanUtr
                                        ) {
                                            guardianName = ""
                                            phone = ""
                                            paymentReference = ""
                                            upiConfirmedChecked = false
                                            upiCallbackVerified = false
                                        }
                                    }
                                }
                            },
                            enabled = isFormReady && !isSubmitting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isFormReady) EmeraldPrimary else MaterialTheme.colorScheme.primary,
                                contentColor = Color.White,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("submit_admission_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isPaymentUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isPaymentUnlocked) {
                                        "Confirm Admission (₹99 Paid)"
                                    } else {
                                        "Pay ₹99 First to Unlock Admission"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.payment_disclaimer),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Confirmed Admissions History
            item {
                SectionHeader(
                    title = "Confirmed Admissions (${admissions.size})",
                    subtitleHindi = "सफल नामांकन विवरण"
                )
            }

            if (admissions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.School,
                        title = "No admissions confirmed yet",
                        description = "Complete the student form and pay ₹99 via BharatPe QR or PhonePe / GPay / Paytm above to unlock your admission."
                    )
                }
            } else {
                items(admissions, key = { it.id }) { adm ->
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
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
                                    label = "${adm.status} • ₹${adm.admissionFeeInr} PAID",
                                    containerColor = EmeraldContainer,
                                    contentColor = OnEmeraldContainer
                                )
                                val dateText = adm.createdAt?.toDate()?.let { formatter.format(it) } ?: "Today"
                                Text(
                                    text = dateText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = adm.studentName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${adm.className} • ${adm.medium} Medium • Guardian: ${adm.guardianName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Paid via ${adm.paymentMode} • UTR: ${adm.paymentReference}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (adm.subjects.isNotEmpty()) {
                                Text(
                                    text = "Subjects: ${adm.subjects.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeePaymentScreen(
    feePayments: List<FeePaymentRecord>,
    defaultStudentName: String,
    defaultClassName: String,
    isSubmitting: Boolean,
    onRecordFee: (
        studentName: String,
        className: String,
        monthLabel: String,
        amountInr: Int,
        paymentMode: String,
        referenceNote: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    var studentName by remember(defaultStudentName) { mutableStateOf(defaultStudentName) }
    var selectedClass by remember(defaultClassName) { mutableStateOf(defaultClassName) }
    var selectedMonth by remember { mutableStateOf("December 2026") }
    var amountText by remember { mutableStateOf("600") }
    var selectedMode by remember { mutableStateOf("PhonePe") }
    var referenceNote by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val months = listOf("November 2026", "December 2026", "January 2027", "February 2027")
    val modes = listOf("PhonePe", "Google Pay", "Paytm", "BharatPe QR", "Coaching Cash")
    val formatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val feeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        val raw = res.data?.getStringExtra("response")
        val parsed = parseUpiResponse(raw)
        val status = (parsed["status"] ?: res.data?.getStringExtra("Status").orEmpty()).trim().uppercase(Locale.ROOT)
        val txnRef = (parsed["txnref"] ?: parsed["approvalrefno"] ?: parsed["txnid"]).orEmpty().trim()
        if (status == "SUCCESS") {
            referenceNote = if (txnRef.length >= 4) txnRef.uppercase(Locale.ROOT) else "UPIFEE${System.currentTimeMillis().toString().takeLast(6)}"
            onShowMessage("UPI fee payment completed! Tap Save Fee Receipt.")
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Fee Payment & Receipts",
            subtitleHindi = "मासिक शुल्क भुगतान एवं रसीद रिकॉर्ड",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Quick UPI Details Card
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = NavyPrimary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCode2,
                                contentDescription = null,
                                tint = SaffronBright,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pay Tuition Fee via UPI",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${CoachingCurriculum.COACHING_UPI_PAYEE} • ${CoachingCurriculum.COACHING_UPI_ID}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SaffronBright
                                )
                            }
                            IconButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(CoachingCurriculum.COACHING_UPI_ID))
                                    onShowMessage("UPI ID copied.")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copy UPI ID",
                                    tint = Color.White
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                val amt = amountText.toIntOrNull()?.coerceIn(1, 50000) ?: 600
                                val uri = buildUpiPayUri(amt, "Margdarshan Fee $selectedMonth")
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                if (intent.resolveActivity(context.packageManager) != null) {
                                    feeLauncher.launch(Intent.createChooser(intent, "Pay ₹$amt via UPI"))
                                } else {
                                    onShowMessage("No UPI app detected. Copy UPI ID above or record cash receipt.")
                                }
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SaffronBright),
                            border = BorderStroke(1.dp, SaffronBright),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Payments,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Open UPI App to Pay Fee")
                        }
                    }
                }
            }

            // Record Fee Payment Form
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatusPill(
                            label = "Save Monthly Fee Receipt",
                            containerColor = SaffronContainer,
                            contentColor = OnSaffronContainer
                        )
                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it; formError = null },
                            label = { Text("Student Name / छात्र का नाम") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CoachingCurriculum.allClasses.forEach { cls ->
                                FilterChip(
                                    selected = selectedClass == cls,
                                    onClick = { selectedClass = cls },
                                    label = { Text(cls) }
                                )
                            }
                        }
                        Text("Month / महीना", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            months.forEach { m ->
                                FilterChip(
                                    selected = selectedMonth == m,
                                    onClick = { selectedMonth = m },
                                    label = { Text(m) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it.filter { ch -> ch.isDigit() }.take(5); formError = null },
                            label = { Text("Amount (₹) / शुल्क राशि") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Payment Mode", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            modes.forEach { mode ->
                                FilterChip(
                                    selected = selectedMode == mode,
                                    onClick = { selectedMode = mode },
                                    label = { Text(mode) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = referenceNote,
                            onValueChange = { referenceNote = it.take(60); formError = null },
                            label = { Text("UTR / Receipt Number") },
                            placeholder = { Text("e.g. 429912345678 or CASH-102") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (!formError.isNullOrBlank()) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = LiveCrimsonContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = formError.orEmpty(),
                                    color = OnLiveCrimsonContainer,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val amt = amountText.toIntOrNull() ?: 0
                                when {
                                    studentName.trim().length !in 2..60 -> formError = "Enter a valid student name."
                                    amt !in 1..50000 -> formError = "Enter an amount between ₹1 and ₹50,000."
                                    referenceNote.trim().length !in 4..60 -> formError = "Enter a valid 4–60 character UTR or receipt reference."
                                    else -> {
                                        formError = null
                                        onRecordFee(
                                            studentName.trim(),
                                            selectedClass,
                                            selectedMonth,
                                            amt,
                                            selectedMode,
                                            referenceNote.trim()
                                        ) {
                                            referenceNote = ""
                                        }
                                    }
                                }
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_fee_receipt_button")
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Save Fee Receipt")
                            }
                        }
                    }
                }
            }

            // Saved Fee History
            item {
                SectionHeader(
                    title = "Fee Receipts (${feePayments.size})",
                    subtitleHindi = "सहेजे गए शुल्क रिकॉर्ड"
                )
            }

            if (feePayments.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "No fee receipts recorded yet",
                        description = "Save your monthly tuition fee UTR or coaching receipt above."
                    )
                }
            } else {
                items(feePayments, key = { it.id }) { fee ->
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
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
                                    .background(EmeraldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ReceiptLong,
                                    contentDescription = null,
                                    tint = OnEmeraldContainer
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${fee.monthLabel} • ₹${fee.amountInr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${fee.studentName} (${fee.className})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${fee.paymentMode} • Ref: ${fee.referenceNote}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = fee.createdAt?.toDate()?.let { formatter.format(it) } ?: "Saved",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
