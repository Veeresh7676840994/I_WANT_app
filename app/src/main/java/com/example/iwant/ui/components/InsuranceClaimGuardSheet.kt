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
import androidx.compose.material.icons.rounded.Shield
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

private enum class ClaimModeType(
    val label: String,
    val workflowGuidance: String,
) {
    CASHLESS_NETWORK(
        label = "Cashless Claim at Network Workshop",
        workflowGuidance = "Coordinate survey approval with the network workshop & insurer before repairs begin; confirm policy IDV, add-ons & compulsory excess.",
    ),
    REIMBURSEMENT_CLAIM(
        label = "Reimbursement Claim (Pay & Claim Back)",
        workflowGuidance = "Retain itemized tax invoices, original payment proofs, survey report, discharge voucher & photos/FIR/GD entry for insurer settlement.",
    ),
}

private data class InsuranceClaimGuardChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsuranceClaimGuardBottomSheet(
    vehicleTitle: String = "Motor Insurance Claim Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var claimMode by remember { mutableStateOf(ClaimModeType.CASHLESS_NETWORK) }
    var repairEstimateInput by remember { mutableStateOf("42000") }
    var hasZeroDepAddon by remember { mutableStateOf(true) }
    var disputeOrDelayEscalation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                InsuranceClaimGuardChecklistItem(
                    id = "clm_intimate_photos",
                    title = "Notify Insurer Immediately & Capture Scene / Damage Photos",
                    detail = "Record date, location, odometer, dashcam/photos & police/FIR/GD copy if required",
                    ready = true,
                ),
                InsuranceClaimGuardChecklistItem(
                    id = "clm_policy_rc_dl",
                    title = "Verify Active Policy Schedule, RC, Driver's Licence & Valid PUCC",
                    detail = "Ensure valid driving licence class & active PUC at the time of incident",
                    ready = true,
                ),
                InsuranceClaimGuardChecklistItem(
                    id = "clm_survey_gro",
                    title = "Track Surveyor Assessment & Escalate to GRO / Ombudsman If Unresolved",
                    detail = "Keep written claim reference & surveyor notes; escalate unfair deductions/delays to Insurer GRO or Insurance Ombudsman",
                    ready = false,
                ),
            ),
        )
    }

    val repairEstimateInr = (repairEstimateInput.toIntOrNull() ?: 42000).coerceAtLeast(1000)
    val estimatedDeductionInr = if (hasZeroDepAddon) {
        (repairEstimateInr * 0.05 + 1000).roundToInt()
    } else {
        (repairEstimateInr * 0.22 + 1500).roundToInt()
    }.coerceAtMost(repairEstimateInr)

    val estOutOfPocketInr = if (claimMode == ClaimModeType.CASHLESS_NETWORK) {
        estimatedDeductionInr
    } else {
        repairEstimateInr
    }
    val estNetSettlementInr = (repairEstimateInr - estimatedDeductionInr).coerceAtLeast(0)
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
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = Gold)
                    Text(
                        text = "Insurance Claim & Ombudsman Guard",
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
                text = "$vehicleTitle • Cashless vs. reimbursement, Zero-Dep impact & GRO/Ombudsman path:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClaimModeType.entries.forEach { mode ->
                    FilterChip(
                        selected = claimMode == mode,
                        onClick = { claimMode = mode },
                        label = { Text(mode.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = repairEstimateInput,
                onValueChange = { repairEstimateInput = it.filter(Char::isDigit).take(7) },
                label = { Text("Estimated Workshop Repair Bill (₹)") },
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
                    Text("Zero Depreciation Add-On Active on Policy", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Reduces part depreciation cuts on eligible own-damage repairs", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasZeroDepAddon,
                    onCheckedChange = { hasZeroDepAddon = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Claim Settled / Delayed / Disputed?", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Escalate unresolved disputes to Insurer GRO, Bima Bharosa or Ombudsman", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = disputeOrDelayEscalation,
                    onCheckedChange = { disputeOrDelayEscalation = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 170.dp),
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
                        label = "Est. Net Claim Approval Benchmark",
                        value = "~₹${inrFormat.format(estNetSettlementInr)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    ClaimMetricRow(
                        label = if (claimMode == ClaimModeType.CASHLESS_NETWORK) "Est. Excess / Non-Payable Outlay" else "Initial Outlay Before Reimbursement",
                        value = "~₹${inrFormat.format(estOutOfPocketInr)}",
                        valueColor = Gold,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (disputeOrDelayEscalation) {
                            "Escalation Path: Submit written grievance to Insurer Grievance Redressal Officer (GRO) with claim ID & survey notes; if unresolved or rejected without merit, file with the Insurance Ombudsman."
                        } else {
                            claimMode.workflowGuidance
                        },
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareClaimSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        modeLabel = claimMode.label,
                        repairBillFormatted = inrFormat.format(repairEstimateInr),
                        netClaimFormatted = inrFormat.format(estNetSettlementInr),
                        escalate = disputeOrDelayEscalation,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Claim & Escalation Brief", color = Gold, fontWeight = FontWeight.Bold)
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

private fun shareClaimSummary(
    context: Context,
    vehicleTitle: String,
    modeLabel: String,
    repairBillFormatted: String,
    netClaimFormatted: String,
    escalate: Boolean,
) {
    val summary = """
        I WANT — Motor Insurance Claim Brief
        Vehicle: $vehicleTitle | Mode: $modeLabel
        Repair Estimate: ₹$repairBillFormatted | Est. Net Claim Benchmark: ~₹$netClaimFormatted
        Escalation Flag: ${if (escalate) "GRO / Ombudsman Escalation Needed" else "Standard Survey & Settlement"}
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Claim Brief via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
