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
import androidx.compose.material.icons.rounded.Bolt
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

private enum class GuardPowertrainAuditMode(
    val label: String,
    val energyUnitLabel: String,
    val defaultEfficiency: String,
    val defaultUnitPriceInr: String,
    val annualMaintenanceReserveInr: Int,
    val powertrainGuidance: String,
) {
    PETROL_ICE(
        label = "Petrol ICE (Bike / Car)",
        energyUnitLabel = "km/L",
        defaultEfficiency = "48",
        defaultUnitPriceInr = "103",
        annualMaintenanceReserveInr = 6500,
        powertrainGuidance = "Keep tyres inflated to recommended PSI, avoid prolonged idling at Bengaluru signals & track real tank-to-tank km/L rather than optimistic MID figures.",
    ),
    BATTERY_EV(
        label = "Pure EV (BEV — Home + DC Fast)",
        energyUnitLabel = "km/kWh",
        defaultEfficiency = "7.5",
        defaultUnitPriceInr = "7.5",
        annualMaintenanceReserveInr = 4200,
        powertrainGuidance = "Home charging (~₹5.50–₹8.50/kWh) costs a fraction of public DC fast chargers (often ₹14–₹24+/kWh); keep lithium-ion SOC mostly between 20%–80% for long battery health.",
    ),
    DIESEL_OR_HYBRID(
        label = "Diesel / Hybrid (Highway & Mixed)",
        energyUnitLabel = "km/L",
        defaultEfficiency = "21",
        defaultUnitPriceInr = "90",
        annualMaintenanceReserveInr = 9500,
        powertrainGuidance = "For BS-VI diesel vehicles, take periodic highway runs so particulate filters (DPF) regenerate cleanly and avoid costly soot-clogging repairs.",
    ),
}

