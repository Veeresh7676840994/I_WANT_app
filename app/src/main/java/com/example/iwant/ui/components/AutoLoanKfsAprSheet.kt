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

private enum class AutoLoanInterestRateBasis(
    val label: String,
    val basisGuidance: String,
) {
    REDUCING_BALANCE(
        label = "Reducing Balance Rate (Standard Bank APR)",
        basisGuidance = "Interest accrues only on outstanding principal each month; compare the RBI Key Fact Statement (KFS) all-in APR across banks and negotiate processing fees down to ₹0–₹2,500.",
    ),
    FLAT_RATE_DEALER_QUOTE(
        label = "Flat Rate Quote (Dealer / NBFC Pitch)",
        basisGuidance = "Flat-rate quotes charge interest on the full original principal for the entire tenure—roughly 1.8x to 1.95x higher in effective reducing APR than the headline percentage.",
    ),
}

private data class LoanKfsAprCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoLoanKfsAprBottomSheet(
    vehicleTitle: String = "Auto Loan KFS & APR Auditor (BLR)",
    defaultLoanPrincipalInr: Int = 750000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var interestBasis by remember { mutableStateOf(AutoLoanInterestRateBasis.REDUCING_BALANCE) }
    var principalInput by remember { mutableStateOf(defaultLoanPrincipalInr.toString()) }
    var quotedRateInput by remember { mutableStateOf("9.15") }
    var upfrontFeesAndShieldInput by remember { mutableStateOf("9500") }
    var tenureMonths by remember { mutableIntStateOf(60) }
    var floatingRateSelected by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                LoanKfsAprCheckItem(
                    id = "kfs_rbi_apr_sheet",
                    title = "Demand RBI Key Fact Statement (KFS) Showing All-In APR & Total Repayment",
                    detail = "KFS must itemize processing fees, stamp duty, CERSAI & any third-party charges upfront",
                    verified = true,
                ),
                LoanKfsAprCheckItem(
                    id = "kfs_strip_credit_shield",
                    title = "Remove Unsolicited Credit-Shield / Loan Insurance Padding From Disbursal",
                    detail = "Loan protection cover is optional—never let it be silently financed into EMI principal",
                    verified = true,
                ),
                LoanKfsAprCheckItem(
                    id = "kfs_foreclosure_form35_plan",
                    title = "Confirm Part-Prepayment / Foreclosure Terms & Digital e-Form 35 Vahan Link",
                    detail = "Individual floating-rate loans carry zero foreclosure penalty; verify lender supports e-Form 35",
                    verified = false,
                ),
            ),
        )
    }

    val principalInr = (principalInput.toIntOrNull() ?: defaultLoanPrincipalInr).coerceAtLeast(25000)
    val quotedAnnualPct = (quotedRateInput.toDoubleOrNull() ?: 9.15).coerceIn(1.0, 36.0)
    val upfrontFeesInr = (upfrontFeesAndShieldInput.toIntOrNull() ?: 9500).coerceAtLeast(0)

    val monthlyEmiInr: Int
    val totalInterestInr: Int
    val effectiveReducingRatePct: Double

    if (interestBasis == AutoLoanInterestRateBasis.REDUCING_BALANCE) {
        val monthlyRate = (quotedAnnualPct / 12.0) / 100.0
        val factor = (1.0 + monthlyRate).pow(tenureMonths)
        val exactEmi = (principalInr * monthlyRate * factor) / (factor - 1.0)
        monthlyEmiInr = exactEmi.roundToInt()
        totalInterestInr = (monthlyEmiInr * tenureMonths - principalInr).coerceAtLeast(0)
        effectiveReducingRatePct = quotedAnnualPct
    } else {
        val tenureYears = tenureMonths / 12.0
        totalInterestInr = (principalInr * (quotedAnnualPct / 100.0) * tenureYears).roundToInt()
        monthlyEmiInr = ((principalInr + totalInterestInr).toDouble() / tenureMonths).roundToInt()
        effectiveReducingRatePct = solveEffectiveAnnualRatePct(
            netDisbursed = principalInr.toDouble(),
            monthlyEmi = monthlyEmiInr.toDouble(),
            months = tenureMonths,
        )
    }

    val netDisbursedAfterFees = (principalInr - upfrontFeesInr).coerceAtLeast(10000)
    val allInAprPct = solveEffectiveAnnualRatePct(
        netDisbursed = netDisbursedAfterFees.toDouble(),
        monthlyEmi = monthlyEmiInr.toDouble(),
        months = tenureMonths,
    )
    val totalOutflowInr = principalInr + totalInterestInr + upfrontFeesInr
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
                    text = String.format(Locale.US, "APR %.2f%%", allInAprPct),
                    color = if (allInAprPct <= 10.5) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • RBI Key Fact Statement (KFS), flat-vs-reducing APR & fee audit:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AutoLoanInterestRateBasis.entries.forEach { basis ->
                    FilterChip(
                        selected = interestBasis == basis,
                        onClick = { interestBasis = basis },
                        label = { Text(basis.label, style = MaterialTheme.typography.labelSmall) },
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
                    label = { Text("Rate (%)") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = upfrontFeesAndShieldInput,
                    onValueChange = { upfrontFeesAndShieldInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Fees/Shield (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.0f),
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
                    Text("Floating Interest Rate Structure (Individual Borrower)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("RBI prohibits foreclosure / prepayment penalties on individual floating-rate loans", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = floatingRateSelected,
                    onCheckedChange = { floatingRateSelected = it },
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
                        label = "Monthly EMI & Total Interest ($tenureMonths Mos)",
                        value = "₹${inrFormat.format(monthlyEmiInr)}/mo • Int: ₹${inrFormat.format(totalInterestInr)}",
                        valueColor = Gold,
                    )
                    LoanMetricRow(
                        label = "True KFS APR & Total Repayment Outlay",
                        value = String.format(
                            Locale.US,
                            "%.2f%% APR (Red. %.2f%%) • ₹%s",
                            allInAprPct,
                            effectiveReducingRatePct,
                            inrFormat.format(totalOutflowInr),
                        ),
                        valueColor = if (floatingRateSelected) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${interestBasis.basisGuidance} ($verifiedCount/${checklist.size} KFS checks verified)",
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
                        aprPct = allInAprPct,
                        totalOutflowFormatted = inrFormat.format(totalOutflowInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Loan KFS & APR Audit", color = Gold, fontWeight = FontWeight.Bold)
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

private fun solveEffectiveAnnualRatePct(
    netDisbursed: Double,
    monthlyEmi: Double,
    months: Int,
): Double {
    if (netDisbursed <= 0.0 || monthlyEmi <= 0.0 || months <= 0) return 0.0
    var low = 0.0001
    var high = 0.10
    repeat(48) {
        val mid = (low + high) / 2.0
        val factor = (1.0 + mid).pow(months)
        val pv = monthlyEmi * (factor - 1.0) / (mid * factor)
        if (pv > netDisbursed) {
            low = mid
        } else {
            high = mid
        }
    }
    return ((low + high) / 2.0) * 12.0 * 100.0
}

private fun shareLoanKfsAudit(
    context: Context,
    vehicleTitle: String,
    principalFormatted: String,
    emiFormatted: String,
    tenureMonths: Int,
    aprPct: Double,
    totalOutflowFormatted: String,
) {
    val aprLabel = String.format(Locale.US, "%.2f%%", aprPct)
    val summary = """
        I WANT — Auto Loan KFS & APR Audit
        Vehicle: $vehicleTitle | Principal: ₹$principalFormatted | Tenure: $tenureMonths Months
        Monthly EMI: ₹$emiFormatted | True KFS APR: $aprLabel | Total Outlay: ₹$totalOutflowFormatted
        Checklist: Demand RBI Key Fact Statement (KFS), strip unsolicited credit-shield padding & confirm foreclosure terms.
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
