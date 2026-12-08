package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Route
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
import kotlin.math.roundToInt

private enum class BengaluruCorridor(
    val label: String,
    val roundTripKm: Int,
    val trafficEfficiencyFactor: Double,
) {
    HSR_WHITEFIELD("HSR Layout ↔ Whitefield (ORR)", 38, 0.72),
    ECITY_KORAMANGALA("Electronic City ↔ Koramangala", 30, 0.75),
    HEBBAL_BELLANDUR("Hebbal ↔ Bellandur / Marathahalli", 44, 0.70),
    LOCAL_ERRANDS("Indiranagar / Jayanagar Local", 18, 0.82),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BengaluruCommuteCalculatorSheet(
    vehicleTitle: String,
    claimedMileageOrRange: Double = 20.5,
    isElectric: Boolean = false,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var corridor by remember { mutableStateOf(BengaluruCorridor.HSR_WHITEFIELD) }
    var workingDaysPerMonth by remember { mutableIntStateOf(22) }
    var fuelOrUnitRateInr by remember { mutableStateOf(if (isElectric) "8.5" else "102.9") }

    val realWorldEfficiency = (claimedMileageOrRange * corridor.trafficEfficiencyFactor).coerceAtLeast(1.0)
    val monthlyKm = corridor.roundTripKm * workingDaysPerMonth
    val rate = fuelOrUnitRateInr.toDoubleOrNull() ?: if (isElectric) 8.5 else 102.9
    val monthlyEnergyCostInr = ((monthlyKm / realWorldEfficiency) * rate).roundToInt()
    val costPerKmInr = String.format(Locale.US, "%.2f", rate / realWorldEfficiency)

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
                Icon(Icons.Rounded.Route, contentDescription = null, tint = Gold)
                Text(
                    text = "Bengaluru Commute Fuel & Cost Estimator",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Adjusted for real Bengaluru peak-hour traffic:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BengaluruCorridor.entries.forEach { route ->
                    FilterChip(
                        selected = corridor == route,
                        onClick = { corridor = route },
                        label = { Text("${route.label} (${route.roundTripKm} km/day)", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(15, 22, 26).forEach { days ->
                    FilterChip(
                        selected = workingDaysPerMonth == days,
                        onClick = { workingDaysPerMonth = days },
                        label = { Text("$days days/mo") },
                    )
                }
            }

            OutlinedTextField(
                value = fuelOrUnitRateInr,
                onValueChange = { fuelOrUnitRateInr = it.filter { ch -> (ch.isDigit() || ch == '.') } },
                label = {
                    Text(
                        if (isElectric) "BESCOM / Home Charging Rate (₹ / kWh)"
                        else "Bengaluru Petrol / CNG Price (₹ / Litre or kg)",
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CommuteRow("Monthly Office Distance", "${inrFormat.format(monthlyKm)} km", Color.White)
                    CommuteRow(
                        label = "Real-World Bengaluru Traffic Mileage",
                        value = "${String.format(Locale.US, "%.1f", realWorldEfficiency)} ${if (isElectric) "km/kWh" else "km/l"}",
                        valueColor = Color(0xFF90CAF9),
                    )
                    CommuteRow("Running Cost per km", "₹$costPerKmInr / km", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    CommuteRow("Monthly Fuel / Charging Budget", "₹${inrFormat.format(monthlyEnergyCostInr)} / mo", Gold)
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
private fun CommuteRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
