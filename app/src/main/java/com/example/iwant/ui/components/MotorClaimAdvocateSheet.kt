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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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

private enum class MotorClaimDisputeType(
    val label: String,
    val iraiRuleCitation: String,
    val nextActionGuidance: String,
) {
    ARBITRARY_DEDUCTION(
        label = "Unfair Depreciation / Consumables Deduction on Cashless Bill",
        iraiRuleCitation = "IRDAI Master Circular on General Insurance: Zero-Dep & Consumables add-ons prohibit part-wise depreciation.",
        nextActionGuidance = "Demand itemized surveyor assessment sheet & escalate to Insurer GRO -> Bima Bharosa.",
    ),
    SURVEYOR_OR_SETTLEMENT_DELAY(
        label = "Surveyor / Cashless Delivery Order Delayed Beyond 7 Days",
        iraiRuleCitation = "IRDAI Policyholders' Protection Regs: Survey report within 15 days; claim decision within 7 days of report.",
        nextActionGuidance = "Claim penal interest at Bank Rate + 2% for delayed settlement beyond statutory SLA.",
    ),
    WRONGFUL_CLAIM_REPUDIATION(
        label = "Wrongful Claim Rejection (Monsoon Hydro-Lock / Minor Delay)",
        iraiRuleCitation = "IRDAI Circular: Genuine claims cannot be rejected solely on technical intimation delay.",
        nextActionGuidance = "File GRO grievance; if unresolved in 30 days, file free complaint at Bengaluru Insurance Ombudsman.",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotorClaimAdvocateBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    insurerName: String = "ICICI Lombard / HDFC ERGO",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var claimNumberInput by remember { mutableStateOf("CLM-BLR-2026-88412") }
    var repairEstimateInput by remember { mutableStateOf("68000") }
    var insurerApprovedInput by remember { mutableStateOf("46500") }
    var disputeType by remember { mutableStateOf(MotorClaimDisputeType.ARBITRARY_DEDUCTION) }
    var hasZeroDepAddon by remember { mutableStateOf(true) }

    val repairEstimateInr = (repairEstimateInput.toIntOrNull() ?: 68000).coerceAtLeast(0)
    val insurerApprovedInr = (insurerApprovedInput.toIntOrNull() ?: 46500).coerceAtLeast(0)
    val compulsoryDeductibleInr = 1000
    val unfairShortfallInr = (repairEstimateInr - insurerApprovedInr - compulsoryDeductibleInr).coerceAtLeast(0)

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.LocalPolice, contentDescription = null, tint = Gold)
                Text(
                    text = "Motor Claim & Ombudsman Advocate",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • $insurerName • Audit cashless deductions & IRDAI SLA:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = claimNumberInput,
                onValueChange = { claimNumberInput = it.uppercase() },
                label = { Text("Insurer Claim / Intimation Reference Number") },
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
                OutlinedTextField(
                    value = repairEstimateInput,
                    onValueChange = { repairEstimateInput = it.filter(Char::isDigit) },
                    label = { Text("Workshop Bill (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = insurerApprovedInput,
                    onValueChange = { insurerApprovedInput = it.filter(Char::isDigit) },
                    label = { Text("Insurer Approved (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MotorClaimDisputeType.entries.forEach { option ->
                    FilterChip(
                        selected = disputeType == option,
                        onClick = { disputeType = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Policy Includes Zero-Depreciation Add-On", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Only ₹1,000–₹2,000 compulsory deductible applies on covered parts", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasZeroDepAddon,
                    onCheckedChange = { hasZeroDepAddon = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ClaimAuditRow("IRDAI Compulsory Excess", "₹${inrFormat.format(compulsoryDeductibleInr)}", Color.LightGray)
                    ClaimAuditRow(
                        label = "Disputed Shortfall / Unexplained Cut",
                        value = "₹${inrFormat.format(unfairShortfallInr)}",
                        valueColor = if (unfairShortfallInr > 0) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = disputeType.iraiRuleCitation,
                        color = Gold,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Escalation Path: ${disputeType.nextActionGuidance}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareInsurerGroNotice(
                        context = context,
                        insurerName = insurerName,
                        claimNumber = claimNumberInput,
                        vehicleTitle = vehicleTitle,
                        shortfallFormatted = inrFormat.format(unfairShortfallInr),
                        disputeSummary = disputeType.label,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Send Grievance Officer (GRO) Re-Assessment Notice", color = Gold, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { openInsurancePortal(context, "https://bimabharosa.irdai.gov.in/") },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Bima Bharosa", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { openInsurancePortal(context, "https://www.cioins.co.in/") },
                    border = BorderStroke(1.dp, Color(0xFF66BB6A)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF66BB6A), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ombudsman BLR", color = Color(0xFF66BB6A), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun ClaimAuditRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareInsurerGroNotice(
    context: Context,
    insurerName: String,
    claimNumber: String,
    vehicleTitle: String,
    shortfallFormatted: String,
    disputeSummary: String,
) {
    val notice = """
        GRIEVANCE REDRESSAL NOTICE — Claim Ref: $claimNumber
        To: Grievance Redressal Officer ($insurerName)
        Vehicle: $vehicleTitle | Issue: $disputeSummary | Disputed Shortfall: ₹$shortfallFormatted
        Please share the itemized surveyor assessment sheet and revise the cashless approval within 7 working days per IRDAI Policyholders' Protection Regulations, failing which this complaint will be escalated to IRDAI Bima Bharosa and the Bengaluru Insurance Ombudsman.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, notice)
    }
    val chooser = Intent.createChooser(sendIntent, "Send GRO Claim Notice via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No email or messaging app found", Toast.LENGTH_SHORT).show()
    }
}

private fun openInsurancePortal(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open portal", Toast.LENGTH_SHORT).show()
    }
}
