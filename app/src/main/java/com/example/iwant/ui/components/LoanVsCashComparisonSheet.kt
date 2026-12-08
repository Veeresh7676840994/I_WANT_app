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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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

private enum class PaymentModeOption(
    val label: String,
    val annualRatePercent: Double,
    val processingFeeInr: Int,
    val note: String,
) {
    BANK_LOAN("Direct Bank Loan", 8.85, 1500, "Lower rate + transparent processing fee"),
    DEALER_LOAN("Showroom Finance", 9.65, 4500, "Fast in-showroom sanction; verify rate markup"),
    FULL_CASH("Cash / UPI", 0.0, 0, "Zero interest; keep emergency & Bengaluru commute buffer"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanVsCashComparisonBottomSheet(
    vehicleTitle: String,
    onRoadPriceInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var selectedMode by remember { mutableStateOf(PaymentModeOption.BANK_LOAN) }
    var downPaymentPercent by remember { mutableFloatStateOf(25f) }
    var tenureMonths by remember { mutableIntStateOf(36) }

    val downPaymentInr = (onRoadPriceInr * (downPaymentPercent / 100.0)).roundToInt()
    val loanPrincipalInr = if (selectedMode == PaymentModeOption.FULL_CASH) {
        0
    } else {
        (onRoadPriceInr - downPaymentInr).coerceAtLeast(0)
    }

    val monthlyEmiInr = remember(loanPrincipalInr, selectedMode, tenureMonths) {
        if (selectedMode == PaymentModeOption.FULL_CASH || loanPrincipalInr <= 0) {
            0
        } else {
            val r = selectedMode.annualRatePercent / 12.0 / 100.0
            val factor = (1.0 + r).pow(tenureMonths)
            ((loanPrincipalInr * r * factor) / (factor - 1.0)).roundToInt()
        }
    }

    val totalRepaymentInr = if (selectedMode == PaymentModeOption.FULL_CASH) {
        onRoadPriceInr
    } else {
        downPaymentInr + (monthlyEmiInr * tenureMonths) + selectedMode.processingFeeInr
    }
    val totalFinanceCostInr = (totalRepaymentInr - onRoadPriceInr).coerceAtLeast(0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = Gold)
                Text(
                    text = "Bank Loan vs. Dealer Finance vs. Cash",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • On-Road: ₹${inrFormat.format(onRoadPriceInr)}",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PaymentModeOption.entries.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            if (selectedMode != PaymentModeOption.FULL_CASH) {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Down Payment Share", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "${downPaymentPercent.roundToInt()}% (₹${inrFormat.format(downPaymentInr)})",
                            color = Gold,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Slider(
                        value = downPaymentPercent,
                        onValueChange = { downPaymentPercent = it },
                        valueRange = 10f..70f,
                        colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(24, 36, 48, 60).forEach { months ->
                        FilterChip(
                            selected = tenureMonths == months,
                            onClick = { tenureMonths = months },
                            label = { Text("${months}m") },
                        )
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
                    FinanceSummaryRow(
                        label = "Monthly EMI",
                        value = if (selectedMode == PaymentModeOption.FULL_CASH) "₹0 (Full Pay)" else "₹${inrFormat.format(monthlyEmiInr)} / mo",
                        valueColor = Gold,
                    )
                    FinanceSummaryRow(
                        label = "Interest Rate & Fee",
                        value = if (selectedMode == PaymentModeOption.FULL_CASH) "0.0% • ₹0 fee"
                        else "${selectedMode.annualRatePercent}% p.a. • ₹${inrFormat.format(selectedMode.processingFeeInr)} fee",
                    )
                    FinanceSummaryRow(
                        label = "Extra Interest & Fees",
                        value = "₹${inrFormat.format(totalFinanceCostInr)}",
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    FinanceSummaryRow(
                        label = "Total Outflow Over Term",
                        value = "₹${inrFormat.format(totalRepaymentInr)}",
                        valueColor = Color.White,
                    )
                    Text(
                        text = selectedMode.note,
                        color = Color(0xFF66BB6A),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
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
private fun FinanceSummaryRow(
    label: String,
    value: String,
    valueColor: Color = Color.LightGray,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
