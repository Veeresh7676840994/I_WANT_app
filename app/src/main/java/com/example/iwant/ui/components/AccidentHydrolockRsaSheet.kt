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
import androidx.compose.material.icons.rounded.Call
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

private enum class BreakdownScenario(
    val label: String,
    val criticalActionNote: String,
) {
    MONSOON_WATERLOGGING(
        label = "Stalled in Waterlogging / Monsoon Flood",
        criticalActionNote = "DO NOT crank starter or push-start; turn ignition OFF, disconnect negative battery terminal if safe, and call flatbed RSA.",
    ),
    COLLISION_OR_DAMAGE(
        label = "Traffic Collision / Body or Wheel Damage",
        criticalActionNote = "Move to safe shoulder if drivable, photograph scene & plates, note witness/other VRN, and log insurer claim + FIR/NCR if needed.",
    ),
    BATTERY_PUNCTURE_OR_FAULT(
        label = "Flat Tyre, Dead Battery or Warning Light Fault",
        criticalActionNote = "Use hazard blinkers & warning triangle; confirm whether RSA includes free jump-start, wheel swap, or towing up to km cap.",
    ),
}

private enum class DrivetrainTowRule(
    val label: String,
    val towMethodRequirement: String,
) {
    FWD_MANUAL_OR_2W("FWD / Two-Wheeler (Check Clearance)", "Use flatbed or wheel-lift; low front splitters/bumpers in Bengaluru traffic need ramp extensions."),
    AWD_4X4_EV_OR_AT("AWD / EV / Automatic Transmission", "Mandatory full flatbed lift—never tow drive wheels on the ground even with ignition in neutral."),
}

private data class EmergencyRsaChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val completed: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccidentHydrolockRsaBottomSheet(
    vehicleTitle: String = "Bengaluru Roadside & RSA Vault",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var scenario by remember { mutableStateOf(BreakdownScenario.MONSOON_WATERLOGGING) }
    var drivetrain by remember { mutableStateOf(DrivetrainTowRule.AWD_4X4_EV_OR_AT) }
    var towDistanceKm by remember { mutableIntStateOf(35) }
    var perKmExcessRateInput by remember { mutableStateOf("85") }
    var hasEngineProtectAddon by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                EmergencyRsaChecklistItem(
                    id = "rsa_no_crank",
                    title = "Keep Ignition OFF — Never Crank an Engine Exposed to Water",
                    detail = "Cranking draws water into cylinders and causes catastrophic hydrostatic lock damage",
                    completed = true,
                ),
                EmergencyRsaChecklistItem(
                    id = "rsa_scene_docs",
                    title = "Capture Wide & Close Photos + Video Before Moving (If Accident/Flood)",
                    detail = "Timestamped photos of water level, impact angle, dashcam clip & odometer help claim approval",
                    completed = true,
                ),
                EmergencyRsaChecklistItem(
                    id = "rsa_oem_recall",
                    title = "Verify VIN Against OEM / MoRTH Safety Recall Bulletins & Workshop Job Card",
                    detail = "Confirm free OEM recall rectification & insist on itemized damage/repair notes",
                    completed = false,
                ),
            ),
        )
    }

    val includedFreeTowKm = 50
    val extraTowKm = (towDistanceKm - includedFreeTowKm).coerceAtLeast(0)
    val excessRateInr = (perKmExcessRateInput.toIntOrNull() ?: 85).coerceIn(10, 400)
    val estimatedOutOfPocketTowInr = extraTowKm * excessRateInr
    val completedCount = checklist.count { it.completed }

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
                    Icon(Icons.Rounded.CarCrash, contentDescription = null, tint = Color(0xFFEF5350))
                    Text(
                        text = "Hydrolock, Accident & RSA Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$completedCount / ${checklist.size} Done",
                    color = if (completedCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Flood no-crank protocol, flatbed rules & RSA tow distance math:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BreakdownScenario.entries.forEach { option ->
                    FilterChip(
                        selected = scenario == option,
                        onClick = { scenario = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DrivetrainTowRule.entries.forEach { rule ->
                    FilterChip(
                        selected = drivetrain == rule,
                        onClick = { drivetrain = rule },
                        label = { Text(rule.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = perKmExcessRateInput,
                    onValueChange = { perKmExcessRateInput = it.filter(Char::isDigit).take(3) },
                    label = { Text("Extra Tow ₹/km") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1.3f),
                ) {
                    listOf(20, 50, 75, 100).forEach { km ->
                        FilterChip(
                            selected = towDistanceKm == km,
                            onClick = { towDistanceKm = km },
                            label = { Text("${km}km", style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Engine Hydrostatic Protect Add-On Active on Policy", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Covers water-ingested engine & gearbox repairs if flooded without negligent cranking", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasEngineProtectAddon,
                    onCheckedChange = { hasEngineProtectAddon = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 165.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.completed) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.completed,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(completed = checked) else it }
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
                    RsaMetricRow(
                        label = "Est. Excess Tow Charge (${towDistanceKm} km vs ${includedFreeTowKm} km Cap)",
                        value = if (estimatedOutOfPocketTowInr > 0) "₹${inrFormat.format(estimatedOutOfPocketTowInr)} ($extraTowKm km extra)" else "₹0 (Within ${includedFreeTowKm} km Cap)",
                        valueColor = if (estimatedOutOfPocketTowInr > 0) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    RsaMetricRow(
                        label = "Engine Protect Cover Status",
                        value = if (hasEngineProtectAddon) "Active Add-On (Do Not Crank)" else "Not Selected (High Flood Risk)",
                        valueColor = if (hasEngineProtectAddon) Color(0xFF66BB6A) else Color(0xFFEF5350),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${scenario.criticalActionNote} ${drivetrain.towMethodRequirement}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { dialEmergencyHelpline(context, "112") },
                    border = BorderStroke(1.dp, Color(0xFFEF5350)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = Color(0xFFEF5350), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call 112 Emergency", color = Color(0xFFEF5350), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareRsaIncidentLog(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            scenarioLabel = scenario.label,
                            towKm = towDistanceKm,
                            excessTowFormatted = inrFormat.format(estimatedOutOfPocketTowInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share RSA Log", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun RsaMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun dialEmergencyHelpline(context: Context, number: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "Dial $number for emergency roadside assistance", Toast.LENGTH_SHORT).show()
    }
}

private fun shareRsaIncidentLog(
    context: Context,
    vehicleTitle: String,
    scenarioLabel: String,
    towKm: Int,
    excessTowFormatted: String,
) {
    val log = """
        I WANT — Roadside / Flood / Accident Log
        Vehicle: $vehicleTitle
        Situation: $scenarioLabel
        Estimated Tow Distance: $towKm km | Est. Excess Tow Cost: ₹$excessTowFormatted
        Safety Rule: Ignition OFF if waterlogged; flatbed/wheel-lift only for AWD/EV/AT & low bumpers.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, log)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Incident Log via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
