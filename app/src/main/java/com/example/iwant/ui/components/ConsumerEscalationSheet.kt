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
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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

private enum class DisputeCategory(
    val label: String,
    val legalProvisionNote: String,
    val recommendedForum: String,
) {
    REFUND_OR_OVERCHARGE(
        label = "Withheld Booking Refund / Forced Accessories / Overcharging",
        legalProvisionNote = "Unfair Trade Practice under Sec. 2(47) of Consumer Protection Act, 2019",
        recommendedForum = "1) OEM Zonal CRM -> 2) NCH (1915) -> 3) Bengaluru Urban District Commission (e-Jagriti)",
    ),
    LEMON_OR_PDI_DEFECT(
        label = "Repeated Manufacturing Defect / Repainted Stockyard Unit",
        legalProvisionNote = "Deficiency in Service & Product Liability (Sec. 84 CPA 2019) — Right to Replacement/Refund",
        recommendedForum = "1) OEM Technical Escalation -> 2) Independent PDI Report -> 3) e-Jagriti Filing",
    ),
    RTO_OR_DELAYED_DELIVERY(
        label = "Delayed Vahan Registration / HSRP / RC Dispatch Beyond 30 Days",
        legalProvisionNote = "Breach of Motor Vehicles Act Sec. 41 & Showroom Delivery Commitment",
        recommendedForum = "1) RTO KA-01–KA-53 Grievance Cell -> 2) OEM Regional Office -> 3) NCH Portal",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsumerEscalationBottomSheet(
    vehicleTitle: String = "Selected Vehicle",
    dealershipName: String = "Bengaluru Authorized Dealership",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var disputeCategory by remember { mutableStateOf(DisputeCategory.REFUND_OR_OVERCHARGE) }
    var bookingOrVinInput by remember { mutableStateOf("SOB-BLR-2026-9041 / MA3EUA61S00") }
    var disputedAmountInput by remember { mutableStateOf("25000") }
    var evidenceReady by remember { mutableStateOf(true) }

    val amountInr = (disputedAmountInput.toIntOrNull() ?: 25000).coerceAtLeast(0)
    val commissionJurisdiction = when {
        amountInr <= 5_000_000 -> "Bengaluru Urban District Commission (Claims ≤ ₹50 Lakh)"
        amountInr <= 20_000_000 -> "Karnataka State Commission, Bengaluru (₹50L – ₹2 Cr)"
        else -> "NCDRC New Delhi (> ₹2 Cr)"
    }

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
                Icon(Icons.Rounded.ReportProblem, contentDescription = null, tint = Color(0xFFFFB74D))
                Text(
                    text = "OEM Escalation & e-Jagriti Legal Kit",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • $dealershipName",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                DisputeCategory.entries.forEach { category ->
                    FilterChip(
                        selected = disputeCategory == category,
                        onClick = { disputeCategory = category },
                        label = { Text(category.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = bookingOrVinInput,
                onValueChange = { bookingOrVinInput = it.uppercase() },
                label = { Text("Booking Docket / VIN / Job Card Reference") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            OutlinedTextField(
                value = disputedAmountInput,
                onValueChange = { disputedAmountInput = it.filter(Char::isDigit) },
                label = { Text("Disputed / Refund Claim Amount (₹)") },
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
                    Text("Evidence Bundle Ready (Quote, UTR Receipt, PDI Photos)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Attach timestamped PDFs/photos when filing on NCH or e-Jagriti", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = evidenceReady,
                    onCheckedChange = { evidenceReady = it },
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
                    Text(
                        text = "Applicable Law: ${disputeCategory.legalProvisionNote}",
                        color = Gold,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Jurisdiction: $commissionJurisdiction",
                        color = Color(0xFF66BB6A),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Escalation Ladder: ${disputeCategory.recommendedForum}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareFormalLegalEscalationNotice(
                        context = context,
                        dealershipName = dealershipName,
                        vehicleTitle = vehicleTitle,
                        referenceId = bookingOrVinInput,
                        disputeTitle = disputeCategory.label,
                        claimAmountInr = amountInr,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate & Share 7-Day Final Legal / OEM Notice", color = Gold, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { openExternalPortal(context, "https://consumerhelpline.gov.in/") },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("NCH (1915)", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { openExternalPortal(context, "https://e-jagriti.gov.in/") },
                    border = BorderStroke(1.dp, Color(0xFF66BB6A)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF66BB6A), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("e-Jagriti Portal", color = Color(0xFF66BB6A), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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

private fun shareFormalLegalEscalationNotice(
    context: Context,
    dealershipName: String,
    vehicleTitle: String,
    referenceId: String,
    disputeTitle: String,
    claimAmountInr: Int,
) {
    val notice = """
        FORMAL ESCALATION NOTICE — Ref: $referenceId
        To: General Manager / OEM Regional Customer Care Head ($dealershipName, Bengaluru)
        Vehicle: $vehicleTitle | Issue: $disputeTitle | Claim Value: ₹$claimAmountInr
        Despite prior follow-ups, the above issue remains unresolved. Kindly resolve this within 7 working days with written confirmation, failing which I will file a formal complaint on the National Consumer Helpline (1915) and Bengaluru Urban District Consumer Disputes Redressal Commission via e-Jagriti under the Consumer Protection Act, 2019.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, notice)
    }
    val chooser = Intent.createChooser(sendIntent, "Send Escalation Notice via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No email or messaging app found", Toast.LENGTH_SHORT).show()
    }
}

private fun openExternalPortal(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open portal", Toast.LENGTH_SHORT).show()
    }
}
