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
import androidx.compose.material.icons.rounded.CarCrash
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
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private enum class AccidentIncidentCategory(
    val label: String,
    val firRequirementNote: String,
) {
    OWN_DAMAGE_SINGLE_VEHICLE(
        label = "Own-Damage / Bumper / Minor Collision (No Injury)",
        firRequirementNote = "Police FIR is generally not mandatory for minor own-damage claims without third-party injury or property loss; capture geo-tagged spot photos & intimate insurer within 24–48 hours.",
    ),
    THIRD_PARTY_OR_HIT_AND_RUN(
        label = "Third-Party Injury / Property Damage / Hit-and-Run",
        firRequirementNote = "Mandatory: report immediately to nearest Bengaluru Traffic Police station / 112 for FIR/CSR, exchange insurance details & never settle liability informally on the spot.",
    ),
    VEHICLE_THEFT_OR_TOTAL_LOSS(
        label = "Vehicle Theft / Major Fire / Total Loss",
        firRequirementNote = "Lodge police FIR immediately, notify insurer & RTO in writing without delay, and preserve both original keys, RC, invoice & loan NOC documents.",
    ),
}

private enum class ClaimVehicleSegment(
    val label: String,
    val compulsoryDeductibleInr: Int,
) {
    TWO_WHEELER("Two-Wheeler", 100),
    CAR_UNDER_1500CC("Car / SUV (≤1500cc)", 1000),
    CAR_OVER_1500CC("Car / SUV (>1500cc)", 2000),
}

private data class ClaimAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccidentClaimSurveyorBottomSheet(
    vehicleTitle: String = "Accident Claim & Surveyor Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var incidentCategory by remember { mutableStateOf(AccidentIncidentCategory.OWN_DAMAGE_SINGLE_VEHICLE) }
    var vehicleSegment by remember { mutableStateOf(ClaimVehicleSegment.CAR_UNDER_1500CC) }
    var workshopRepairEstimateInput by remember { mutableStateOf("42000") }
    var zeroDepActive by remember { mutableStateOf(true) }
    var consumablesCoverActive by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                ClaimAuditCheckItem(
                    id = "clm_spot_photos_dl",
                    title = "Capture Wide-Angle Spot Photos, VIN/Plate & Active Driver License",
                    detail = "Verify driver held a valid DL matching vehicle class at the time of incident",
                    ready = true,
                ),
                ClaimAuditCheckItem(
                    id = "clm_intimate_before_teardown",
                    title = "Register Claim & Await Surveyor Approval Before Dismantling",
                    detail = "Never authorize workshop teardown before insurer surveyor inspects initial damage",
                    ready = true,
                ),
                ClaimAuditCheckItem(
                    id = "clm_cashless_salvage_ncb",
                    title = "Confirm Cashless Garage Network, Salvage Deduction & NCB Reset Impact",
                    detail = "Compare small repair bills against losing a 35%–50% NCB discount at next renewal",
                    ready = false,
                ),
            ),
        )
    }

    val repairEstimateInr = (workshopRepairEstimateInput.toIntOrNull() ?: 42000).coerceAtLeast(1000)
    // Indicative depreciation + consumables deduction when Zero-Dep / Consumables add-ons are absent
    val estDepreciationDeductionInr = if (zeroDepActive) 0 else (repairEstimateInr * 0.22).roundToInt()
    val estConsumablesDeductionInr = if (consumablesCoverActive) 0 else (repairEstimateInr * 0.06).roundToInt()
    val estOutOfPocketInr = vehicleSegment.compulsoryDeductibleInr +
        estDepreciationDeductionInr +
        estConsumablesDeductionInr
    val estInsurerPayoutInr = (repairEstimateInr - estOutOfPocketInr).coerceAtLeast(0)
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
                    Icon(Icons.Rounded.CarCrash, contentDescription = null, tint = Color(0xFFFFB74D))
                    Text(
                        text = "Accident Claim & Surveyor Guard",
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
                text = "$vehicleTitle • FIR/CSR rules, surveyor gate & out-of-pocket claim split:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AccidentIncidentCategory.entries.forEach { category ->
                    FilterChip(
                        selected = incidentCategory == category,
                        onClick = { incidentCategory = category },
                        label = { Text(category.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ClaimVehicleSegment.entries.forEach { segment ->
                    FilterChip(
                        selected = vehicleSegment == segment,
                        onClick = { vehicleSegment = segment },
                        label = { Text(segment.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = workshopRepairEstimateInput,
                onValueChange = { workshopRepairEstimateInput = it.filter(Char::isDigit).take(7) },
                label = { Text("Workshop Repair Estimate (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Zero-Dep Add-On", color = Color.White, style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = zeroDepActive,
                        onCheckedChange = { zeroDepActive = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                    )
                }
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Consumables Cover", color = Color.White, style = MaterialTheme.typography.bodySmall)
                    Switch(
                        checked = consumablesCoverActive,
                        onCheckedChange = { consumablesCoverActive = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 160.dp),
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
                    ClaimMetricRow(
                        label = "Est. Insurer Cashless Payout",
                        value = "~₹${inrFormat.format(estInsurerPayoutInr)} of ₹${inrFormat.format(repairEstimateInr)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    ClaimMetricRow(
                        label = "Est. Owner Out-of-Pocket (Deductible + Dep/Cons.)",
                        value = "~₹${inrFormat.format(estOutOfPocketInr)}",
                        valueColor = Gold,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = incidentCategory.firRequirementNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareClaimChecklist(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        incidentLabel = incidentCategory.label,
                        insurerPayoutFormatted = inrFormat.format(estInsurerPayoutInr),
                        outOfPocketFormatted = inrFormat.format(estOutOfPocketInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Claim & Surveyor Log", color = Gold, fontWeight = FontWeight.Bold)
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
private fun ClaimMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareClaimChecklist(
    context: Context,
    vehicleTitle: String,
    incidentLabel: String,
    insurerPayoutFormatted: String,
    outOfPocketFormatted: String,
) {
    val summary = """
        I WANT — Motor Accident Claim & Surveyor Checklist
        Vehicle: $vehicleTitle | Incident: $incidentLabel
        Est. Insurer Payout: ~₹$insurerPayoutFormatted | Est. Owner Share: ~₹$outOfPocketFormatted
        Rule: Capture spot photos, intimate insurer & await surveyor approval before workshop dismantling.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Claim Checklist via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
