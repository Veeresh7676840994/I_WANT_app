package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.LocalShipping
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

private enum class CommercialVehicleClass(
    val label: String,
    val tenToFifteenYrFeeInr: Int,
    val fifteenToTwentyYrFeeInr: Int,
    val overTwentyYrFeeInr: Int,
) {
    TWO_WHEELER_COMMERCIAL("Commercial 2W (Delivery / Bike)", 400, 1000, 2000),
    THREE_WHEELER_AUTO("Three-Wheeler (Auto / Cargo)", 600, 3000, 7000),
    LIGHT_COMMERCIAL_CAB("Light Motor Vehicle (Cab / Pickup)", 600, 5000, 15000),
    MEDIUM_GOODS_PASSENGER("Medium Goods / Passenger", 1000, 10000, 20000),
    HEAVY_GOODS_PASSENGER("Heavy Goods / Passenger (Truck / Bus)", 1000, 12500, 25000),
}

private enum class CommercialAgeBracket(val label: String) {
    UP_TO_10_YRS("0–10 Yrs"),
    TEN_TO_15_YRS("10–15 Yrs"),
    FIFTEEN_TO_20_YRS("15–20 Yrs"),
    ABOVE_20_YRS("20+ Yrs"),
}

private data class FleetCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommercialFleetComplianceBottomSheet(
    vehicleTitle: String = "Commercial / Fleet Vehicle (KA)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(CommercialVehicleClass.LIGHT_COMMERCIAL_CAB) }
    var ageBracket by remember { mutableStateOf(CommercialAgeBracket.TEN_TO_15_YRS) }
    var daysPastFcExpiry by remember { mutableIntStateOf(0) }
    var pendingChallansFreezePermit by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                FleetCheckItem(
                    id = "fc_slot",
                    title = "Book Fitness Test / ATS Slot Before Expiry (Annual After Age 8)",
                    detail = "Transport vehicles renew every 2 yrs until age 8, then annually thereafter",
                    ready = true,
                ),
                FleetCheckItem(
                    id = "fc_challans",
                    title = "Clear All Pending BTP / Parivahan Challans Before Permit Renewal",
                    detail = "Unpaid challans can freeze permit renewal or transfer on Vahan",
                    ready = true,
                ),
                FleetCheckItem(
                    id = "fc_elv_clock",
                    title = "Track 180-Day Post-Lapse Window Before Vahan ELV Flag",
                    detail = "Extended FC expiry without a Fit result can trigger End-of-Life classification",
                    ready = false,
                ),
                FleetCheckItem(
                    id = "fc_permit_ins",
                    title = "Verify Commercial Policy Endorsement, PUC & Permit Validity Match",
                    detail = "Confirm exact fee & state rules on Parivahan before paying",
                    ready = false,
                ),
            ),
        )
    }

    val baseFitnessFeeInr = when (ageBracket) {
        CommercialAgeBracket.UP_TO_10_YRS -> if (vehicleClass == CommercialVehicleClass.TWO_WHEELER_COMMERCIAL) 400 else 1000
        CommercialAgeBracket.TEN_TO_15_YRS -> vehicleClass.tenToFifteenYrFeeInr
        CommercialAgeBracket.FIFTEEN_TO_20_YRS -> vehicleClass.fifteenToTwentyYrFeeInr
        CommercialAgeBracket.ABOVE_20_YRS -> vehicleClass.overTwentyYrFeeInr
    }

    val rule81DelayExposureInr = daysPastFcExpiry * 50
    val totalFeeExposureInr = baseFitnessFeeInr + rule81DelayExposureInr
    val elvFlagWarning = daysPastFcExpiry >= 180
    val readyCount = checklist.count { it.ready }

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
                    Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = Gold)
                    Text(
                        text = "Commercial FC, Permit & ELV Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • 10-yr FC fee slabs, permit/challan check & 180-day ELV clock:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                CommercialVehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                CommercialAgeBracket.entries.forEach { bracket ->
                    FilterChip(
                        selected = ageBracket == bracket,
                        onClick = { ageBracket = bracket },
                        label = { Text(bracket.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 30, 90, 180).forEach { overdueDays ->
                    FilterChip(
                        selected = daysPastFcExpiry == overdueDays,
                        onClick = { daysPastFcExpiry = overdueDays },
                        label = { Text(if (overdueDays == 0) "Active / On Time" else "+$overdueDays d Overdue") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pending Challans Blocking Permit / Transfer", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Settle open challans first so Vahan permit & FC workflows proceed", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = pendingChallansFreezePermit,
                    onCheckedChange = { pendingChallansFreezePermit = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 175.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.ready) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.ready,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(ready = checked) else it }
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
                    FleetMetricRow("Fitness Renewal Fee (${ageBracket.label})", "₹${inrFormat.format(baseFitnessFeeInr)}", Color.White)
                    if (daysPastFcExpiry > 0) {
                        FleetMetricRow("Overdue Rule 81 Meter ($daysPastFcExpiry d × ₹50)", "+₹${inrFormat.format(rule81DelayExposureInr)}", Color(0xFFFFB74D))
                    }
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    FleetMetricRow("Estimated FC Renewal Exposure", "₹${inrFormat.format(totalFeeExposureInr)}", Gold)
                    Text(
                        text = when {
                            elvFlagWarning -> "ELV Clock Alert: 180+ days past expiry risks End-of-Life flagging on Vahan; verify live status & compare RVSF scrappage."
                            pendingChallansFreezePermit -> "Permit Hold Risk: Clear pending e-challans on Parivahan before initiating permit or fitness renewal."
                            else -> "Verify exact state & ATS charges on Parivahan before payment; commercial permits do not transfer automatically with a used vehicle."
                        },
                        color = if (elvFlagWarning || pendingChallansFreezePermit) Color(0xFFFFB74D) else Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openParivahanFitnessPermitPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Parivahan Fitness & Permit Services", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun FleetMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanFitnessPermitPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://parivahan.gov.in/en/content/other-services-page"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan services", Toast.LENGTH_SHORT).show()
    }
}
