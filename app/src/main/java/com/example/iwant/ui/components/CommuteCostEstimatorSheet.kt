package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalGasStation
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
import kotlin.math.roundToInt

private enum class CommutePowertrainType(
    val label: String,
    val unitPriceInr: Double,
    val blrCityEfficiency: Double,
    val efficiencyUnit: String,
) {
    PETROL("Petrol (₹102.9/L)", 102.9, 13.5, "km/L"),
    CNG("Factory CNG (₹89.5/kg)", 89.5, 22.0, "km/kg"),
    HYBRID("Strong Hybrid (₹102.9/L)", 102.9, 21.5, "km/L"),
    EV("Electric / BESCOM (₹6.8/kWh)", 6.8, 6.8, "km/kWh"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommuteCostEstimatorBottomSheet(
    vehicleTitle: String = "Bengaluru Daily Commuter",
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var selectedPowertrain by remember { mutableStateOf(CommutePowertrainType.PETROL) }
    var dailyRoundTripKm by remember { mutableFloatStateOf(36f) }
    var workingDaysPerMonth by remember { mutableIntStateOf(22) }
    var weekendHighwayKmPerMonth by remember { mutableIntStateOf(300) }

    val totalMonthlyKm = ((dailyRoundTripKm * workingDaysPerMonth) + weekendHighwayKmPerMonth).roundToInt()
    val costPerKmInr = selectedPowertrain.unitPriceInr / selectedPowertrain.blrCityEfficiency
    val monthlyRunningCostInr = (totalMonthlyKm * costPerKmInr).roundToInt()
    val fiveYearFuelSpendInr = monthlyRunningCostInr * 60

    val petrolBaselineMonthlyInr = (totalMonthlyKm * (CommutePowertrainType.PETROL.unitPriceInr / CommutePowertrainType.PETROL.blrCityEfficiency)).roundToInt()
    val fiveYearSavingsVsPetrolInr = ((petrolBaselineMonthlyInr - monthlyRunningCostInr) * 60).coerceAtLeast(0)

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
                Icon(Icons.Rounded.LocalGasStation, contentDescription = null, tint = Gold)
                Text(
                    text = "Bengaluru Commute & 5-Yr Fuel TCO",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Real-world bumper-to-bumper traffic efficiency:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CommutePowertrainType.entries.forEach { option ->
                    FilterChip(
                        selected = selectedPowertrain == option,
                        onClick = { selectedPowertrain = option },
                        label = {
                            Text(
                                text = "${option.label} • ~${option.blrCityEfficiency} ${option.efficiencyUnit}",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Daily Office Round-Trip (ORR / Silk Board / Whitefield)", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    Text("${dailyRoundTripKm.roundToInt()} km/day", color = Gold, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                }
                Slider(
                    value = dailyRoundTripKm,
                    onValueChange = { dailyRoundTripKm = it },
                    valueRange = 10f..90f,
                    colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15, 22, 26).forEach { days ->
                    FilterChip(
                        selected = workingDaysPerMonth == days,
                        onClick = { workingDaysPerMonth = days },
                        label = { Text("$days days/mo") },
                    )
                }
                listOf(150, 300, 600).forEach { wknd ->
                    FilterChip(
                        selected = weekendHighwayKmPerMonth == wknd,
                        onClick = { weekendHighwayKmPerMonth = wknd },
                        label = { Text("+${wknd}km wknd") },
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
                    CommuteMetricRow("Total Monthly Distance", "$totalMonthlyKm km / mo", Color.White)
                    CommuteMetricRow("Running Cost per km", "₹${String.format(Locale.US, "%.2f", costPerKmInr)} / km", Color(0xFF90CAF9))
                    CommuteMetricRow("Monthly Fuel / Charging Bill", "₹${inrFormat.format(monthlyRunningCostInr)} / mo", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    CommuteMetricRow(
                        label = if (selectedPowertrain == CommutePowertrainType.PETROL) "5-Year Total Petrol Outflow" else "5-Year Savings vs. Petrol",
                        value = if (selectedPowertrain == CommutePowertrainType.PETROL) "₹${inrFormat.format(fiveYearFuelSpendInr)}" else "₹${inrFormat.format(fiveYearSavingsVsPetrolInr)}",
                        valueColor = if (selectedPowertrain == CommutePowertrainType.PETROL) Color(0xFFFFB74D) else Color(0xFF66BB6A),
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
private fun CommuteMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
