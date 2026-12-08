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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WaterDrop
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

private enum class WaterDepthScenario(
    val label: String,
    val riskSeverity: String,
    val guidance: String,
) {
    SHALLOW_STANDING_WATER(
        label = "Shallow Water (< Half Tyre / Below Sill)",
        riskSeverity = "Moderate Watch",
        guidance = "Drive steadily in low gear without abrupt waves; test brakes gently once clear of waterlogged stretches.",
    ),
    DEEP_UNDERPASS_STALL(
        label = "Stalled in Deep Water / Flooded Underpass",
        riskSeverity = "High Hydrolock Risk",
        guidance = "Do NOT crank the starter or push-start; turn ignition off, disconnect negative battery terminal if safe, and request flatbed/RSA tow.",
    ),
}

private data class MonsoonHydrolockChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonsoonHydrolockRsaBottomSheet(
    vehicleTitle: String = "Monsoon & RSA Guard (Bengaluru)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var scenario by remember { mutableStateOf(WaterDepthScenario.DEEP_UNDERPASS_STALL) }
    var estEngineRepairInput by remember { mutableStateOf("85000") }
    var hasEngineProtectAddon by remember { mutableStateOf(true) }
    var rsaActiveOnPolicy by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                MonsoonHydrolockChecklistItem(
                    id = "mon_no_crank",
                    title = "Zero Starter Cranking If Engine Stalled in Standing Water",
                    detail = "Prevents hydrostatic lock & bent connecting rods if water entered intake/exhaust",
                    ready = true,
                ),
                MonsoonHydrolockChecklistItem(
                    id = "mon_rsa_hazard",
                    title = "Hazard Lights On, Move to Safe Shoulder & Log Policy / RSA Helpline",
                    detail = "Keep insurance policy number, chassis/VRN & exact Bengaluru landmark/pin ready",
                    ready = true,
                ),
                MonsoonHydrolockChecklistItem(
                    id = "mon_plug_oil_check",
                    title = "Have Workshop Inspect Spark Plugs / Glow Plugs, Air Filter & Oil Dipstick",
                    detail = "Milky/emulsified engine oil or wet intake/filter signals water ingress before restart",
                    ready = false,
                ),
            ),
        )
    }

    val engineRepairCostInr = (estEngineRepairInput.toIntOrNull() ?: 85000).coerceAtLeast(5000)
    val estCoveredByEngineAddonInr = if (hasEngineProtectAddon) {
        (engineRepairCostInr * 0.90).roundToInt()
    } else {
        0
    }
    val estUninsuredExposureInr = (engineRepairCostInr - estCoveredByEngineAddonInr).coerceAtLeast(0)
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
                    Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = Color(0xFF90CAF9))
                    Text(
                        text = "Monsoon Hydrolock & RSA Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = scenario.riskSeverity,
                    color = if (scenario == WaterDepthScenario.DEEP_UNDERPASS_STALL) Color(0xFFEF5350) else Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Stop-crank rule, Engine Protect check & RSA readiness ($readyCount/${checklist.size} ready):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                WaterDepthScenario.entries.forEach { option ->
                    FilterChip(
                        selected = scenario == option,
                        onClick = { scenario = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = estEngineRepairInput,
                onValueChange = { estEngineRepairInput = it.filter(Char::isDigit).take(7) },
                label = { Text("Est. Hydrostatic / Engine Repair Cost (₹)") },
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Engine & Gearbox Hydrostatic Protect Active", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Standard policies may exclude water-ingression engine damage without this add-on", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasEngineProtectAddon,
                    onCheckedChange = { hasEngineProtectAddon = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("24x7 Roadside Assistance (RSA) Tow Active", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Helps arrange recovery/towing from waterlogged roads to workshop", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = rsaActiveOnPolicy,
                    onCheckedChange = { rsaActiveOnPolicy = it },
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
                    MonsoonMetricRow(
                        label = "Est. Add-On Coverage vs. Out-of-Pocket Exposure",
                        value = "~₹${inrFormat.format(estCoveredByEngineAddonInr)} covered / ₹${inrFormat.format(estUninsuredExposureInr)} exposed",
                        valueColor = if (hasEngineProtectAddon) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    MonsoonMetricRow(
                        label = "Roadside Assistance (RSA) Status",
                        value = if (rsaActiveOnPolicy) "Active on Policy" else "Verify RSA / Paid Towing",
                        valueColor = if (rsaActiveOnPolicy) Color(0xFF90CAF9) else Gold,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = scenario.guidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareMonsoonEmergencyNote(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        scenarioLabel = scenario.label,
                        exposureFormatted = inrFormat.format(estUninsuredExposureInr),
                        rsaActive = rsaActiveOnPolicy,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Monsoon & RSA Action Note", color = Gold, fontWeight = FontWeight.Bold)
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
private fun MonsoonMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareMonsoonEmergencyNote(
    context: Context,
    vehicleTitle: String,
    scenarioLabel: String,
    exposureFormatted: String,
    rsaActive: Boolean,
) {
    val note = """
        I WANT — Monsoon Waterlogging & RSA Checklist
        Vehicle: $vehicleTitle | Condition: $scenarioLabel
        Est. Uninsured Engine Exposure: ~₹$exposureFormatted | RSA Active: ${if (rsaActive) "Yes" else "Check / Arrange Tow"}
        Rule: Do not crank a stalled engine in deep water; log photos, policy details & tow/RSA dispatch.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, note)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Monsoon Checklist via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
