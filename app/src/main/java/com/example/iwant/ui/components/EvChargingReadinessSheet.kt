package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EvStation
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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

private enum class ChargerSetupType(
    val label: String,
    val tariffPerUnitInr: Double,
    val installationSetupInr: Int,
    val fullChargeTimeLabel: String,
) {
    HOME_15A("15A Socket / 3.3 kW Portable", 7.8, 3500, "~10–12 hrs overnight"),
    HOME_WALLBOX("7.2 kW AC Wallbox (BESCOM EV Meter)", 6.5, 18000, "~5–6 hrs overnight"),
    PUBLIC_DC_FAST("Public DC Fast Chargers (Zeon / Tata / BESCOM)", 18.5, 0, "~45–60 mins (10–80%)"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvChargingReadinessBottomSheet(
    vehicleTitle: String = "Tata Nexon EV / Curvv EV (45 kWh)",
    batteryCapacityKwh: Double = 45.0,
    realWorldRangeKm: Int = 310,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var setupType by remember { mutableStateOf(ChargerSetupType.HOME_WALLBOX) }
    var monthlyCommuteKm by remember { mutableFloatStateOf(1100f) }
    var hasApartmentParking by remember { mutableStateOf(true) }

    val kmPerKwh = (realWorldRangeKm / batteryCapacityKwh).coerceAtLeast(1.0)
    val monthlyUnitsKwh = (monthlyCommuteKm / kmPerKwh).roundToInt()
    val monthlyChargingBillInr = (monthlyUnitsKwh * setupType.tariffPerUnitInr).roundToInt()
    val equivalentPetrolCostInr = ((monthlyCommuteKm / 14.5) * 102.9).roundToInt()
    val monthlyFuelSavingsInr = (equivalentPetrolCostInr - monthlyChargingBillInr).coerceAtLeast(0)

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
                Icon(Icons.Rounded.EvStation, contentDescription = null, tint = Color(0xFF66BB6A))
                Text(
                    text = "Bengaluru EV Charging & BESCOM Planner",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Real-World Bengaluru Range: ~$realWorldRangeKm km",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ChargerSetupType.entries.forEach { option ->
                    FilterChip(
                        selected = setupType == option,
                        onClick = { setupType = option },
                        label = { Text("${option.label} (₹${option.tariffPerUnitInr}/kWh)", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Monthly Bengaluru Driving", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text("${monthlyCommuteKm.roundToInt()} km / mo", color = Gold, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = monthlyCommuteKm,
                    onValueChange = { monthlyCommuteKm = it },
                    valueRange = 400f..3000f,
                    colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Dedicated Covered Parking (RWA / Apartment NOC)",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = hasApartmentParking,
                    onCheckedChange = { hasApartmentParking = it },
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
                    EvSummaryRow("Charging Time", setupType.fullChargeTimeLabel, Color.White)
                    EvSummaryRow("One-Time Wiring / BESCOM Setup", "₹${inrFormat.format(setupType.installationSetupInr)}", Color.LightGray)
                    EvSummaryRow("Est. Monthly Electricity ($monthlyUnitsKwh kWh)", "₹${inrFormat.format(monthlyChargingBillInr)} / mo", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    EvSummaryRow("Savings vs. Bengaluru Petrol Car", "₹${inrFormat.format(monthlyFuelSavingsInr)} / mo", Color(0xFF66BB6A))

                    if (!hasApartmentParking && setupType != ChargerSetupType.PUBLIC_DC_FAST) {
                        Text(
                            text = "Tip: Without dedicated parking, apply for a separate BESCOM Green EV sub-meter or plan on nearby DC fast hubs.",
                            color = Color(0xFFFFB74D),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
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
private fun EvSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
