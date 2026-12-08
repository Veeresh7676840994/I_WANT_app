package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreditScore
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

private enum class CibilBand(
    val label: String,
    val indicativeRatePercent: Double,
    val maxFoirRatio: Double,
) {
    EXCELLENT("775+ (Prime Bank Rate)", 8.75, 0.50),
    GOOD("730–774 (Standard Salaried)", 9.25, 0.45),
    MODERATE("680–729 (Higher Down Payment)", 10.40, 0.40),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanEligibilityBottomSheet(
    targetOnRoadPriceInr: Int = 980000,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var netMonthlyIncomeInput by remember { mutableStateOf("85000") }
    var existingMonthlyEmisInput by remember { mutableStateOf("12000") }
    var selectedBand by remember { mutableStateOf(CibilBand.EXCELLENT) }
    var tenureYears by remember { mutableIntStateOf(5) }

    val netIncome = (netMonthlyIncomeInput.toIntOrNull() ?: 85000).coerceAtLeast(15000)
    val existingEmis = (existingMonthlyEmisInput.toIntOrNull() ?: 0).coerceAtLeast(0)

    val maxAffordableEmiInr = ((netIncome * selectedBand.maxFoirRatio) - existingEmis)
        .roundToInt()
        .coerceAtLeast(0)

    val maxEligibleLoanInr = remember(maxAffordableEmiInr, selectedBand, tenureYears) {
        if (maxAffordableEmiInr <= 0) {
            0
        } else {
            val n = tenureYears * 12
            val r = selectedBand.indicativeRatePercent / 12.0 / 100.0
            val factor = (1.0 + r).pow(n)
            ((maxAffordableEmiInr * (factor - 1.0)) / (r * factor)).roundToInt()
        }
    }

    val recommendedDownPaymentInr = (targetOnRoadPriceInr - maxEligibleLoanInr)
        .coerceAtLeast((targetOnRoadPriceInr * 0.15).roundToInt())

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
                Icon(Icons.Rounded.CreditScore, contentDescription = null, tint = Gold)
                Text(
                    text = "Auto Loan Eligibility & CIBIL Pre-Check",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Soft-check your safe EMI limit before letting showrooms run hard CIBIL inquiries.",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = netMonthlyIncomeInput,
                onValueChange = { netMonthlyIncomeInput = it.filter(Char::isDigit) },
                label = { Text("Net Monthly Take-Home Salary (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            OutlinedTextField(
                value = existingMonthlyEmisInput,
                onValueChange = { existingMonthlyEmisInput = it.filter(Char::isDigit) },
                label = { Text("Existing Monthly EMIs (Rent/Loans) (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CibilBand.entries.forEach { band ->
                    FilterChip(
                        selected = selectedBand == band,
                        onClick = { selectedBand = band },
                        label = { Text("${band.label} • ${band.indicativeRatePercent}%", style = MaterialTheme.typography.labelSmall) },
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

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EligibilityRow("Safe Monthly EMI Ceiling", "₹${inrFormat.format(maxAffordableEmiInr)} / mo", Color(0xFF66BB6A))
                    EligibilityRow("Max Sanctionable Loan ($tenureYears yrs)", "₹${inrFormat.format(maxEligibleLoanInr)}", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    EligibilityRow("Suggested Down Payment", "₹${inrFormat.format(recommendedDownPaymentInr)}", Color(0xFF90CAF9))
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
private fun EligibilityRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
