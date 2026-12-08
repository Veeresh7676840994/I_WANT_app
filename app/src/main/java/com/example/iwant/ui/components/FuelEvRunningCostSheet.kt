package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private enum class PowertrainEnergyMode(
    val label: String,
    val unitLabel: String,
    val defaultTariffInr: String,
    val defaultEfficiency: String,
    val energyGuidance: String,
) {
    PETROL(
        label = "Petrol (E20 / XP95)",
        unitLabel = "km/L",
        defaultTariffInr = "102.9",
        defaultEfficiency = "18.5",
        energyGuidance = "Log tank-to-tank odometer readings on the same auto-cutoff nozzle, verify zero meter start before dispensing, and maintain OEM cold tyre pressure.",
    ),
    DIESEL(
        label = "Diesel",
        unitLabel = "km/L",
        defaultTariffInr = "91.0",
        defaultEfficiency = "20.0",
        energyGuidance = "Track DPF regeneration intervals in stop-and-go Bengaluru traffic, drain water separator at service, and refuel at high-turnover COCO/branded pumps.",
    ),
    CNG(
        label = "CNG Bi-Fuel",
        unitLabel = "km/kg",
        defaultTariffInr = "89.5",
        defaultEfficiency = "26.0",
        energyGuidance = "Verify 3-year CNG cylinder hydro-test compliance plate validity (required for PUCC & insurance) and check cascade pressure at fill.",
    ),
    ELECTRIC_EV(
        label = "Electric Vehicle (EV)",
        unitLabel = "km/kWh",
        defaultTariffInr = "8.5",
        defaultEfficiency = "7.2",
        energyGuidance = "Home AC charging (~₹7–₹9/kWh) cuts per-km cost dramatically versus public DC fast chargers (~₹18–₹24/kWh); keep daily charge between 20%–80%.",
    ),
}

