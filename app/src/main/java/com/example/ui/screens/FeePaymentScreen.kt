package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CoachingCurriculum
import com.example.data.FeePaymentRecord
import com.example.ui.components.CoachingStatTile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HindiText
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LiveCrimsonContainer
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.OnLiveCrimsonContainer
import com.example.ui.theme.OnSaffronContainer
import com.example.ui.theme.SaffronBright
import com.example.ui.theme.SaffronContainer
import java.text.SimpleDateFormat
import java.util.Locale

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
    modifier: Modifier = Modifier,
    onOpenAdmission: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current

    var studentName by remember(defaultStudentName) { mutableStateOf(defaultStudentName) }
    var selectedClass by remember(defaultClassName) { mutableStateOf(defaultClassName) }
    var selectedMonth by remember { mutableStateOf("December 2026") }
    var amountText by remember(defaultClassName) {
        mutableStateOf(CoachingCurriculum.monthlyFeeForClass(defaultClassName).toString())
    }
    var selectedMode by remember { mutableStateOf("PhonePe") }
    var referenceNote by remember { mutableStateOf("") }
    var feePaidConfirmed by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    val months = listOf(
        "December 2026",
        "January 2027",
        "February 2027",
        "March 2027",
        "April 2027",
        "May 2027"
    )
    val modes = listOf("PhonePe", "Google Pay", "Paytm", "BharatPe QR", "UPI / QR", "Coaching Cash")
    val formatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    val feeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { res ->
        val raw = res.data?.getStringExtra("response")
        val parsed = parseUpiResponse(raw)
        val status = (parsed["status"] ?: res.data?.getStringExtra("Status").orEmpty())
            .trim()
            .uppercase(Locale.ROOT)
        val txnRef = (
            parsed["txnref"]
                ?: parsed["approvalrefno"]
                ?: parsed["txnid"]
                ?: res.data?.getStringExtra("txnRef")
            ).orEmpty().trim()
        if (status == "SUCCESS") {
            val amt = amountText.toIntOrNull()?.coerceIn(1, 50000) ?: 600
            referenceNote = if (txnRef.length >= 4) txnRef.uppercase(Locale.ROOT) else "FEE$amt${System.currentTimeMillis().toString().takeLast(6)}"
            feePaidConfirmed = true
            formError = null
            onShowMessage("Monthly fee UPI payment successful! Tap Save Fee Receipt.")
        } else if (status == "SUBMITTED") {
            if (txnRef.length >= 4) {
                referenceNote = txnRef.uppercase(Locale.ROOT)
            }
            onShowMessage("Payment submitted in UPI app. Enter UTR & confirm once debited.")
        } else {
            onShowMessage("UPI payment not completed. Scan BharatPe QR or pay via PhonePe / GPay / Paytm.")
        }
    }

    val currentAmount = amountText.toIntOrNull()?.coerceIn(1, 50000)
        ?: CoachingCurriculum.monthlyFeeForClass(selectedClass)
    val totalPaidInr = remember(feePayments) { feePayments.sumOf { it.amountInr } }
    val requiresUpiConfirm = selectedMode != "Coaching Cash"

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Monthly Fee Payments",
            subtitleHindi = "मासिक शुल्क भुगतान • PhonePe, GPay, Paytm एवं QR",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary + Quick Switch to ₹99 Admission Payment
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CoachingStatTile(
                            value = "₹$totalPaidInr",
                            label = "Total Paid",
                            accentColor = EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        CoachingStatTile(
                            value = "${feePayments.size}",
                            label = "Monthly Receipts",
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (onOpenAdmission != null) {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = NavyPrimary,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Badge,
                                    contentDescription = null,
                                    tint = SaffronBright,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Need New Admission? ₹99 Only",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    HindiText(
                                        text = "नया एडमिशन फॉर्म और ₹99 UPI पेमेंट यहाँ से करें",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 12f
                                    )
                                }
                                OutlinedButton(
                                    onClick = onOpenAdmission,
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SaffronBright),
                                    border = BorderStroke(1.dp, SaffronBright),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Pay ₹99")
                                }
                            }
                        }
                    }
                }
            }

            // Monthly Fee Payment Form + BharatPe QR + PhonePe / GPay / Paytm / All UPI
            item {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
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
                                label = "Monthly Tuition Fee",
                                containerColor = SaffronContainer,
                                contentColor = OnSaffronContainer
                            )
                            StatusPill(
                                label = "$selectedClass • ₹$currentAmount/mo",
                                containerColor = NavyPrimary,
                                contentColor = SaffronBright
                            )
                        }

                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it; formError = null },
                            label = { Text("Student Name / छात्र का नाम") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Select Class (Auto-fills Monthly Fee)",
                            style = MaterialTheme.typography.labelLarge,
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
                                    onClick = {
                                        selectedClass = cls
                                        amountText = CoachingCurriculum.monthlyFeeForClass(cls).toString()
                                    },
                                    label = { Text(cls) }
                                )
                            }
                        }

                        Text(
                            text = "Month / महीना",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.fillMaxWidth()
                        )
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
                            label = { Text("Monthly Fee Amount (₹) / मासिक शुल्क") },
                            supportingText = {
                                Text("Standard fees: 1–5 (₹300) • 6–8 (₹450) • 9–10 (₹600) • 11–12 (₹850)")
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("monthly_fee_amount_input")
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        HindiText(
                            text = "मासिक शुल्क ₹$currentAmount देने के लिए QR स्कैन करें या PhonePe / GPay / Paytm चुनें",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13f,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth()
                        )

                        BharatPeQrPaymentCard(
                            onShowMessage = onShowMessage,
                            qrTestTag = "monthly_fee_qr_image",
                            copyTestTag = "monthly_fee_copy_upi_button"
                        )

                        UpiAppButtonsGrid(
                            amountInr = currentAmount,
                            tagPrefix = "monthly_upi",
                            onSelectApp = { option ->
                                launchCoachingUpiApp(
                                    context = context,
                                    option = option,
                                    amountInr = currentAmount,
                                    note = "Margdarshan Fee $selectedMonth $selectedClass",
                                    onSelectMode = { selectedMode = it },
                                    onLaunchIntent = { feeLauncher.launch(it) },
                                    onShowMessage = onShowMessage
                                )
                            }
                        )

                        Text(
                            text = "Payment Mode",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            modes.forEach { mode ->
                                FilterChip(
                                    selected = selectedMode == mode,
                                    onClick = {
                                        selectedMode = mode
                                        if (mode == "Coaching Cash") feePaidConfirmed = true
                                    },
                                    label = { Text(mode) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = referenceNote,
                            onValueChange = { referenceNote = it.uppercase(Locale.ROOT).take(60); formError = null },
                            label = { Text("UTR / UPI Transaction or Receipt ID*") },
                            placeholder = { Text("e.g. 429912345678 or CASH-102") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("monthly_fee_utr_input")
                        )

                        if (requiresUpiConfirm) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (feePaidConfirmed) EmeraldContainer.copy(alpha = 0.65f)
                                        else MaterialTheme.colorScheme.surfaceContainer
                                    )
                                    .clickable { feePaidConfirmed = !feePaidConfirmed }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = feePaidConfirmed,
                                    onCheckedChange = { feePaidConfirmed = it }
                                )
                                HindiText(
                                    text = "मैंने $selectedMonth की मासिक फीस ₹$currentAmount का भुगतान कर दिया है।",
                                    fontSize = 12.5f,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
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
                                val amt = amountText.toIntOrNull() ?: 0
                                val cleanRef = referenceNote.trim()
                                when {
                                    studentName.trim().length !in 2..60 -> formError = "Enter a valid student name."
                                    amt !in 1..50000 -> formError = "Enter an amount between ₹1 and ₹50,000."
                                    cleanRef.length !in 4..60 -> formError = "Enter a valid 4–60 character UTR or receipt reference."
                                    requiresUpiConfirm && !feePaidConfirmed -> formError = "Please confirm that you have paid ₹$amt via UPI."
                                    else -> {
                                        formError = null
                                        onRecordFee(
                                            studentName.trim(),
                                            selectedClass,
                                            selectedMonth,
                                            amt,
                                            selectedMode,
                                            cleanRef
                                        ) {
                                            referenceNote = ""
                                            feePaidConfirmed = false
                                        }
                                    }
                                }
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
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
                                Text("Save Monthly Fee Receipt (₹$currentAmount)")
                            }
                        }
                    }
                }
            }

            // Saved Fee History
            item {
                SectionHeader(
                    title = "Monthly Fee Receipts (${feePayments.size})",
                    subtitleHindi = "सहेजे गए मासिक शुल्क रिकॉर्ड"
                )
            }

            if (feePayments.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.ReceiptLong,
                        title = "No monthly fee receipts recorded yet",
                        description = "Pay via BharatPe QR or PhonePe / GPay / Paytm above and save your receipt."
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
