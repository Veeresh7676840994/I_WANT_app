package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapHoriz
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

private enum class ConditionGrade(val label: String, val multiplier: Double) {
    MINT("Excellent (Full Service History, No Claims)", 1.04),
    GOOD("Good (Minor Scratches, Clean Engine)", 1.00),
    FAIR("Fair (Tyres / Insurance Due Soon)", 0.91),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeInValuationBottomSheet(
    onDismiss: () -> Unit,
    onApplyTradeInToQuotes: (Int) -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var existingModelInput by remember { mutableStateOf("2021 Honda SP 125 Disc (KA-05)") }
    var originalOnRoadInput by remember { mutableStateOf("98000") }
    var vehicleAgeYears by remember { mutableIntStateOf(4) }
    var condition by remember { mutableStateOf(ConditionGrade.GOOD) }
    var isFirstOwner by remember { mutableStateOf(true) }

    val baseOriginalPrice = originalOnRoadInput.toIntOrNull() ?: 98000
    val ageFactor = 0.86.pow(vehicleAgeYears.coerceIn(1, 12))
    val ownerFactor = if (isFirstOwner) 1.03 else 0.95
    val fairMarketValuationInr = (baseOriginalPrice * ageFactor * condition.multiplier * ownerFactor).roundToInt()
    val exchangeBonusInr = if (baseOriginalPrice >= 300_000) 15000 else 5000
    val totalExchangeCreditInr = fairMarketValuationInr + exchangeBonusInr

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
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = Gold)
                Text(
                    text = "Used Vehicle Trade-In & Exchange Estimator",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            OutlinedTextField(
                value = existingModelInput,
                onValueChange = { existingModelInput = it },
                label = { Text("Current Vehicle Model & RTO (e.g., KA-01 / KA-05)") },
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
                value = originalOnRoadInput,
                onValueChange = { originalOnRoadInput = it.filter(Char::isDigit) },
                label = { Text("Original Purchase Price (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 4, 5, 7).forEach { yrs ->
                    FilterChip(
                        selected = vehicleAgeYears == yrs,
                        onClick = { vehicleAgeYears = yrs },
                        label = { Text("${yrs}y old") },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ConditionGrade.entries.forEach { grade ->
                    FilterChip(
                        selected = condition == grade,
                        onClick = { condition = grade },
                        label = { Text(grade.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("1st Owner RC (Higher Resale in Bengaluru)", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                Switch(
                    checked = isFirstOwner,
                    onCheckedChange = { isFirstOwner = it },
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
                    TradeInRow("Fair Bengaluru Resale Value", "₹${inrFormat.format(fairMarketValuationInr)}", Color.White)
                    TradeInRow("Manufacturer Exchange Bonus", "+₹${inrFormat.format(exchangeBonusInr)}", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    TradeInRow("Total Trade-In Credit on New Vehicle", "₹${inrFormat.format(totalExchangeCreditInr)}", Gold)
                }
            }

            Button(
                onClick = { onApplyTradeInToQuotes(totalExchangeCreditInr) },
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color.Black),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text("Apply ₹${inrFormat.format(totalExchangeCreditInr)} Trade-In to Quotes", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TradeInRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
