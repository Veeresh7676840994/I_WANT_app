package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt

private enum class InterestRateQuoteMode(
    val label: String,
    val transparencyNote: String,
) {
    REDUCING_BALANCE(
        label = "Reducing Balance APR (Bank Standard)",
        transparencyNote = "Interest applies strictly to remaining monthly principal—standard for PSU/private bank auto loans.",
    ),
    DEALER_FLAT_RATE(
        label = "Dealer 'Flat Rate' Quote (High-Cost Trap)",
        transparencyNote = "Flat rate charges interest on the full original principal every year—nearly double the stated %.",
    ),
}

private data class LoanAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoLoanForeclosureAuditBottomSheet(
    vehicleTitle: String = "Auto Loan & Foreclosure Audit (BLR)",
    defaultLoanPrincipalInr: Int = 900000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var principalInput by remember { mutableStateOf(defaultLoanPrincipalInr.toString()) }
    var quotedRateInput by remember { mutableStateOf("8.85") }
    var tenureMonths by remember { mutableIntStateOf(60) }
    var quoteMode by remember { mutableStateOf(InterestRateQuoteMode.REDUCING_BALANCE) }
    var isFloatingRateLoan by remember { mutableStateOf(true) }
    var monthsCompleted by remember { mutableIntStateOf(24) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                LoanAuditCheckItem(
                    id = "ln_kfs_sheet",
                    title = "Demand RBI Key Fact Statement (KFS) Showing Exact APR & Processing Fee",
                    detail = "Mandatory under RBI rules before signing loan agreement; negotiate processing fee to ≤₹2,500",
                    verified = true,
                ),
                LoanAuditCheckItem(
                    id = "ln_no_bundle",
                    title = "Refuse Mandatory Credit-Shield / Loan-Protect Insurance Bundling",
                    detail = "Lenders cannot force bundled life/accident policies as a condition for auto loan sanction",
                    verified = true,
                ),
                LoanAuditCheckItem(
                    id = "ln_f35_sla",
                    title = "Track 30-Day RBI NOC + Form 35 SLA After Final Foreclosure Payment",
                    detail = "Lender owes ₹5,000/day compensation if original NOC & Form 35 are delayed past 30 days",
                    verified = false,
                ),
            ),
        )
    }

    val principalInr = (principalInput.toIntOrNull() ?: defaultLoanPrincipalInr).coerceAtLeast(25000)
    val quotedPct = (quotedRateInput.toDoubleOrNull() ?: 8.85).coerceIn(1.0, 30.0)

    val effectiveAnnualReducingPct = if (quoteMode == InterestRateQuoteMode.DEALER_FLAT_RATE) {
        quotedPct * 1.84
    } else {
        quotedPct
    }

    val monthlyRate = (effectiveAnnualReducingPct / 12.0) / 100.0
    val emiInr = if (quoteMode == InterestRateQuoteMode.DEALER_FLAT_RATE) {
        val totalFlatInterest = principalInr * (quotedPct / 100.0) * (tenureMonths / 12.0)
        ((principalInr + totalFlatInterest) / tenureMonths).roundToInt()
    } else {
        val factor = (1.0 + monthlyRate).pow(tenureMonths)
        ((principalInr * monthlyRate * factor) / (factor - 1.0)).roundToInt()
    }

    val totalPayableInr = emiInr * tenureMonths
    val totalInterestOutflowInr = (totalPayableInr - principalInr).coerceAtLeast(0)

    val clampedElapsed = monthsCompleted.coerceIn(0, tenureMonths)
    val remainingPrincipalInr = if (clampedElapsed >= tenureMonths) {
        0
    } else {
        val factorTotal = (1.0 + monthlyRate).pow(tenureMonths)
        val factorPaid = (1.0 + monthlyRate).pow(clampedElapsed)
        (principalInr * ((factorTotal - factorPaid) / (factorTotal - 1.0))).roundToInt().coerceAtLeast(0)
    }

    val foreclosurePenaltyInclGstInr = if (isFloatingRateLoan) {
        0
    } else {
        (remainingPrincipalInr * 0.03 * 1.18).roundToInt()
    }
    val verifiedCount = checklist.count { it.verified }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, tint = Gold)
                    Text(
                        text = "Auto Loan APR & Foreclosure Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$verifiedCount / ${checklist.size} Verified",
                    color = if (verifiedCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Flat-vs-reducing APR trap check, KFS audit & foreclosure cost:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = principalInput,
                    onValueChange = { principalInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Loan Principal (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = quotedRateInput,
                    onValueChange = { quotedRateInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                    label = { Text("Quoted Rate (%)") },
                    singleLine = true,
                    modifier = Modifier.weight(0.9f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InterestRateQuoteMode.entries.forEach { mode ->
                    FilterChip(
                        selected = quoteMode == mode,
                        onClick = { quoteMode = mode },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(36, 48, 60, 84).forEach { months ->
                    FilterChip(
                        selected = tenureMonths == months,
                        onClick = { tenureMonths = months },
                        label = { Text("${months / 12} Yrs ($months m)", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(12, 24, 36, 48).forEach { elapsed ->
                    FilterChip(
                        selected = monthsCompleted == elapsed,
                        onClick = { monthsCompleted = elapsed },
                        label = { Text("Close @ Mo $elapsed", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Floating-Rate Individual Loan (Zero RBI Foreclosure Fee)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("RBI bars prepayment penalties on individual floating loans; fixed loans charge ~3% + GST", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = isFloatingRateLoan,
                    onCheckedChange = { isFloatingRateLoan = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 165.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.verified) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.verified,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(verified = checked) else it }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LoanMetricRow(
                        label = "Monthly EMI (True Reducing APR: ${String.format(Locale.US, "%.2f", effectiveAnnualReducingPct)}%)",
                        value = "₹${inrFormat.format(emiInr)} / mo",
                        valueColor = Gold,
                    )
                    LoanMetricRow(
                        label = "Total Interest Outflow Over $tenureMonths Months",
                        value = "₹${inrFormat.format(totalInterestOutflowInr)}",
                        valueColor = Color.White,
                    )
                    LoanMetricRow(
                        label = "Foreclosure Outlay at Month $clampedElapsed",
                        value = "₹${inrFormat.format(remainingPrincipalInr + foreclosurePenaltyInclGstInr)} (Fee: ₹${inrFormat.format(foreclosurePenaltyInclGstInr)})",
                        valueColor = if (isFloatingRateLoan) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = quoteMode.transparencyNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareLoanAuditSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        principalFormatted = inrFormat.format(principalInr),
                        trueApr = String.format(Locale.US, "%.2f", effectiveAnnualReducingPct),
                        emiFormatted = inrFormat.format(emiInr),
                        tenureMonths = tenureMonths,
                        isFloating = isFloatingRateLoan,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share KFS & Loan Comparison Brief", color = Gold, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text("Done", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun LoanMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareLoanAuditSummary(
    context: Context,
    vehicleTitle: String,
    principalFormatted: String,
    trueApr: String,
    emiFormatted: String,
    tenureMonths: Int,
    isFloating: Boolean,
) {
    val summary = """
        I WANT — Auto Loan & KFS Benchmark
        Vehicle: $vehicleTitle
        Sanctioned Principal: ₹$principalFormatted | Tenure: $tenureMonths Months
        True Reducing APR: $trueApr% | Target EMI: ₹$emiFormatted/mo
        Rate Structure: ${if (isFloating) "Floating Rate (₹0 RBI Foreclosure Penalty)" else "Fixed Rate (Confirm Prepayment Cap in KFS)"}
        Checklist: Provide RBI Key Fact Statement (KFS) with zero forced insurance add-ons.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Loan Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
