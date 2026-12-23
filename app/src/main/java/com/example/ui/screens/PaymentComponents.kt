package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CoachingCurriculum
import com.example.ui.theme.NavyDark
import com.example.ui.theme.NavyPrimary
import java.util.Locale

internal data class UpiAppOption(
    val label: String,
    val packageName: String?,
    val containerColor: Color,
    val contentColor: Color
)

internal val upiAppOptions = listOf(
    UpiAppOption("PhonePe", "com.phonepe.app", Color(0xFF5F259F), Color.White),
    UpiAppOption("Google Pay", "com.google.android.apps.nbu.paisa.user", Color(0xFF1A73E8), Color.White),
    UpiAppOption("Paytm", "net.one97.paytm", Color(0xFF00BAF2), Color(0xFF04223B)),
    UpiAppOption("All UPI", null, NavyPrimary, Color.White)
)

internal fun buildUpiPayUri(amountInr: Int, note: String): Uri {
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

internal fun parseUpiResponse(response: String?): Map<String, String> {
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

internal fun launchCoachingUpiApp(
    context: Context,
    option: UpiAppOption,
    amountInr: Int,
    note: String,
    onSelectMode: (String) -> Unit,
    onLaunchIntent: (Intent) -> Unit,
    onShowMessage: (String) -> Unit
) {
    onSelectMode(if (option.label == "All UPI") "UPI / QR" else option.label)
    val upiUri = buildUpiPayUri(amountInr = amountInr, note = note)
    val targetedIntent = Intent(Intent.ACTION_VIEW, upiUri).apply {
        if (option.packageName != null) {
            setPackage(option.packageName)
        }
    }
    if (targetedIntent.resolveActivity(context.packageManager) != null) {
        runCatching {
            val toLaunch = if (option.packageName == null) {
                Intent.createChooser(targetedIntent, "Pay ₹$amountInr via UPI")
            } else {
                targetedIntent
            }
            onLaunchIntent(toLaunch)
        }.onFailure {
            onShowMessage("Unable to open ${option.label}. Please scan the BharatPe QR below.")
        }
    } else {
        val genericIntent = Intent(Intent.ACTION_VIEW, upiUri)
        if (genericIntent.resolveActivity(context.packageManager) != null) {
            onShowMessage("${option.label} not found — opening installed UPI apps.")
            onLaunchIntent(Intent.createChooser(genericIntent, "Pay ₹$amountInr via UPI"))
        } else {
            onShowMessage("No UPI app detected on this device. Scan the BharatPe QR or copy UPI ID.")
        }
    }
}

@Composable
internal fun BharatPeQrPaymentCard(
    onShowMessage: (String) -> Unit,
    qrTestTag: String,
    copyTestTag: String
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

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
                    .size(210.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag(qrTestTag)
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
                        modifier = Modifier.testTag(copyTestTag)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy UPI ID",
                            tint = NavyPrimary
                        )
                    }
                }
            }
            Text(
                text = "Payment Helpline: +91 ${CoachingCurriculum.COACHING_PHONE_NUMBER}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = NavyPrimary
            )
        }
    }
}

internal fun dialCoachingPhone(context: Context) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${CoachingCurriculum.COACHING_PHONE_NUMBER}"))
    runCatching { context.startActivity(intent) }
}

@Composable
internal fun UpiAppButtonsGrid(
    amountInr: Int,
    tagPrefix: String,
    onSelectApp: (UpiAppOption) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        upiAppOptions.take(2).forEach { option ->
            Button(
                onClick = { onSelectApp(option) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = option.containerColor,
                    contentColor = option.contentColor
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_${option.label.lowercase(Locale.ROOT).replace(" ", "_")}")
            ) {
                Text(
                    text = "${option.label} ₹$amountInr",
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
                onClick = { onSelectApp(option) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = option.containerColor,
                    contentColor = option.contentColor
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("${tagPrefix}_${option.label.lowercase(Locale.ROOT).replace(" ", "_")}")
            ) {
                Text(
                    text = "${option.label} ₹$amountInr",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
