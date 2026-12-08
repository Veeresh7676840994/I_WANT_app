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
import kotlin.math.roundToInt

private enum class HomeChargerSetup(
    val label: String,
    val hardwareAndInstallInr: Int,
    val fullChargeTimeLabel: String,
) {
    PORTABLE_15A("3.3 kW Portable 15A Socket", 6500, "10–12 hrs overnight"),
    WALLBOX_7KW("7.4 kW Single-Phase AC Wallbox", 38000, "5.5–6.5 hrs full"),
    WALLBOX_11KW("11 kW Three-Phase AC Wallbox", 58000, "3.5–4.5 hrs full"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvChargerAndSubsidyBottomSheet(
    vehicleTitle: String = "Electric Vehicle",
    batteryCapacityKwh: Double = 40.5,
    isTwoWheeler: Boolean = false,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var chargerSetup by remember {
        mutableStateOf(if (isTwoWheeler) HomeChargerSetup.PORTABLE_15A else HomeChargerSetup.WALLBOX_7KW)
    }
    var hasApartmentRwaNoc by remember { mutableStateOf(true) }
    var useDedicatedBescomEvMeter by remember { mutableStateOf(true) }
    var cableRunMeters by remember { mutableIntStateOf(20) }

    val pmEDriveSubsidyInr = if (isTwoWheeler) {
        (batteryCapacityKwh * 2500).roundToInt().coerceAtMost(5000)
    } else {
        0
    }

    val extraArmoredCableInr = ((cableRunMeters - 10).coerceAtLeast(0) * 320)
    val bescomSubMeterFeeInr = if (useDedicatedBescomEvMeter) 4500 else 0
    val totalChargerSetupCostInr = chargerSetup.hardwareAndInstallInr + extraArmoredCableInr + bescomSubMeterFeeInr

    val homeTariffPerKwh = if (useDedicatedBescomEvMeter) 5.06 else 7.80
    val fullChargeHomeCostInr = (batteryCapacityKwh * homeTariffPerKwh).roundToInt()
    val fullChargePublicDcCostInr = (batteryCapacityKwh * 20.0).roundToInt()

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
                Icon(Icons.Rounded.EvStation, contentDescription = null, tint = Color(0xFF66BB6A))
                Text(
                    text = "EV Wallbox, BESCOM & PM E-DRIVE Audit",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle ($batteryCapacityKwh kWh) • Plan Bengaluru apartment installation & tariff:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HomeChargerSetup.entries.forEach { option ->
                    FilterChip(
                        selected = chargerSetup == option,
                        onClick = { chargerSetup = option },
                        label = {
                            Text(
                                text = "${option.label} • ${option.fullChargeTimeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 20, 35, 50).forEach { meters ->
                    FilterChip(
                        selected = cableRunMeters == meters,
                        onClick = { cableRunMeters = meters },
                        label = { Text("${meters}m Cable") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("BESCOM Dedicated LT-6(c) EV Sub-Meter", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Unlocks ~₹5.06/unit EV tariff vs. higher domestic slab", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = useDedicatedBescomEvMeter,
                    onCheckedChange = { useDedicatedBescomEvMeter = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Apartment RWA Parking Bay NOC Ready", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Required for basement conduit routing & BESCOM load check", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasApartmentRwaNoc,
                    onCheckedChange = { hasApartmentRwaNoc = it },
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
                    EvMetricRow("Turnkey Home Charger + Cabling", "₹${inrFormat.format(totalChargerSetupCostInr)}", Gold)
                    EvMetricRow("0%–100% Home Charge (BESCOM)", "₹${inrFormat.format(fullChargeHomeCostInr)} (vs. ₹${inrFormat.format(fullChargePublicDcCostInr)} DC Fast)", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    EvMetricRow(
                        label = "PM E-DRIVE Central Subsidy (2026)",
                        value = if (pmEDriveSubsidyInr > 0) "₹${inrFormat.format(pmEDriveSubsidyInr)} Eligible" else "₹0 (2W/3W Only; 5% GST Applies)",
                        valueColor = if (pmEDriveSubsidyInr > 0) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    )
                    if (!hasApartmentRwaNoc) {
                        Text(
                            text = "Action: Obtain RWA basement bay NOC before locking EV delivery.",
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
private fun EvMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