private data class EnergyAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuelEvRunningCostBottomSheet(
    vehicleTitle: String = "Fuel, EV & Per-Km Cost Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var energyMode by remember { mutableStateOf(PowertrainEnergyMode.PETROL) }
    var fuelOrTariffInput by remember { mutableStateOf(energyMode.defaultTariffInr) }
    var realWorldEfficiencyInput by remember { mutableStateOf(energyMode.defaultEfficiency) }
    var dailyKmRun by remember { mutableIntStateOf(45) }
    var fastChargingOrAdditivePremium by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                EnergyAuditCheckItem(
                    id = "eng_tank_to_tank",
                    title = "Verify Tank-to-Tank / 100%-to-100% Real-World Efficiency",
                    detail = "Compare dashboard MID claim against actual dispensed litres/kg/kWh",
                    verified = true,
                ),
                EnergyAuditCheckItem(
                    id = "eng_tyre_air_filter",
                    title = "Check Cold Tyre Pressure Bi-Weekly & Clean Air Filter / Regen Mode",
                    detail = "Under-inflated tyres increase Bengaluru city fuel/kWh burn by 6%–10%",
                    verified = true,
                ),
                EnergyAuditCheckItem(
                    id = "eng_gst_bills_cng_plate",
                    title = "Save Digital Fuel/Charging Receipts & Check CNG Hydro-Test Date",
                    detail = "Supports reimbursement logs & avoids CNG refilling denial at stations",
                    verified = false,
                ),
            ),
        )
    }

    val tariffInr = (fuelOrTariffInput.toDoubleOrNull() ?: 102.9).coerceIn(1.0, 500.0)
    val efficiency = (realWorldEfficiencyInput.toDoubleOrNull() ?: 18.5).coerceIn(1.0, 150.0)
    val effectiveTariffInr = if (fastChargingOrAdditivePremium) {
        if (energyMode == PowertrainEnergyMode.ELECTRIC_EV) tariffInr * 2.1 else tariffInr + 6.5
    } else {
        tariffInr
    }

    val costPerKmInr = effectiveTariffInr / efficiency
    val monthlyKm = dailyKmRun * 26
    val monthlyEnergySpendInr = (monthlyKm * costPerKmInr).roundToInt()
    val annualEnergySpendInr = monthlyEnergySpendInr * 12
    val verifiedCount = checklist.count { it.verified }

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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.LocalGasStation, contentDescription = null, tint = Gold)
                    Text(
                        text = "Fuel, EV & Running Cost Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = String.format(Locale.US, "₹%.2f / km", costPerKmInr),
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Real-world ₹/km burn, monthly commute outlay & efficiency audit:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PowertrainEnergyMode.entries.forEach { mode ->
                    FilterChip(
                        selected = energyMode == mode,
                        onClick = {
                            energyMode = mode
                            fuelOrTariffInput = mode.defaultTariffInr
                            realWorldEfficiencyInput = mode.defaultEfficiency
                        },
                        label = { Text(mode.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = fuelOrTariffInput,
                    onValueChange = { fuelOrTariffInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) },
                    label = { Text(if (energyMode == PowertrainEnergyMode.ELECTRIC_EV) "Tariff (₹/kWh)" else "Fuel Rate (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = realWorldEfficiencyInput,
                    onValueChange = { realWorldEfficiencyInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                    label = { Text("Mileage (${energyMode.unitLabel})") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Daily Run:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                listOf(25, 45, 75, 110).forEach { km ->
                    FilterChip(
                        selected = dailyKmRun == km,
                        onClick = { dailyKmRun = km },
                        label = { Text("${km} km", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (energyMode == PowertrainEnergyMode.ELECTRIC_EV) {
                            "Public DC Fast-Charging Tariff Mode"
                        } else {
                            "High-Octane / Premium Fuel Blend"
                        },
                        color = Color.White,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (energyMode == PowertrainEnergyMode.ELECTRIC_EV) {
                            "Models public DC fast charger rate (~2.1x home AC unit cost)"
                        } else {
                            "Adds +₹6.50/L premium fuel differential to per-km calculation"
                        },
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                Switch(
                    checked = fastChargingOrAdditivePremium,
                    onCheckedChange = { fastChargingOrAdditivePremium = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 155.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.verified) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.verified,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(verified = checked) else it }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                        }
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
                    EnergyMetricRow(
                        label = "Est. Monthly Energy Outlay ($monthlyKm km / 26d)",
                        value = "₹${inrFormat.format(monthlyEnergySpendInr)} / mo (${String.format(Locale.US, "₹%.2f", costPerKmInr)}/km)",
                        valueColor = Gold,
                    )
                    EnergyMetricRow(
                        label = "Projected Annual Running Fuel / Charging Spend",
                        value = "₹${inrFormat.format(annualEnergySpendInr)} / yr ($verifiedCount/${checklist.size} checked)",
                        valueColor = Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = energyMode.energyGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareEnergyAuditSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        energyLabel = energyMode.label,
                        costPerKm = costPerKmInr,
                        monthlySpendFormatted = inrFormat.format(monthlyEnergySpendInr),
                        annualSpendFormatted = inrFormat.format(annualEnergySpendInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Running Cost Audit", color = Gold, fontWeight = FontWeight.Bold)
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
private fun EnergyMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareEnergyAuditSummary(
    context: Context,
    vehicleTitle: String,
    energyLabel: String,
    costPerKm: Double,
    monthlySpendFormatted: String,
    annualSpendFormatted: String,
) {
    val perKmLabel = String.format(Locale.US, "₹%.2f/km", costPerKm)
    val summary = """
        I WANT — Fuel, EV & Running Cost Audit
        Vehicle: $vehicleTitle | Powertrain: $energyLabel
        Running Cost: $perKmLabel | Est. Monthly Spend: ₹$monthlySpendFormatted | Annual Spend: ₹$annualSpendFormatted
        Checklist: Log tank-to-tank / kWh efficiency, check cold tyre pressure bi-weekly & verify CNG hydro-test / charging receipts.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Running Cost Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
