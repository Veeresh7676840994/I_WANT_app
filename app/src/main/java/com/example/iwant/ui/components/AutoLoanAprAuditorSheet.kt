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

private data class LoanKfsAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoLoanAprAuditorBottomSheet(
    vehicleTitle: String = "Auto Loan & KFS Audit (Bengaluru)",
    defaultPrincipalInr: Int = 800000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var principalInput by remember { mutableStateOf(defaultPrincipalInr.toString()) }
    var annualRateInput by remember { mutableStateOf("9.10") }
    var tenureMonths by remember { mutableIntStateOf(60) }
    var upfrontFeesInput by remember { mutableStateOf("4500") }

    var checklist by remember {
        mutableStateOf(
            listOf(
                LoanKfsAuditCheckItem(
                    id = "ln_kfs_apr",
                    title = "Verify RBI Key Fact Statement (KFS) All-In APR & Penal Clauses",
                    detail = "Ensure processing fee, documentation & any add-on insurance are disclosed upfront",
                    verified = true,
                ),
                LoanKfsAuditCheckItem(
                    id = "ln_floating_prepay",
                    title = "Check Floating vs. Fixed Rate & Part-Prepayment / Foreclosure Terms",
                    detail = "Floating-rate individual loans generally have zero foreclosure penalty; verify lock-in rules",
                    verified = true,
                ),
                LoanKfsAuditCheckItem(
                    id = "ln_no_bundled_pack",
                    title = "Keep Optional Credit-Life / Warranty Separate From Vehicle Loan Principal",
                    detail = "Bundling add-ons into the loan inflates monthly EMI and compounds interest over tenure",
                    verified = false,
                ),
            ),
        )
    }

    val principalInr = (principalInput.toIntOrNull() ?: defaultPrincipalInr).coerceIn(25000, 10000000)
    val annualRatePct = (annualRateInput.toDoubleOrNull() ?: 9.10).coerceIn(5.0, 24.0)
    val upfrontFeesInr = (upfrontFeesInput.toIntOrNull() ?: 4500).coerceAtLeast(0)

    val monthlyRate = (annualRatePct / 100.0) / 12.0
    val emiInr = if (monthlyRate == 0.0) {
        (principalInr / tenureMonths.toDouble()).roundToInt()
    } else {
        val factor = (1.0 + monthlyRate).pow(tenureMonths)
        (principalInr * monthlyRate * factor / (factor - 1.0)).roundToInt()
    }

    val totalRepaymentInr = emiInr * tenureMonths
    val totalInterestInr = (totalRepaymentInr - principalInr).coerceAtLeast(0)
    val totalCostWithFeesInr = totalRepaymentInr + upfrontFeesInr

    val samplePrepayPrincipalInr = (principalInr * 0.10).roundToInt()
    val remainingMonthsAfterYr1 = (tenureMonths - 12).coerceAtLeast(0)
    val estPrepayInterestSavedInr = if (remainingMonthsAfterYr1 > 0) {
        (samplePrepayPrincipalInr * (annualRatePct / 100.0) * (remainingMonthsAfterYr1 / 12.0) * 0.55).roundToInt()
    } else {
        0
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
                        text = "Auto Loan APR & KFS Auditor",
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
                text = "$vehicleTitle • Reducing-balance EMI, total interest, upfront fees & prepayment check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = principalInput,
                    onValueChange = { principalInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Loan Amount (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = annualRateInput,
                    onValueChange = { annualRateInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                    label = { Text("APR % p.a.") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = upfrontFeesInput,
                    onValueChange = { upfrontFeesInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Proc. & Upfront Fees (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1.3f),
                ) {
                    listOf(36, 48, 60, 84).forEach { months ->
                        FilterChip(
                            selected = tenureMonths == months,
                            onClick = { tenureMonths = months },
                            label = { Text("${months}m", style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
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
                                    checklist = checklist.map {
                                        if (it.id == item.id) it.copy(verified = checked) else it
                                    }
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
                    LoanAuditRow(
                        label = "Estimated Monthly EMI ($tenureMonths Mos @ ${String.format(Locale.US, "%.2f", annualRatePct)}%)",
                        value = "₹${inrFormat.format(emiInr)} / mo",
                        valueColor = Gold,
                    )
                    LoanAuditRow(
                        label = "Total Interest + Upfront Fees",
                        value = "₹${inrFormat.format(totalInterestInr)} + ₹${inrFormat.format(upfrontFeesInr)} = ₹${inrFormat.format(totalCostWithFeesInr - principalInr)}",
                        valueColor = Color.White,
                    )
                    LoanAuditRow(
                        label = "Est. Interest Saved on 10% (₹${inrFormat.format(samplePrepayPrincipalInr)}) Yr-1 Prepay",
                        value = if (estPrepayInterestSavedInr > 0) "~₹${inrFormat.format(estPrepayInterestSavedInr)}" else "N/A on 12m",
                        valueColor = Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "KFS Tip: Always compare offers using reducing-balance APR and total cash outflow including processing, stamp/hypothecation & add-on charges.",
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
                        ratePct = String.format(Locale.US, "%.2f", annualRatePct),
                        months = tenureMonths,
                        emiFormatted = inrFormat.format(emiInr),
                        totalInterestFormatted = inrFormat.format(totalInterestInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Loan EMI & KFS Comparison", color = Gold, fontWeight = FontWeight.Bold)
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
private fun LoanAuditRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareLoanAuditSummary(
    context: Context,
    vehicleTitle: String,
    principalFormatted: String,
    ratePct: String,
    months: Int,
    emiFormatted: String,
    totalInterestFormatted: String,
) {
    val summary = """
        I WANT — Auto Loan EMI & KFS Audit
        Vehicle: $vehicleTitle | Principal: ₹$principalFormatted | Rate: $ratePct% p.a. ($months months)
        Estimated EMI: ₹$emiFormatted/mo | Total Interest: ₹$totalInterestFormatted
        Verify RBI KFS all-in APR, processing/documentation fees & prepayment rules before sanction.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Loan Summary via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
