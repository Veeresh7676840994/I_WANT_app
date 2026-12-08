package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt

private enum class LenderChannel(
    val label: String,
    val annualRatePercent: Double,
    val processingFeeInr: Int,
    val zeroForeclosureNote: String,
) {
    DIRECT_BANK_PREAPPROVED("Direct Bank Pre-Approval (SBI / HDFC / ICICI)", 8.85, 1500, "Zero foreclosure penalty after 12 EMIs"),
    DEALER_INHOUSE_FINANCE("Showroom In-House Finance Desk", 10.45, 6500, "Check fine print: 3%–5% foreclosure + loan-protect bundle"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoLoanAuditorBottomSheet(
    vehicleTitle: String = "Selected Vehicle",
    onRoadInr: Int = 980000,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var lenderChannel by remember { mutableStateOf(LenderChannel.DIRECT_BANK_PREAPPROVED) }
    var downPaymentPercent by remember { mutableIntStateOf(20) }
    var tenureYears by remember { mutableIntStateOf(5) }
    var monthlyNetSalaryInput by remember { mutableStateOf("110000") }
    var stripLoanProtectInsurance by remember { mutableStateOf(true) }

    val downPaymentInr = ((onRoadInr * downPaymentPercent) / 100.0).roundToInt()
    val loanPrincipalInr = (onRoadInr - downPaymentInr).coerceAtLeast(50000)

    val monthlyRate = (lenderChannel.annualRatePercent / 12.0) / 100.0
    val totalMonths = tenureYears * 12

    val monthlyEmiInr = remember(loanPrincipalInr, monthlyRate, totalMonths) {
        val factor = (1 + monthlyRate).pow(totalMonths)
        ((loanPrincipalInr * monthlyRate * factor) / (factor - 1)).roundToInt()
    }

    val totalInterestInr = ((monthlyEmiInr * totalMonths) - loanPrincipalInr).coerceAtLeast(0)

    val dealerMonthlyRate = (LenderChannel.DEALER_INHOUSE_FINANCE.annualRatePercent / 12.0) / 100.0
    val dealerFactor = (1 + dealerMonthlyRate).pow(totalMonths)
    val dealerEmiInr = ((loanPrincipalInr * dealerMonthlyRate * dealerFactor) / (dealerFactor - 1)).roundToInt()
    val dealerTotalCostInr = (dealerEmiInr * totalMonths) + LenderChannel.DEALER_INHOUSE_FINANCE.processingFeeInr +
        if (stripLoanProtectInsurance) 14000 else 0
    val selectedTotalCostInr = (monthlyEmiInr * totalMonths) + lenderChannel.processingFeeInr
    val netFinanceSavingsInr = (dealerTotalCostInr - selectedTotalCostInr).coerceAtLeast(0)

    val netSalaryInr = (monthlyNetSalaryInput.toIntOrNull() ?: 110000).coerceAtLeast(15000)
    val foirPercent = ((monthlyEmiInr.toDouble() / netSalaryInr) * 100).roundToInt()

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = Gold)
                Text(
                    text = "Auto Loan APR & FOIR Eligibility Auditor",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • On-Road: ₹${inrFormat.format(onRoadInr)}",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LenderChannel.entries.forEach { channel ->
                    FilterChip(
                        selected = lenderChannel == channel,
                        onClick = { lenderChannel = channel },
                        label = {
                            Text(
                                text = "${channel.label} (${channel.annualRatePercent}%)",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 20, 30, 40).forEach { dp ->
                    FilterChip(
                        selected = downPaymentPercent == dp,
                        onClick = { downPaymentPercent = dp },
                        label = { Text("$dp% Down") },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 4, 5, 7).forEach { yrs ->
                    FilterChip(
                        selected = tenureYears == yrs,
                        onClick = { tenureYears = yrs },
                        label = { Text("$yrs Yrs") },
                    )
                }
            }

            OutlinedTextField(
                value = monthlyNetSalaryInput,
                onValueChange = { monthlyNetSalaryInput = it.filter(Char::isDigit) },
                label = { Text("Monthly Net Take-Home Salary (₹) for FOIR Check") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Reject Optional Credit-Shield / Loan Insurance", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Showrooms often bundle ₹14,000+ credit-life cover without consent", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = stripLoanProtectInsurance,
                    onCheckedChange = { stripLoanProtectInsurance = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LoanAuditRow("Down Payment ($downPaymentPercent%)", "₹${inrFormat.format(downPaymentInr)}", Color.LightGray)
                    LoanAuditRow("Monthly EMI ($tenureYears Yrs @ ${lenderChannel.annualRatePercent}%)", "₹${inrFormat.format(monthlyEmiInr)} / mo", Gold)
                    LoanAuditRow("Total Interest + Processing Fee", "₹${inrFormat.format(totalInterestInr + lenderChannel.processingFeeInr)}", Color.White)
                    LoanAuditRow(
                        label = "Salary EMI Ratio (FOIR Limit ≤ 45%)",
                        value = "$foirPercent% (${if (foirPercent <= 45) "Instant Approval Zone" else "Increase Down Payment"})",
                        valueColor = if (foirPercent <= 45) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    LoanAuditRow(
                        label = "Savings vs. Dealer In-House Loan",
                        value = "₹${inrFormat.format(netFinanceSavingsInr)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    Text(
                        text = "Terms: ${lenderChannel.zeroForeclosureNote}",
                        color = Color(0xFF90CAF9),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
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
