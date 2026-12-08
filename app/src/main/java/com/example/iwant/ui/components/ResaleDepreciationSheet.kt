package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.TrendingDown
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

private enum class ResalePowertrainCurve(
    val label: String,
    val yr3Retention: Double,
    val yr5Retention: Double,
    val yr7Retention: Double,
    val marketLiquidityNote: String,
) {
    HIGH_DEMAND_PETROL_HYBRID(
        label = "Mass-Market Petrol / Strong Hybrid / CNG",
        yr3Retention = 0.65,
        yr5Retention = 0.52,
        yr7Retention = 0.39,
        marketLiquidityNote = "Highest Bengaluru resale demand; sweet-spot exit is Year 4–5 before major suspension/clutch overhaul.",
    ),
    DIESEL_SUV_MPV(
        label = "Diesel SUV / MPV (BS-VI)",
        yr3Retention = 0.62,
        yr5Retention = 0.48,
        yr7Retention = 0.34,
        marketLiquidityNote = "Strong highway buyer demand in Karnataka; DPF & injector service logs preserve 6%–8% extra value.",
    ),
    ELECTRIC_VEHICLE(
        label = "Electric Vehicle (With Battery SoH Certificate)",
        yr3Retention = 0.54,
        yr5Retention = 0.40,
        yr7Retention = 0.27,
        marketLiquidityNote = "Best held for 6–8 years to maximize ₹5.06/unit BESCOM fuel savings rather than flipping in Year 2–3.",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResaleDepreciationBottomSheet(
    vehicleTitle: String = "Selected Vehicle",
    onRoadPriceInr: Int = 1280000,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var curve by remember { mutableStateOf(ResalePowertrainCurve.HIGH_DEMAND_PETROL_HYBRID) }
    var holdingYears by remember { mutableIntStateOf(5) }
    var fullAuthorizedServiceHistory by remember { mutableStateOf(true) }
    var zeroAccidentAndFirstOwner by remember { mutableStateOf(true) }

    val baseRetention = when (holdingYears) {
        3 -> curve.yr3Retention
        5 -> curve.yr5Retention
        else -> curve.yr7Retention
    }

    val conditionBonus = (if (fullAuthorizedServiceHistory) 0.04 else 0.0) +
        (if (zeroAccidentAndFirstOwner) 0.04 else -0.05)

    val effectiveRetention = (baseRetention + conditionBonus).coerceIn(0.18, 0.78)
    val estimatedResaleValueInr = (onRoadPriceInr * effectiveRetention).roundToInt()
    val netCapitalDepreciationInr = (onRoadPriceInr - estimatedResaleValueInr).coerceAtLeast(0)
    val monthlyCapitalCostInr = (netCapitalDepreciationInr.toDouble() / (holdingYears * 12)).roundToInt()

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
                Icon(Icons.Rounded.TrendingDown, contentDescription = null, tint = Gold)
                Text(
                    text = "Resale Curve & Sweet-Spot Exit Planner",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle (On-Road ₹${inrFormat.format(onRoadPriceInr)}) • Forecast Bengaluru resale & monthly capital burn:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ResalePowertrainCurve.entries.forEach { option ->
                    FilterChip(
                        selected = curve == option,
                        onClick = { curve = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3, 5, 7).forEach { yrs ->
                    FilterChip(
                        selected = holdingYears == yrs,
                        onClick = { holdingYears = yrs },
                        label = { Text("Sell at Year $yrs") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("100% Authorized OEM Digital Service History", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Adds +4% resale premium by proving genuine odometer & fluid intervals", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = fullAuthorizedServiceHistory,
                    onCheckedChange = { fullAuthorizedServiceHistory = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Single-Owner & Zero Structural Claim Record", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Preserves NCB trail and avoids 2nd-owner / accidental haircut", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = zeroAccidentAndFirstOwner,
                    onCheckedChange = { zeroAccidentAndFirstOwner = it },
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
                    ResaleMetricRow(
                        label = "Projected Year-$holdingYears Resale (${(effectiveRetention * 100).roundToInt()}%)",
                        value = "₹${inrFormat.format(estimatedResaleValueInr)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    ResaleMetricRow("Total $holdingYears-Year Capital Depreciation", "₹${inrFormat.format(netCapitalDepreciationInr)}", Color.White)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    ResaleMetricRow("Effective Monthly Depreciation Cost", "₹${inrFormat.format(monthlyCapitalCostInr)} / mo", Gold)
                    Text(
                        text = curve.marketLiquidityNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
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
private fun ResaleMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
