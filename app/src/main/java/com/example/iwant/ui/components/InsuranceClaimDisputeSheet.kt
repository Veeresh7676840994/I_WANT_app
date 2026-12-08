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
import androidx.compose.material.icons.rounded.Balance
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
import kotlin.math.roundToInt

private enum class ClaimDisputeGround(
    val label: String,
    val rebuttalStrategyNote: String,
) {
    ARBITRARY_SURVEYOR_DEDUCTION(
        label = "Short-Settlement / Disallowed Parts Despite Zero-Dep",
        rebuttalStrategyNote = "Demand itemized Surveyor Assessment Sheet & compare disallowed parts against your Zero-Dep / Consumables endorsement.",
    ),
    DELAYED_INTIMATION_OR_THEFT(
        label = "Claim Rejected for Delayed Intimation / Theft FIR",
        rebuttalStrategyNote = "IRDAI directives & Supreme Court precedent bar rejecting genuine claims solely for short intimation delay when FIR/hospital proof exists.",
    ),
    HYDROSTATIC_OR_PRE_EXISTING(
        label = "Rejected as Pre-Existing Damage / Monsoon Water Ingress",
        rebuttalStrategyNote = "Attach prior service invoices, pre-renewal inspection photos, dashcam logs & Engine Protect cover clause.",
    ),
    SETTLEMENT_DELAY_PAST_TAT(
        label = "Decision / Payout Delayed Beyond IRDAI 30-Day TAT",
        rebuttalStrategyNote = "Demand Bank Rate + 2% penal interest from the expiry of the 30-day statutory settlement window.",
    ),
}

private enum class EscalationTierStage(
    val label: String,
    val slaGuidance: String,
) {
    STAGE_1_GRO(
        label = "Stage 1: Insurer Grievance Redressal Officer (GRO)",
        slaGuidance = "Submit written rebuttal + counter-evidence to GRO; insurer must resolve within 14–15 days.",
    ),
    STAGE_2_BIMA_BHAROSA(
        label = "Stage 2: IRDAI Bima Bharosa Portal (Token Tracking)",
        slaGuidance = "Escalate on bimabharosa.irdai.gov.in (or call 155255) if GRO rejects or fails to reply within 15 days.",
    ),
    STAGE_3_OMBUDSMAN(
        label = "Stage 3: Insurance Ombudsman (Up to ₹50 Lakh — Zero Fee)",
        slaGuidance = "File within 1 year of insurer's final reply; no lawyer required, and the award binds the insurer within 30 days.",
    ),
}

