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
import androidx.compose.material.icons.rounded.Payments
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

private enum class AutoLoanRateStructure(
    val label: String,
    val foreclosureGuidance: String,
) {
    FLOATING_RATE_INDIVIDUAL(
        label = "Floating-Rate Individual Loan (Zero Foreclosure Charge)",
        foreclosureGuidance = "Under RBI directions (effective Jan 1, 2026), lenders cannot levy foreclosure or part-prepayment penalties on floating-rate loans sanctioned to individual borrowers for non-business purposes.",
    ),
    FIXED_RATE_AUTO_LOAN(
        label = "Fixed-Rate Auto Loan (Check KFS Prepayment Clause)",
        foreclosureGuidance = "Fixed-rate vehicle loans may carry a lock-in period or 2%–5% foreclosure fee on principal outstanding; verify exact prepayment slabs inside the Key Fact Statement (KFS) before signing.",
    ),
}

private data class AuditLoanKfsCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoLoanKfsAprAuditBottomSheet(
    vehicleTitle: String = "Auto Loan KFS, APR & EMI Guard (BLR)",
    defaultLoanPrincipalInr: Int = 750000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var rateStructure by remember { mutableStateOf(AutoLoanRateStructure.FLOATING_RATE_INDIVIDUAL) }
    var principalInput by remember { mutableStateOf(defaultLoanPrincipalInr.toString()) }
    var nominalRateInput by remember { mutableStateOf("9.15") }
    var upfrontFeesInput by remember { mutableStateOf("6500") }
    var tenureMonths by remember { mutableIntStateOf(60) }
    var kfsAndNoBundleVerified by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                AuditLoanKfsCheckItem(
                    id = "loan_kfs_apr_sheet",
                    title = "Obtain Signed RBI Key Fact Statement (KFS) Showing All-In APR & Fee Breakup",
                    detail = "Any fee or charge not disclosed inside the KFS cannot be recovered by the lender",
                    verified = true,
                ),
                AuditLoanKfsCheckItem(
                    id = "loan_no_forced_insurance_bundle",
                    title = "Decline Forced Credit-Shield / Loan-Protect Insurance Bundling",
                    detail = "Keep vehicle motor insurance separate from loan sanction so you can compare quotes freely",
                    verified = true,
                ),
                AuditLoanKfsCheckItem(
                    id = "loan_rto_hpa_form35_plan",
                    title = "Verify Exact Financier Name on Form 20 HPA & Auto-Trigger Form 35 on Closure",
                    detail = "Spelling mismatches on Vahan HPA delay Form 35 hypothecation removal after final EMI",
                    verified = false,
                ),
            ),
        )
    }

    val principalInr = (principalInput.toIntOrNull() ?: defaultLoanPrincipalInr).coerceAtLeast(20000)
    val nominalAnnualRatePct = (nominalRateInput.toDoubleOrNull() ?: 9.15).coerceIn(1.0, 36.0)
    val upfrontFeesInr = (upfrontFeesInput.toIntOrNull() ?: 6500).coerceAtLeast(0)

    val monthlyRate = (nominalAnnualRatePct / 12.0) / 100.0
    val growthFactor = (1.0 + monthlyRate).pow(tenureMonths.toDouble())
    val monthlyEmiInr = ((principalInr * monthlyRate * growthFactor) / (growthFactor - 1.0)).roundToInt()
    val totalRepaymentInr = monthlyEmiInr * tenureMonths
    val totalInterestInr = (totalRepaymentInr - principalInr).coerceAtLeast(0)

    val annualizedFeeDragPct = ((upfrontFeesInr.toDouble() / principalInr.toDouble()) / (tenureMonths / 12.0)) * 100.0 * 1.85
    val effectiveAprPct = nominalAnnualRatePct + annualizedFeeDragPct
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
                    Icon(Icons.Rounded.Payments, contentDescription = null, tint = Gold)
                    Text(
                        text = "Auto Loan KFS & APR Auditor",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = String.format(Locale.US, "APR %.2f%%", effectiveAprPct),
                    color = if (effectiveAprPct - nominalAnnualRatePct <= 0.35) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Reducing-balance EMI, KFS all-in APR & RBI foreclosure rules:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AutoLoanRateStructure.entries.forEach { structure ->
                    FilterChip(
                        selected = rateStructure == structure,
                        onClick = { rateStructure = structure },
                        label = { Text(structure.label, style = MaterialTheme.typography.labelSmall) },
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
                    value = nominalRateInput,
                    onValueChange = { nominalRateInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                    label = { Text("Rate (%)") },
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
                listOf(36, 48, 60, 84).forEach { months ->
                    FilterChip(
                        selected = tenureMonths == months,
                        onClick = { tenureMonths = months },
                        label = { Text("${months}m (${months / 12}y)", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Signed KFS Received & Zero Forced Add-On Policies", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Verify NACH mandate cap matches exact EMI and cooling-off period is noted", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = kfsAndNoBundleVerified,
                    onCheckedChange = { kfsAndNoBundleVerified = it },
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
                        label = "Monthly EMI ($tenureMonths Mos) & Total Interest",
                        value = "₹${inrFormat.format(monthlyEmiInr)}/mo • Interest ₹${inrFormat.format(totalInterestInr)}",
                        valueColor = Gold,
                    )
                    LoanMetricRow(
                        label = "Effective APR (Incl. ₹${inrFormat.format(upfrontFeesInr)} Fees) & KFS Gate",
                        value = String.format(Locale.US, "%.2f%% APR (%d/%d checks)", effectiveAprPct, verifiedCount, checklist.size),
                        valueColor = if (kfsAndNoBundleVerified) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = rateStructure.foreclosureGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareLoanKfsAudit(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        principalFormatted = inrFormat.format(principalInr),
                        emiFormatted = inrFormat.format(monthlyEmiInr),
                        tenureMonths = tenureMonths,
                        interestFormatted = inrFormat.format(totalInterestInr),
                        effectiveApr = effectiveAprPct,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Loan KFS & EMI Audit", color = Gold, fontWeight = FontWeight.Bold)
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

private fun shareLoanKfsAudit(
    context: Context,
    vehicleTitle: String,
    principalFormatted: String,
    emiFormatted: String,
    tenureMonths: Int,
    interestFormatted: String,
    effectiveApr: Double,
) {
    val aprText = String.format(Locale.US, "%.2f%%", effectiveApr)
    val summary = """
        I WANT — Auto Loan KFS, APR & Foreclosure Audit
        Vehicle: $vehicleTitle | Principal: ₹$principalFormatted | Tenure: $tenureMonths Months
        Monthly EMI: ₹$emiFormatted | Total Interest: ₹$interestFormatted | All-In APR: $aprText
        Checklist: Verify RBI Key Fact Statement (KFS), decline forced insurance bundles & confirm zero foreclosure charges on floating-rate loans.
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
