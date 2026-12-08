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

private enum class OmbudsmanDisputeCategory(
    val label: String,
    val regulatoryRuleNote: String,
) {
    ZERO_DEP_PLASTIC_DEDUCTION(
        label = "Zero-Dep / Bumper-to-Bumper Depreciation Cut",
        regulatoryRuleNote = "With active Zero-Dep add-on, insurer cannot deduct 30%–50% depreciation on fibre, glass, rubber, or metal parts.",
    ),
    ENGINE_HYDROSTATIC_LOCK(
        label = "Bengaluru Monsoon Waterlogging / Hydrostatic Engine Lock",
        regulatoryRuleNote = "Engine Protect add-on covers hydrostatic lock & gearbox ingress; insurer must prove deliberate repeated cranking to reject.",
    ),
    TOTAL_LOSS_IDV_SHORTFALL(
        label = "Total Loss / Theft IDV Undervaluation (>75% Repair Cost)",
        regulatoryRuleNote = "Insurer must pay full agreed policy IDV (less compulsory deductible)—cannot renegotiate IDV downward after a loss.",
    ),
    NON_STANDARD_SETTLEMENT(
        label = "25% Non-Standard Cut (Minor Delay / PUC / Address Sync)",
        regulatoryRuleNote = "IRDAI guidelines bar repudiating genuine claims solely for technical delays if loss cause is verified.",
    ),
}

private data class OmbudsmanCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsuranceOmbudsmanBottomSheet(
    vehicleTitle: String = "Insured Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var disputeType by remember { mutableStateOf(OmbudsmanDisputeCategory.ZERO_DEP_PLASTIC_DEDUCTION) }
    var disputedDeductionInput by remember { mutableStateOf("38500") }
    var daysSinceGroComplaint by remember { mutableIntStateOf(32) }
    var individualPolicyHolder by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                OmbudsmanCheckItem(
                    id = "omb_gro_email",
                    title = "Written Complaint Filed with Insurer GRO + Bima Bharosa Token",
                    detail = "Mandatory prerequisite; keep stamped acknowledgement or GRO email complaint ID",
                    ready = true,
                ),
                OmbudsmanCheckItem(
                    id = "omb_surveyor_bill",
                    title = "Collect Itemized Workshop Estimate, Final GST Bill & Surveyor Assessment Sheet",
                    detail = "Insurer must share a copy of the surveyor's report & itemized deduction reasons",
                    ready = true,
                ),
                OmbudsmanCheckItem(
                    id = "omb_form_p",
                    title = "File Online / Form P-II & P-III with Bengaluru Insurance Ombudsman (Zero Fee)",
                    detail = "Covers Karnataka; eligible after 30 days of GRO filing & within 1 yr of final rejection",
                    ready = false,
                ),
            ),
        )
    }

    val disputedAmountInr = (disputedDeductionInput.toIntOrNull() ?: 38500).coerceAtLeast(1000)
    val withinFiftyLakhCap = disputedAmountInr <= 5000000
    val thirtyDayGroElapsed = daysSinceGroComplaint >= 30
    val eligibleForOmbudsmanNow = individualPolicyHolder && withinFiftyLakhCap && thirtyDayGroElapsed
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
                        text = "Insurance Claim & Ombudsman Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (eligibleForOmbudsmanNow) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • IRDAI Bima Bharosa & Bengaluru Ombudsman (Karnataka) escalation:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OmbudsmanDisputeCategory.entries.forEach { type ->
                    FilterChip(
                        selected = disputeType == type,
                        onClick = { disputeType = type },
                        label = { Text(type.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = disputedDeductionInput,
                onValueChange = { disputedDeductionInput = it.filter(Char::isDigit).take(7) },
                label = { Text("Disputed Deduction / Claim Shortfall (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 22, 32, 60).forEach { days ->
                    FilterChip(
                        selected = daysSinceGroComplaint == days,
                        onClick = { daysSinceGroComplaint = days },
                        label = { Text("GRO Day $days", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Policy Issued in Individual Name (Personal Lines)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Ombudsman covers individual policies up to ₹50L; corporate/commercial fleets use Consumer Commission", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = individualPolicyHolder,
                    onCheckedChange = { individualPolicyHolder = it },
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
                    OmbudsmanMetricRow("Disputed Shortfall Amount", "₹${inrFormat.format(disputedAmountInr)}", Gold)
                    OmbudsmanMetricRow(
                        label = "Bengaluru Ombudsman Eligibility",
                        value = when {
                            !individualPolicyHolder || !withinFiftyLakhCap -> "District Consumer Forum (e-Jagriti)"
                            eligibleForOmbudsmanNow -> "ELIGIBLE NOW (Zero Filing Fee)"
                            else -> "Wait ${30 - daysSinceGroComplaint} More Day(s) Post-GRO"
                        },
                        valueColor = if (eligibleForOmbudsmanNow) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = disputeType.regulatoryRuleNote,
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
                    onClick = { openCioOmbudsmanPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("CIO Ombudsman Portal", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareOmbudsmanRepresentation(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            disputeLabel = disputeType.label,
                            disputedFormatted = inrFormat.format(disputedAmountInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share GRO Notice", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun OmbudsmanMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openCioOmbudsmanPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.cioins.co.in/Complaint/Online"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Insurance Ombudsman portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareOmbudsmanRepresentation(
    context: Context,
    vehicleTitle: String,
    disputeLabel: String,
    disputedFormatted: String,
) {
    val notice = """
        I WANT — Motor Insurance GRO Representation
        Vehicle: $vehicleTitle
        Dispute Category: $disputeLabel
        Disputed Claim Shortfall: ₹$disputedFormatted
        Request: Provide itemized surveyor deduction sheet and release balance claim settlement per IRDAI Protection of Policyholders' Interests Regulations, failing which this representation will be escalated to IRDAI Bima Bharosa and the Office of the Insurance Ombudsman, Bengaluru.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, notice)
    }
    val chooser = Intent.createChooser(sendIntent, "Share GRO Representation via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