private data class ClaimDisputeChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsuranceClaimDisputeBottomSheet(
    vehicleTitle: String = "Motor Claim Grievance (Bengaluru)",
    defaultDisputedAmountInr: Int = 85000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var disputedAmountInput by remember { mutableStateOf(defaultDisputedAmountInr.toString()) }
    var disputeGround by remember { mutableStateOf(ClaimDisputeGround.ARBITRARY_SURVEYOR_DEDUCTION) }
    var escalationStage by remember { mutableStateOf(EscalationTierStage.STAGE_1_GRO) }
    var daysSinceAllDocsSubmitted by remember { mutableIntStateOf(38) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                ClaimDisputeChecklistItem(
                    id = "disp_repud_letter",
                    title = "Obtain Written Repudiation Letter (Citing Exact Clause) & Surveyor Report",
                    detail = "Never accept verbal or garage-level rejections; you hold a statutory right to the surveyor report",
                    ready = true,
                ),
                ClaimDisputeChecklistItem(
                    id = "disp_protest_note",
                    title = "Accept Any Partial Payout 'Under Protest' (Never Full & Final Discharge)",
                    detail = "Preserves your legal right to claim the remaining balance before GRO, Bima Bharosa & Ombudsman",
                    ready = true,
                ),
                ClaimDisputeChecklistItem(
                    id = "disp_evidence_pack",
                    title = "Compile Policy Schedule, Garage Estimate, Timestamped Photos, FIR & Emails",
                    detail = "Upload single indexed PDF packet with claim reference number to GRO & Bima Bharosa",
                    ready = false,
                ),
            ),
        )
    }

    val disputedAmountInr = (disputedAmountInput.toIntOrNull() ?: defaultDisputedAmountInr).coerceAtLeast(1000)
    val withinOmbudsman50LakhCap = disputedAmountInr <= 5000000
    val overdueDaysPast30Tat = (daysSinceAllDocsSubmitted - 30).coerceAtLeast(0)
    val accruedPenalInterestInr = (disputedAmountInr * 0.085 * (overdueDaysPast30Tat / 365.0)).roundToInt()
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
                    Icon(Icons.Rounded.Balance, contentDescription = null, tint = Gold)
                    Text(
                        text = "Claim Dispute & Ombudsman Guard",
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
                text = "$vehicleTitle • IRDAI 30-day TAT interest, GRO rebuttal & ₹50L Ombudsman path:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = disputedAmountInput,
                    onValueChange = { disputedAmountInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Disputed Claim (₹)") },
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
                    modifier = Modifier.weight(1.2f),
                ) {
                    listOf(20, 38, 60, 95).forEach { days ->
                        FilterChip(
                            selected = daysSinceAllDocsSubmitted == days,
                            onClick = { daysSinceAllDocsSubmitted = days },
                            label = { Text("Day $days", style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ClaimDisputeGround.entries.forEach { ground ->
                    FilterChip(
                        selected = disputeGround == ground,
                        onClick = { disputeGround = ground },
                        label = { Text(ground.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EscalationTierStage.entries.forEach { stage ->
                    FilterChip(
                        selected = escalationStage == stage,
                        onClick = { escalationStage = stage },
                        label = { Text(stage.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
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
                    DisputeMetricRow(
                        label = "Forum Eligibility (₹${inrFormat.format(disputedAmountInr)} Claim)",
                        value = if (withinOmbudsman50LakhCap) "Insurance Ombudsman (≤ ₹50L — Free)" else "Consumer Commission (> ₹50L)",
                        valueColor = if (withinOmbudsman50LakhCap) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    )
                    DisputeMetricRow(
                        label = "IRDAI 30-Day TAT Penal Interest (Bank Rate + 2%)",
                        value = if (overdueDaysPast30Tat > 0) "+₹${inrFormat.format(accruedPenalInterestInr)} ($overdueDaysPast30Tat d Late)" else "Within 30-Day Decision Window",
                        valueColor = if (overdueDaysPast30Tat > 0) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${escalationStage.slaGuidance} ${disputeGround.rebuttalStrategyNote}",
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
                    onClick = { openBimaBharosaPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Bima Bharosa", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareGroEscalationBrief(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            disputedFormatted = inrFormat.format(disputedAmountInr),
                            groundLabel = disputeGround.label,
                            daysElapsed = daysSinceAllDocsSubmitted,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share GRO Appeal", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun DisputeMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openBimaBharosaPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://bimabharosa.irdai.gov.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open IRDAI Bima Bharosa", Toast.LENGTH_SHORT).show()
    }
}

private fun shareGroEscalationBrief(
    context: Context,
    vehicleTitle: String,
    disputedFormatted: String,
    groundLabel: String,
    daysElapsed: Int,
) {
    val appeal = """
        I WANT — Formal Motor Claim Grievance Appeal (GRO / IRDAI Bima Bharosa)
        Vehicle: $vehicleTitle
        Disputed Claim Amount: ₹$disputedFormatted | Days Since Document Submission: $daysElapsed Days
        Dispute Ground: $groundLabel
        Request: Please provide the itemized Surveyor Assessment Report and formal clause-cited review within 15 days per IRDAI Protection of Policyholders' Interests guidelines, along with applicable Bank Rate + 2% interest for any delay beyond 30 days—failing which this matter will be escalated to IRDAI Bima Bharosa (155255) and the Bengaluru Insurance Ombudsman.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, appeal)
    }
    val chooser = Intent.createChooser(sendIntent, "Share GRO Appeal via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
