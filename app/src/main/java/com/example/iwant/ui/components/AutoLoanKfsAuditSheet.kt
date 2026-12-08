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

private enum class LoanRateQuoteType(
    val label: String,
    val rateGuidance: String,
) {
    REDUCING_BALANCE_APR(
        label = "Reducing-Balance Rate (Standard Bank APR)",
        rateGuidance = "Interest is calculated only on the outstanding principal each month; compare APR across banks after adding processing, stamp duty & documentation fees.",
    ),
    FLAT_RATE_DEALER_QUOTE(
        label = "Flat Rate Quote (~1.85x Effective Reducing APR)",
        rateGuidance = "Flat rates charge interest on the full original principal throughout the tenure—a 5.5% flat rate typically equals ~10.1%–10.4% effective reducing APR.",
    ),
}

private data class LoanKfsCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoLoanKfsAuditBottomSheet(
    vehicleTitle: String = "Auto Loan KFS & APR Auditor (BLR)",
    defaultLoanPrincipalInr: Int = 750000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var rateQuoteType by remember { mutableStateOf(LoanRateQuoteType.REDUCING_BALANCE_APR) }
    var principalInput by remember { mutableStateOf(defaultLoanPrincipalInr.toString()) }
    var quotedRateInput by remember { mutableStateOf("9.25") }
    var tenureMonths by remember { mutableIntStateOf(60) }
    var upfrontFeesInput by remember { mutableStateOf("6500") }
    var zeroForeclosureLockIn by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                LoanKfsCheckItem(
                    id = "kfs_apr_sheet",
                    title = "Obtain Signed Key Fact Statement (KFS) Showing Exact APR & Total Outlay",
                    detail = "Verify sanction amount, net disbursed amount, EMI date & penal interest terms",
                    verified = true,
                ),
                LoanKfsCheckItem(
                    id = "kfs_no_forced_shield",
                    title = "Remove Unwanted Credit-Shield / Loan-Protection Bundle From Principal",
                    detail = "Optional insurance add-ons financed into the loan accrue interest for the full tenure",
                    verified = true,
                ),
                LoanKfsCheckItem(
                    id = "kfs_foreclosure_hpt",
                    title = "Check Part-Prepayment / Foreclosure Fee & Digital Form 35 Vahan Closure",
                    detail = "Confirm lender supports e-Form 35 hypothecation removal upon final EMI closure",
                    verified = false,
                ),
            ),
        )
    }

    val principalInr = (principalInput.toIntOrNull() ?: defaultLoanPrincipalInr).coerceAtLeast(25000)
    val quotedRatePct = (quotedRateInput.toDoubleOrNull() ?: 9.25).coerceIn(1.0, 36.0)
    val upfrontFeesInr = (upfrontFeesInput.toIntOrNull() ?: 6500).coerceAtLeast(0)

    val effectiveReducingRatePct = if (rateQuoteType == LoanRateQuoteType.FLAT_RATE_DEALER_QUOTE) {
        (quotedRatePct * 1.85).coerceAtMost(42.0)
    } else {
        quotedRatePct
    }

    val monthlyRate = (effectiveReducingRatePct / 12.0) / 100.0
    val emiInr = if (monthlyRate > 0.0) {
        val factor = (1.0 + monthlyRate).pow(tenureMonths.toDouble())
        ((principalInr * monthlyRate * factor) / (factor - 1.0)).roundToInt()
    } else {
        (principalInr.toDouble() / tenureMonths).roundToInt()
    }

    val totalRepaymentInr = emiInr * tenureMonths
    val totalInterestInr = (totalRepaymentInr - principalInr).coerceAtLeast(0)
    val totalCostOfCreditInr = totalInterestInr + upfrontFeesInr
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
                        text = "Auto Loan KFS & APR Auditor",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = String.format(Locale.US, "%.2f%% APR", effectiveReducingRatePct),
                    color = if (rateQuoteType == LoanRateQuoteType.FLAT_RATE_DEALER_QUOTE) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Flat vs. reducing APR check, EMI outlay & KFS readiness ($verifiedCount/${checklist.size}):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LoanRateQuoteType.entries.forEach { option ->
                    FilterChip(
                        selected = rateQuoteType == option,
                        onClick = { rateQuoteType = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = principalInput,
                    onValueChange = { principalInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Loan Amount (₹)") },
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
                    label = { Text("Quoted %") },
                    singleLine = true,
                    modifier = Modifier.weight(0.85f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = upfrontFeesInput,
                    onValueChange = { upfrontFeesInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Fees (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(0.95f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Tenure:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                listOf(24, 36, 48, 60, 84).forEach { months ->
                    FilterChip(
                        selected = tenureMonths == months,
                        onClick = { tenureMonths = months },
                        label = { Text("${months}m", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Zero / Low Prepayment & Foreclosure Penalty", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Verify lock-in period & foreclosure fee % in KFS before sanction", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = zeroForeclosureLockIn,
                    onCheckedChange = { zeroForeclosureLockIn = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 155.dp),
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
                        label = "Estimated Monthly EMI ($tenureMonths Mos)",
                        value = "₹${inrFormat.format(emiInr)} / mo",
                        valueColor = Gold,
                    )
                    LoanMetricRow(
                        label = "Total Interest + Upfront Fees",
                        value = "₹${inrFormat.format(totalCostOfCreditInr)} (Interest: ₹${inrFormat.format(totalInterestInr)})",
                        valueColor = Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = rateQuoteType.rateGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareLoanKfsSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        principalFormatted = inrFormat.format(principalInr),
                        effectiveAprPct = effectiveReducingRatePct,
                        emiFormatted = inrFormat.format(emiInr),
                        tenureMonths = tenureMonths,
                        totalCostFormatted = inrFormat.format(totalCostOfCreditInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share KFS & EMI Audit", color = Gold, fontWeight = FontWeight.Bold)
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

private fun shareLoanKfsSummary(
    context: Context,
    vehicleTitle: String,
    principalFormatted: String,
    effectiveAprPct: Double,
    emiFormatted: String,
    tenureMonths: Int,
    totalCostFormatted: String,
) {
    val aprLabel = String.format(Locale.US, "%.2f%%", effectiveAprPct)
    val summary = """
        I WANT — Auto Loan KFS & APR Audit
        Vehicle: $vehicleTitle | Principal: ₹$principalFormatted | Tenure: $tenureMonths Mos
        Effective Reducing APR: $aprLabel | Est. EMI: ₹$emiFormatted/mo | Total Interest + Fees: ₹$totalCostFormatted
        Checklist: Verify signed KFS, strip unapproved credit-shield bundles & confirm foreclosure / e-Form 35 terms.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Loan KFS Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
