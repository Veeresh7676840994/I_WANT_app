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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EvStation
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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

private enum class FuelVsEvPowertrainOption(
    val label: String,
    val bengaluruEnergyRateInr: Double,
    val realWorldEfficiencyKmPerUnit: Double,
    val annualMaintenanceInr: Int,
    val fiveYearResidualRatio: Double,
) {
    PETROL_CITY(
        label = "Petrol (BLR Traffic ~13.5 km/L)",
        bengaluruEnergyRateInr = 102.92,
        realWorldEfficiencyKmPerUnit = 13.5,
        annualMaintenanceInr = 9500,
        fiveYearResidualRatio = 0.54,
    ),
    DIESEL_HIGHWAY(
        label = "Diesel (BLR + Highway ~17.5 km/L)",
        bengaluruEnergyRateInr = 90.99,
        realWorldEfficiencyKmPerUnit = 17.5,
        annualMaintenanceInr = 13500,
        fiveYearResidualRatio = 0.50,
    ),
    CNG_COMMUTER(
        label = "Factory CNG (~23.0 km/kg)",
        bengaluruEnergyRateInr = 89.50,
        realWorldEfficiencyKmPerUnit = 23.0,
        annualMaintenanceInr = 10500,
        fiveYearResidualRatio = 0.52,
    ),
    ELECTRIC_EV_HOME(
        label = "Electric EV — BESCOM Home Charge (~7.5 km/kWh)",
        bengaluruEnergyRateInr = 7.40,
        realWorldEfficiencyKmPerUnit = 7.5,
        annualMaintenanceInr = 4500,
        fiveYearResidualRatio = 0.44,
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FuelVsEvTcoBottomSheet(
    vehicleTitle: String = "Shortlisted Car / Commuter (Bengaluru)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var primaryPowertrain by remember { mutableStateOf(FuelVsEvPowertrainOption.PETROL_CITY) }
    var onRoadPriceInput by remember { mutableStateOf("1350000") }
    var evComparePriceInput by remember { mutableStateOf("1620000") }
    var monthlyKmDriven by remember { mutableIntStateOf(1250) }
    var usePublicFastChargerMix by remember { mutableStateOf(false) }

    val iceOnRoadInr = (onRoadPriceInput.toIntOrNull() ?: 1350000).coerceAtLeast(80000)
    val evOnRoadInr = (evComparePriceInput.toIntOrNull() ?: 1620000).coerceAtLeast(90000)

    val effectiveEnergyRate = if (primaryPowertrain == FuelVsEvPowertrainOption.ELECTRIC_EV_HOME && usePublicFastChargerMix) {
        11.80
    } else {
        primaryPowertrain.bengaluruEnergyRateInr
    }

    val perKmEnergyCostInr = effectiveEnergyRate / primaryPowertrain.realWorldEfficiencyKmPerUnit
    val fiveYearKm = monthlyKmDriven * 60
    val fiveYearEnergySpendInr = (fiveYearKm * perKmEnergyCostInr).roundToInt()
    val fiveYearServiceSpendInr = primaryPowertrain.annualMaintenanceInr * 5
    val fiveYearDepreciationInr = (iceOnRoadInr * (1.0 - primaryPowertrain.fiveYearResidualRatio)).roundToInt()
    val totalFiveYearTcoInr = fiveYearEnergySpendInr + fiveYearServiceSpendInr + fiveYearDepreciationInr

    val evEffectiveRate = if (usePublicFastChargerMix) 11.80 else FuelVsEvPowertrainOption.ELECTRIC_EV_HOME.bengaluruEnergyRateInr
    val evPerKmCost = evEffectiveRate / FuelVsEvPowertrainOption.ELECTRIC_EV_HOME.realWorldEfficiencyKmPerUnit
    val icePerKmCost = FuelVsEvPowertrainOption.PETROL_CITY.bengaluruEnergyRateInr / FuelVsEvPowertrainOption.PETROL_CITY.realWorldEfficiencyKmPerUnit
    val perKmFuelSavingEvVsPetrol = (icePerKmCost - evPerKmCost).coerceAtLeast(0.5)
    val upfrontEvPremiumInr = (evOnRoadInr - iceOnRoadInr).coerceAtLeast(0)
    val breakEvenKm = if (upfrontEvPremiumInr > 0) {
        (upfrontEvPremiumInr / perKmFuelSavingEvVsPetrol).roundToInt()
    } else {
        0
    }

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
                    text = "5-Year Fuel vs. EV TCO Simulator",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Bengaluru energy cost, depreciation & EV break-even mileage:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FuelVsEvPowertrainOption.entries.forEach { option ->
                    FilterChip(
                        selected = primaryPowertrain == option,
                        onClick = { primaryPowertrain = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = onRoadPriceInput,
                    onValueChange = { onRoadPriceInput = it.filter(Char::isDigit) },
                    label = { Text("Selected On-Road (₹)") },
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
                    value = evComparePriceInput,
                    onValueChange = { evComparePriceInput = it.filter(Char::isDigit) },
                    label = { Text("Equivalent EV (₹)") },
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(600, 1000, 1250, 1800, 2500).forEach { km ->
                    FilterChip(
                        selected = monthlyKmDriven == km,
                        onClick = { monthlyKmDriven = km },
                        label = { Text("$km km/mo", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Include 30% Highway DC Fast-Charging Mix (₹22/kWh)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Adjusts EV running cost from pure BESCOM home tariff (₹7.40/kWh) to mixed highway use", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = usePublicFastChargerMix,
                    onCheckedChange = { usePublicFastChargerMix = it },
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
                    TcoMetricRow(
                        label = "Running Energy Cost per km",
                        value = String.format(Locale.US, "₹%.2f / km", perKmEnergyCostInr),
                        valueColor = Color(0xFF66BB6A),
                    )
                    TcoMetricRow(
                        label = "5-Yr Fuel/Charging + Maintenance (${inrFormat.format(fiveYearKm)} km)",
                        value = "₹${inrFormat.format(fiveYearEnergySpendInr + fiveYearServiceSpendInr)}",
                        valueColor = Color.White,
                    )
                    TcoMetricRow(
                        label = "5-Yr Net True Ownership Cost (Incl. Depreciation)",
                        value = "₹${inrFormat.format(totalFiveYearTcoInr)}",
                        valueColor = Gold,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (upfrontEvPremiumInr > 0) {
                            "EV Break-Even vs. Petrol: ~${inrFormat.format(breakEvenKm)} km (${(breakEvenKm.toDouble() / monthlyKmDriven).roundToInt()} months at $monthlyKmDriven km/mo)."
                        } else {
                            "EV has zero upfront price premium over selected variant—fuel savings start from Day 1."
                        },
                        color = Color(0xFF90CAF9),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareTcoComparison(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        powertrainLabel = primaryPowertrain.label,
                        perKmFormatted = String.format(Locale.US, "₹%.2f/km", perKmEnergyCostInr),
                        fiveYearTcoFormatted = inrFormat.format(totalFiveYearTcoInr),
                        breakEvenKmFormatted = inrFormat.format(breakEvenKm),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share 5-Year TCO & EV Break-Even Report", color = Gold, fontWeight = FontWeight.Bold)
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
private fun TcoMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareTcoComparison(
    context: Context,
    vehicleTitle: String,
    powertrainLabel: String,
    perKmFormatted: String,
    fiveYearTcoFormatted: String,
    breakEvenKmFormatted: String,
) {
    val report = """
        I WANT — 5-Year Powertrain TCO & EV Break-Even
        Vehicle: $vehicleTitle
        Powertrain: $powertrainLabel
        Energy Running Cost: $perKmFormatted
        5-Year Total Cost of Ownership (Fuel + Service + Depreciation): ₹$fiveYearTcoFormatted
        EV Break-Even Mileage vs. Petrol: ~$breakEvenKmFormatted km
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, report)
    }
    val chooser = Intent.createChooser(sendIntent, "Share TCO Report via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
