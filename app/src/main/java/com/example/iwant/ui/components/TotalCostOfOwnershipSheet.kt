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

private enum class PowertrainOption(
    val label: String,
    val runningCostPerKmInr: Double,
    val annualMaintenanceInr: Int,
) {
    PETROL("Petrol", 5.8, 7500),
    CNG("CNG", 3.1, 8500),
    EV("Electric (EV)", 1.1, 3500),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TotalCostOfOwnershipBottomSheet(
    vehicleTitle: String,
    onRoadPriceInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var dailyKm by remember { mutableFloatStateOf(35f) }
    var ownershipYears by remember { mutableIntStateOf(5) }
    var selectedPowertrain by remember { mutableStateOf(PowertrainOption.PETROL) }

    val totalKm = (dailyKm.roundToInt() * 365 * ownershipYears)
    val totalFuelOrChargeInr = (totalKm * selectedPowertrain.runningCostPerKmInr).roundToInt()
    val totalMaintenanceInr = selectedPowertrain.annualMaintenanceInr * ownershipYears
    val totalOwnershipCostInr = onRoadPriceInr + totalFuelOrChargeInr + totalMaintenanceInr
    val monthlyAllInCostInr = (totalOwnershipCostInr / (ownershipYears * 12.0)).roundToInt()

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
                Icon(Icons.Rounded.LocalGasStation, contentDescription = null, tint = Gold)
                Text(
                    text = "5-Year Ownership & Running Cost",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Bengaluru Commute Estimator",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PowertrainOption.entries.forEach { option ->
                    FilterChip(
                        selected = selectedPowertrain == option,
                        onClick = { selectedPowertrain = option },
                        label = { Text(option.label) },
                    )
                }
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Daily Bengaluru Commute", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text("${dailyKm.roundToInt()} km / day", color = Gold, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = dailyKm,
                    onValueChange = { dailyKm = it },
                    valueRange = 10f..100f,
                    colors = SliderDefaults.colors(thumbColor = Gold, activeTrackColor = Gold),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 5, 7).forEach { years ->
                    FilterChip(
                        selected = ownershipYears == years,
                        onClick = { ownershipYears = years },
                        label = { Text("$years Years") },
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
                    TcoRow("On-Road Purchase Price", "₹${inrFormat.format(onRoadPriceInr)}")
                    TcoRow("Est. Fuel / Charging ($ownershipYears yrs)", "₹${inrFormat.format(totalFuelOrChargeInr)}")
                    TcoRow("Est. Service & Maintenance", "₹${inrFormat.format(totalMaintenanceInr)}")
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Total $ownershipYears-Yr Cost", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("₹${inrFormat.format(totalOwnershipCostInr)}", color = Gold, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(
                        text = "Effective All-In Cost: ₹${inrFormat.format(monthlyAllInCostInr)} / month (${inrFormat.format(totalKm)} km)",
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
private fun TcoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = Color.LightGray, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}
