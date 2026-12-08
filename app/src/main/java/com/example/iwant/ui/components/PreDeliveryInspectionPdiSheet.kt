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

private enum class PdiVehicleContext(
    val label: String,
    val inspectionTip: String,
) {
    NEW_SHOWROOM("New Showroom Delivery (PDI)", "Inspect in daylight before registering or signing final gate pass; log any transit/paint blemishes on the PDI sheet."),
    PRE_OWNED_HANDOVER("Pre-Owned Buyer Inspection", "Match chassis/engine stamping to Smart Card RC, check service history & odometer consistency, and verify zero accident structural repairs."),
}

private data class PdiGuardChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val passed: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreDeliveryInspectionPdiBottomSheet(
    vehicleTitle: String = "Pre-Delivery Inspection (PDI) Guard",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var pdiContext by remember { mutableStateOf(PdiVehicleContext.NEW_SHOWROOM) }
    var expectedOdometerKmInput by remember { mutableStateOf("35") }
    var vinMatchesDocuments by remember { mutableStateOf(true) }

    var checks by remember {
        mutableStateOf(
            listOf(
                PdiGuardChecklistItem(
                    id = "pdi_vin_chassis",
                    title = "Chassis & Engine Number Stamping Matches RC / Invoice / Form 22",
                    detail = "Verify exact alphanumeric characters & manufacturing year/month code",
                    passed = true,
                ),
                PdiGuardChecklistItem(
                    id = "pdi_paint_glass_tyres",
                    title = "Body Panels, Paint Finish, Glass Codes & Tyre DOT / Tread Inspected",
                    detail = "Check door/bonnet gaps, orange-peel/repaints, window markings & tyre wear/age",
                    passed = true,
                ),
                PdiGuardChecklistItem(
                    id = "pdi_electrics_fluids",
                    title = "Instrument Cluster Warning Lights, Lights, Wipers, AC & Fluid Levels Tested",
                    detail = "Confirm no persistent ABS/airbag/check-engine warnings & check key/tool/jack kit",
                    passed = false,
                ),
            ),
        )
    }

    val maxExpectedOdoKm = (expectedOdometerKmInput.toIntOrNull() ?: 35).coerceAtLeast(0)
    val passedCount = checks.count { it.passed }
    val blockersCount = (checks.size - passedCount) + (if (!vinMatchesDocuments) 1 else 0)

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
                        text = "Pre-Delivery Inspection (PDI)",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (blockersCount == 0) "GO FOR DELIVERY" else "$blockersCount Open",
                    color = if (blockersCount == 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • VIN/chassis check, odometer threshold & physical inspection log:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PdiVehicleContext.entries.forEach { option ->
                    FilterChip(
                        selected = pdiContext == option,
                        onClick = { pdiContext = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = expectedOdometerKmInput,
                onValueChange = { expectedOdometerKmInput = it.filter(Char::isDigit).take(7) },
                label = { Text("Expected Max Odometer Reading (km)") },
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
                    Text("Physical VIN / Chassis & Engine Stamping Verified", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Never finalize delivery or transfer paperwork if chassis/engine numbers mismatch", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vinMatchesDocuments,
                    onCheckedChange = { vinMatchesDocuments = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 175.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checks, key = { it.id }) { item ->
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
                                    checks = checks.map { if (it.id == item.id) it.copy(passed = checked) else it }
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
                    PdiSummaryRow(
                        label = "Inspection Progress ($passedCount/${checks.size} Passed)",
                        value = "Odometer Benchmark: ≤ $maxExpectedOdoKm km",
                        valueColor = Gold,
                    )
                    PdiSummaryRow(
                        label = "Delivery Sign-Off Status",
                        value = if (blockersCount == 0) "Clear — Ready for Handover" else "Hold — $blockersCount Item(s) to Resolve",
                        valueColor = if (blockersCount == 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = pdiContext.inspectionTip,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    sharePdiReport(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        modeLabel = pdiContext.label,
                        passedCount = passedCount,
                        totalChecks = checks.size,
                        maxOdoKm = maxExpectedOdoKm,
                        vinVerified = vinMatchesDocuments,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share PDI Inspection Log", color = Gold, fontWeight = FontWeight.Bold)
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
private fun PdiSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun sharePdiReport(
    context: Context,
    vehicleTitle: String,
    modeLabel: String,
    passedCount: Int,
    totalChecks: Int,
    maxOdoKm: Int,
    vinVerified: Boolean,
) {
    val report = """
        I WANT — Pre-Delivery Inspection (PDI) Log
        Vehicle: $vehicleTitle | Context: $modeLabel
        Checks Passed: $passedCount / $totalChecks | VIN/Chassis Verified: ${if (vinVerified) "Yes" else "Pending"}
        Odometer Benchmark: ≤ $maxOdoKm km
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, report)
    }
    val chooser = Intent.createChooser(sendIntent, "Share PDI Log via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
