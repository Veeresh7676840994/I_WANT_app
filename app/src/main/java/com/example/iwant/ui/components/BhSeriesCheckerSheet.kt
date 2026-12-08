package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import kotlin.math.roundToInt

private enum class BhFuelType(val label: String, val rateAdjustment: Double) {
    PETROL_CNG("Petrol / CNG", 0.0),
    DIESEL("Diesel (+2%)", 2.0),
    ELECTRIC("EV (-2%)", -2.0),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BhSeriesEligibilityAndSavingsSheet(
    exShowroomInr: Int,
    kaUpfrontRtoInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var isEligibleEmployee by remember { mutableStateOf(true) }
    var fuelType by remember { mutableStateOf(BhFuelType.PETROL_CNG) }

    val invoiceExclGstInr = (exShowroomInr * 0.78).roundToInt()
    val baseBhRate = when {
        invoiceExclGstInr < 1_000_000 -> 8.0
        invoiceExclGstInr <= 2_000_000 -> 10.0
        else -> 12.0
    }
    val effectiveBhRate = (baseBhRate + fuelType.rateAdjustment).coerceAtLeast(4.0)

    val twoYearBhTaxInr = ((invoiceExclGstInr * (effectiveBhRate / 100.0) * 1.25 * 2.0) / 15.0).roundToInt()
    val bhUpfrontTotalInr = twoYearBhTaxInr + 2200
    val upfrontCashSavedInr = (kaUpfrontRtoInr - bhUpfrontTotalInr).coerceAtLeast(0)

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Badge, contentDescription = null, tint = Gold)
                Text(
                    text = "BH-Series Plate vs. KA Registration",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Company has offices in 4+ States/UTs (Form 60) or Govt/PSU",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = isEligibleEmployee,
                    onCheckedChange = { isEligibleEmployee = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BhFuelType.entries.forEach { option ->
                    FilterChip(
                        selected = fuelType == option,
                        onClick = { fuelType = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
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
                    BhCompareRow("Standard KA 15-Yr Upfront RTO", "₹${inrFormat.format(kaUpfrontRtoInr)}", Color.White)
                    BhCompareRow("BH-Series 2-Yr Initial Outflow ($effectiveBhRate%)", "₹${inrFormat.format(bhUpfrontTotalInr)}", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    BhCompareRow("Lower Upfront Delivery Outflow", "₹${inrFormat.format(upfrontCashSavedInr)}", Color(0xFF66BB6A))

                    Text(
                        text = if (isEligibleEmployee) {
                            "Required at Showroom: HR-sealed Form 60 (4+ state GSTINs), Employee ID card, and Aadhaar/PAN."
                        } else {
                            "Standard KA plate applies if employer operates in fewer than 4 states/UTs."
                        },
                        color = if (isEligibleEmployee) Color(0xFF90CAF9) else Color(0xFFFFB74D),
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
private fun BhCompareRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
