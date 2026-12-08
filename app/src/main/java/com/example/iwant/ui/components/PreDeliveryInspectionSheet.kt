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
import androidx.compose.material.icons.automirrored.rounded.FactCheck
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

private enum class OemVinMonthFormat(
    val label: String,
    val decodingRuleNote: String,
) {
    MARUTI_HYUNDAI_TATA_MAHINDRA(
        label = "Maruti / Hyundai / Tata / Mahindra (18th/19th Char)",
        decodingRuleNote = "10th char = Year (R=2024, S=2025, T=2026); Month code at 12th/18th/19th char (A–M excluding I = Jan–Dec).",
    ),
    HONDA_TOYOTA_KIA_VW_SKODA(
        label = "Honda / Toyota / Kia / VW-Skoda (9th/10th/12th Char)",
        decodingRuleNote = "10th char = Model Year (T=2026); verify Form 22 & OEM firewall plate for exact month of manufacture.",
    ),
    TWO_WHEELER_HERO_HONDA_BAJAJ_TVS(
        label = "Two-Wheeler (Hero / Honda / Bajaj / TVS / Yamaha)",
        decodingRuleNote = "Check headstock 17-char VIN (10th char Year) + Form 22 roadworthiness certificate date before RTO punch.",
    ),
}

private data class PdiChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val passed: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreDeliveryInspectionBottomSheet(
    vehicleTitle: String = "New Vehicle Stockyard PDI (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var vinInput by remember { mutableStateOf("") }
    var odometerKmInput by remember { mutableStateOf("28") }
    var oemFormat by remember { mutableStateOf(OemVinMonthFormat.MARUTI_HYUNDAI_TATA_MAHINDRA) }
    var rtoTaxNotYetPaid by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                PdiChecklistItem(
                    id = "pdi_vin_form22",
                    title = "Match 17-Char Stamped Chassis VIN & Engine No. Against Form 22",
                    detail = "Verify 10th VIN char = T (2026) & confirm car is under 90 days old from factory dispatch",
                    passed = true,
                ),
                PdiChecklistItem(
                    id = "pdi_paint_glass",
                    title = "Daylight Paint & Panel-Gap Scan + OEM Window Glass & Tyre DOT Match",
                    detail = "All 5 tyres (incl. spare) & all window panes must share matching 2026 week/year codes",
                    passed = true,
                ),
                PdiChecklistItem(
                    id = "pdi_electronics_ac",
                    title = "Cold-Start Idle, AC Compressor Cooling, Infotainment, Cameras & Warning Lights",
                    detail = "Ensure zero check-engine/ABS/airbag warnings & verify 2 physical keys + tool kit/jack",
                    passed = false,
                ),
                PdiChecklistItem(
                    id = "pdi_rto_hold",
                    title = "Authorize RTO Road-Tax Payment ONLY After Signing PDI Chassis Approval",
                    detail = "Once KA road tax is paid on Vahan, chassis allotment cannot be reversed",
                    passed = false,
                ),
            ),
        )
    }

    val cleanVin = vinInput.trim().uppercase()
    val decodedYearLabel = when (cleanVin.getOrNull(9)) {
        'T' -> "2026 Model Year (Code T)"
        'S' -> "2025 Model Year (Code S — Demand Heavy Discount)"
        'R' -> "2024 Model Year (Code R — Reject / Old Stock)"
        null -> "Enter 17-Char VIN to Decode 10th Char Year"
        else -> "Year Code '${cleanVin[9]}' — Verify Form 22 Date"
    }

    val odoKm = (odometerKmInput.toIntOrNull() ?: 28).coerceAtLeast(0)
    val odoWithinFactoryLimit = odoKm <= 60
    val passedCount = checklist.count { it.passed }
    val readyForRtoRegistration = (passedCount == checklist.size) && odoWithinFactoryLimit && rtoTaxNotYetPaid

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
                    Icon(Icons.AutoMirrored.Rounded.FactCheck, contentDescription = null, tint = Gold)
                    Text(
                        text = "Stockyard PDI & VIN Year Decoder",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$passedCount / ${checklist.size} Passed",
                    color = if (readyForRtoRegistration) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Inspect chassis age, odometer & paint before KA RTO tax punch:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = vinInput,
                    onValueChange = { vinInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(17) },
                    label = { Text("17-Char VIN (${cleanVin.length}/17)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = odometerKmInput,
                    onValueChange = { odometerKmInput = it.filter(Char::isDigit).take(4) },
                    label = { Text("Odo (km)") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OemVinMonthFormat.entries.forEach { format ->
                    FilterChip(
                        selected = oemFormat == format,
                        onClick = { oemFormat = format },
                        label = { Text(format.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("RTO Registration & Road Tax Held Until PDI Sign-Off", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Protects your right to reject a defective chassis before Vahan registration", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = rtoTaxNotYetPaid,
                    onCheckedChange = { rtoTaxNotYetPaid = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 185.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.passed) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.passed,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(passed = checked) else it }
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
                    PdiMetricRow("Decoded VIN Model Year", decodedYearLabel, Gold)
                    PdiMetricRow(
                        label = "Stockyard Odometer Check ($odoKm km)",
                        value = if (odoWithinFactoryLimit) "Normal Delivery Run (≤ 60 km)" else "HIGH ODO (> 60 km — Verify Reason)",
                        valueColor = if (odoWithinFactoryLimit) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = oemFormat.decodingRuleNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    sharePdiApprovalNote(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        vin = cleanVin.ifBlank { "Verify Stamped VIN" },
                        yearStatus = decodedYearLabel,
                        odoKm = odoKm,
                        passedCount = passedCount,
                        totalCount = checklist.size,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Stockyard PDI & Chassis Sign-Off", color = Gold, fontWeight = FontWeight.Bold)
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
private fun PdiMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun sharePdiApprovalNote(
    context: Context,
    vehicleTitle: String,
    vin: String,
    yearStatus: String,
    odoKm: Int,
    passedCount: Int,
    totalCount: Int,
) {
    val report = """
        I WANT — Pre-Delivery Inspection (PDI) Record
        Vehicle: $vehicleTitle
        Inspected VIN / Chassis: $vin ($yearStatus)
        Stockyard Odometer Reading: $odoKm km
        Checklist Score: $passedCount / $totalCount Passed
        Instruction: Proceed with Karnataka RTO registration & invoicing strictly for this exact verified VIN/Engine number.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, report)
    }
    val chooser = Intent.createChooser(sendIntent, "Share PDI Record via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