private data class GuardRunningCostCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunningCostEnergyTcoBottomSheet(
    vehicleTitle: String = "Running Cost & Energy Auditor (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var powertrainMode by remember { mutableStateOf(GuardPowertrainAuditMode.PETROL_ICE) }
    var monthlyKmInput by remember { mutableStateOf("1200") }
    var efficiencyInput by remember { mutableStateOf(powertrainMode.defaultEfficiency) }
    var unitPriceInput by remember { mutableStateOf(powertrainMode.defaultUnitPriceInr) }
    var fastChargeSharePct by remember { mutableIntStateOf(20) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardRunningCostCheckItem(
                    id = "tco_tank_to_tank_log",
                    title = "Track Real Odometer Energy / Fuel Log Every Fill-Up or Charge",
                    detail = "Sudden mileage drops signal under-inflated tyres, dragging brakes, clogged filters or route congestion",
                    verified = true,
                ),
                GuardRunningCostCheckItem(
                    id = "tco_home_vs_dc_charging_mix",
                    title = "Balance Home/AC Charging vs. Public DC Fast Charging & Toll/Parking Costs",
                    detail = "Include tolls, parking & insurance/service reserves when comparing monthly operating cost",
                    verified = true,
                ),
                GuardRunningCostCheckItem(
                    id = "tco_tyre_wear_reserve",
                    title = "Set Aside Monthly Tyre & Wear-Item Reserve for Bengaluru Roads",
                    detail = "Heavier EV torque & rough road patches accelerate tyre wear; rotate & align every 5,000–10,000 km",
                    verified = false,
                ),
            ),
        )
    }

    val monthlyKm = (monthlyKmInput.toIntOrNull() ?: 1200).coerceIn(50, 15000)
    val efficiencyVal = (efficiencyInput.toDoubleOrNull() ?: 15.0).coerceIn(1.0, 150.0)
    val baseUnitPrice = (unitPriceInput.toDoubleOrNull() ?: 100.0).coerceIn(1.0, 300.0)

    val effectiveUnitPrice = if (powertrainMode == GuardPowertrainAuditMode.BATTERY_EV) {
        val homeShare = (100 - fastChargeSharePct) / 100.0
        val dcShare = fastChargeSharePct / 100.0
        val publicDcTariff = (baseUnitPrice * 2.4).coerceAtLeast(18.0)
        (baseUnitPrice * homeShare) + (publicDcTariff * dcShare)
    } else {
        baseUnitPrice
    }

    val costPerKmInr = effectiveUnitPrice / efficiencyVal
    val monthlyEnergySpendInr = (monthlyKm * costPerKmInr).roundToInt()
    val monthlyMaintenanceReserveInr = (powertrainMode.annualMaintenanceReserveInr / 12.0).roundToInt()
    val totalMonthlyRunRateInr = monthlyEnergySpendInr + monthlyMaintenanceReserveInr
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
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "Running Cost & Energy Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = String.format(Locale.US, "₹%.2f/km", costPerKmInr),
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Cost/km, home vs. DC charging mix & monthly maintenance reserve:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GuardPowertrainAuditMode.entries.forEach { mode ->
                    FilterChip(
                        selected = powertrainMode == mode,
                        onClick = {
                            powertrainMode = mode
                            efficiencyInput = mode.defaultEfficiency
                            unitPriceInput = mode.defaultUnitPriceInr
                        },
                        label = { Text(mode.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = monthlyKmInput,
                    onValueChange = { monthlyKmInput = it.filter(Char::isDigit).take(5) },
                    label = { Text("Monthly km") },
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
                    value = efficiencyInput,
                    onValueChange = { efficiencyInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                    label = { Text("Eff. (${powertrainMode.energyUnitLabel})") },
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
                    value = unitPriceInput,
                    onValueChange = { unitPriceInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) },
                    label = { Text(if (powertrainMode == GuardPowertrainAuditMode.BATTERY_EV) "Home ₹/kWh" else "Fuel ₹/L") },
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

            if (powertrainMode == GuardPowertrainAuditMode.BATTERY_EV) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("DC Fast %:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    listOf(0, 20, 50, 80).forEach { pct ->
                        FilterChip(
                            selected = fastChargeSharePct == pct,
                            onClick = { fastChargeSharePct = pct },
                            label = { Text("$pct%", style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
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
                    RunningMetricRow(
                        label = "Energy Cost/km & Monthly Fuel/Power Spend",
                        value = String.format(Locale.US, "₹%.2f/km • ₹%s/mo", costPerKmInr, inrFormat.format(monthlyEnergySpendInr)),
                        valueColor = Gold,
                    )
                    RunningMetricRow(
                        label = "Est. Monthly Energy + Service Reserve ($monthlyKm km)",
                        value = "₹${inrFormat.format(totalMonthlyRunRateInr)}/mo (Incl. ₹${inrFormat.format(monthlyMaintenanceReserveInr)}/mo maint.)",
                        valueColor = Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${powertrainMode.powertrainGuidance} ($verifiedCount/${checklist.size} audit items checked)",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareRunningCostAudit(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        powertrainLabel = powertrainMode.label,
                        monthlyKm = monthlyKm,
                        costPerKm = costPerKmInr,
                        monthlyEnergyFormatted = inrFormat.format(monthlyEnergySpendInr),
                        totalMonthlyFormatted = inrFormat.format(totalMonthlyRunRateInr),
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
private fun RunningMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareRunningCostAudit(
    context: Context,
    vehicleTitle: String,
    powertrainLabel: String,
    monthlyKm: Int,
    costPerKm: Double,
    monthlyEnergyFormatted: String,
    totalMonthlyFormatted: String,
) {
    val perKmText = String.format(Locale.US, "₹%.2f/km", costPerKm)
    val summary = """
        I WANT — Running Cost & Energy Audit
        Vehicle: $vehicleTitle | Powertrain: $powertrainLabel | Monthly Distance: $monthlyKm km
        Energy Cost: $perKmText (₹$monthlyEnergyFormatted/mo) | Est. Monthly Energy + Maintenance Reserve: ₹$totalMonthlyFormatted/mo
        Checklist: Track real tank-to-tank / kWh efficiency, factor home vs. DC charging mix & reserve for tyres/service.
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
