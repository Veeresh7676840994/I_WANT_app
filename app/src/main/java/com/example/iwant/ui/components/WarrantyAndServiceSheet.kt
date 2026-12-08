package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BuildCircle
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

private enum class WarrantyPlanTier(
    val label: String,
    val coverageYears: Int,
    val coverageKm: Int,
    val pricePercentOfExShowroom: Double,
) {
    STANDARD_OEM("Standard OEM Warranty (Included)", 3, 100000, 0.0),
    EXTENDED_5YR("5-Year / 1.2L km Extended Shield", 5, 120000, 0.014),
    EV_BATTERY_8YR("8-Year / 1.6L km HV Battery + Motor Shield", 8, 160000, 0.018),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarrantyAndServiceBottomSheet(
    vehicleTitle: String = "Selected Vehicle",
    exShowroomInr: Int = 920000,
    isElectric: Boolean = false,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var selectedPlan by remember {
        mutableStateOf(if (isElectric) WarrantyPlanTier.EV_BATTERY_8YR else WarrantyPlanTier.EXTENDED_5YR)
    }
    var buyAtDelivery by remember { mutableStateOf(true) }
    var rejectDealerServiceAddOns by remember { mutableStateOf(true) }

    val basePlanCostInr = (exShowroomInr * selectedPlan.pricePercentOfExShowroom).roundToInt()
    val effectivePlanCostInr = if (buyAtDelivery) basePlanCostInr else (basePlanCostInr * 1.28).roundToInt()

    val baseFiveYearServiceInr = if (isElectric) 14500 else 34000
    val dealerFluffSavedInr = if (rejectDealerServiceAddOns) 16500 else 0
    val totalFiveYearMaintenanceInr = baseFiveYearServiceInr + (if (rejectDealerServiceAddOns) 0 else 16500)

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
                Icon(Icons.Rounded.BuildCircle, contentDescription = null, tint = Gold)
                Text(
                    text = "5-Yr Warranty & Service Cost Planner",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Lock OEM extended warranty at delivery & audit periodic service costs:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                WarrantyPlanTier.entries.forEach { tier ->
                    FilterChip(
                        selected = selectedPlan == tier,
                        onClick = { selectedPlan = tier },
                        label = {
                            Text(
                                text = "${tier.label} (${tier.coverageYears} Yrs / ${tier.coverageKm / 1000}k km)",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Lock Extended Warranty at Vehicle Delivery", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Avoids ~28% late-purchase slab surcharge after 90 days", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = buyAtDelivery,
                    onCheckedChange = { buyAtDelivery = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Stick Strictly to OEM Owner's Manual Schedule", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Decline unapproved engine flush, AC treatment & throttle cleaning", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = rejectDealerServiceAddOns,
                    onCheckedChange = { rejectDealerServiceAddOns = it },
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
                    WarrantyMetricRow("Extended Warranty Cost", "₹${inrFormat.format(effectivePlanCostInr)}", Gold)
                    WarrantyMetricRow("Est. 5-Yr Scheduled OEM Service", "₹${inrFormat.format(totalFiveYearMaintenanceInr)}", Color.White)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    WarrantyMetricRow(
                        label = "Service Advisor Add-On Fluff Saved",
                        value = "₹${inrFormat.format(dealerFluffSavedInr)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    Text(
                        text = "Milestones: 1st Free Check at 1,000 km / 30 days • Paid intervals every 10,000 km / 12 months.",
                        color = Color(0xFF90CAF9),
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
private fun WarrantyMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
