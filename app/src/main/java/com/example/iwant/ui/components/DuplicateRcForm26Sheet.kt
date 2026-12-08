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
import androidx.compose.material.icons.rounded.FindInPage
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

private enum class Form26VehicleClass(
    val label: String,
    val rule81DuplicateFeeInr: Int,
    val smartCardFeeInr: Int,
) {
    TWO_WHEELER("Two-Wheeler (Bike / Scooter)", 150, 200),
    PRIVATE_CAR_LMV("Private Car / SUV (LMV)", 300, 200),
}

private enum class Form26RcLossScenario(
    val label: String,
    val scenarioGuidance: String,
) {
    LOST_OR_STOLEN_RC(
        label = "RC Lost or Stolen (Police Report Required)",
        scenarioGuidance = "File an FIR / lost-property report with police (including Karnataka e-Lost / police station acknowledgment), verify Vahan RC record, and submit Form 26 on Parivahan Vahan.",
    ),
    MUTILATED_OR_DEFACED_RC(
        label = "RC Torn, Faded or Mutilated (Surrender Damaged Card)",
        scenarioGuidance = "Submit Form 26 on Parivahan Vahan and surrender the damaged/illegible Smart Card RC at the registering KA RTO alongside chassis pencil print & valid vehicle papers.",
    ),
}

private data class Form26CheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuplicateRcForm26BottomSheet(
    vehicleTitle: String = "Duplicate RC (Form 26 / CMVR Rule 53)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(Form26VehicleClass.PRIVATE_CAR_LMV) }
    var lossScenario by remember { mutableStateOf(Form26RcLossScenario.LOST_OR_STOLEN_RC) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }
    var policeOrSurrenderProofReady by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                Form26CheckItem(
                    id = "f26_form26_police_rc",
                    title = "Form 26 + Police FIR/Lost Report (Or Mutilated RC) & Chassis Print",
                    detail = "Confirm registration number, chassis/engine digits & owner details match Vahan",
                    ready = true,
                ),
                Form26CheckItem(
                    id = "f26_ins_puc_challan",
                    title = "Active Motor Insurance, Valid PUCC & Zero Pending BTP E-Challans",
                    detail = "Clear pending challans first so Vahan Form 26 processing isn't delayed",
                    ready = true,
                ),
                Form26CheckItem(
                    id = "f26_hpt_id_proof",
                    title = "Owner ID/Address Proof + Lender NOC / Hypothecation Check (If Financed)",
                    detail = "Ensure financier details match Vahan or attach lender clearance if loan is active/closed",
                    ready = false,
                ),
            ),
        )
    }

    val estimatedRtoFeeInr = vehicleClass.rule81DuplicateFeeInr + vehicleClass.smartCardFeeInr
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
                    Icon(Icons.Rounded.FindInPage, contentDescription = null, tint = Gold)
                    Text(
                        text = "Duplicate RC (Form 26)",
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
                text = "$vehicleTitle • CMVR Rule 53 duplicate card, FIR/surrender check & fee:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Form26RcLossScenario.entries.forEach { scenario ->
                    FilterChip(
                        selected = lossScenario == scenario,
                        onClick = { lossScenario = scenario },
                        label = { Text(scenario.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Form26VehicleClass.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Police FIR/Lost Report or Mutilated Card Ready", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Required alongside Form 26 before KA RTO issues replacement Smart Card RC", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = policeOrSurrenderProofReady,
                    onCheckedChange = { policeOrSurrenderProofReady = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vehicle Under Active Loan / Hypothecation", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Financier confirmation / NOC may be required when hypothecation is active", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveHypothecation,
                    onCheckedChange = { hasActiveHypothecation = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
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
                    DuplicateRcMetricRow(
                        label = "Est. Rule 81 Duplicate + Smart Card Fee",
                        value = "₹${inrFormat.format(estimatedRtoFeeInr)}",
                        valueColor = Gold,
                    )
                    DuplicateRcMetricRow(
                        label = "Supporting Proof Readiness",
                        value = if (policeOrSurrenderProofReady) {
                            "FIR / Surrender Proof Ready ($readyCount/${checklist.size})"
                        } else {
                            "Obtain Police FIR / Lost Report First"
                        },
                        valueColor = if (policeOrSurrenderProofReady) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = lossScenario.scenarioGuidance,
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
                    onClick = { openParivahanForm26Portal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Form 26 on Vahan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareForm26Checklist(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            scenarioLabel = lossScenario.label,
                            estimatedFeeFormatted = inrFormat.format(estimatedRtoFeeInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Checklist", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun DuplicateRcMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanForm26Portal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareForm26Checklist(
    context: Context,
    vehicleTitle: String,
    scenarioLabel: String,
    estimatedFeeFormatted: String,
) {
    val summary = """
        I WANT — Duplicate RC (Form 26 / CMVR Rule 53)
        Vehicle: $vehicleTitle | Case: $scenarioLabel
        Estimated Rule 81 + Smart Card Fee: ₹$estimatedFeeFormatted
        Checklist: Form 26 on Parivahan Vahan, police FIR/lost report or mutilated RC, active insurance, valid PUC, zero challans & hypothecation check.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Form 26 Checklist via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
