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
import androidx.compose.material.icons.rounded.Contactless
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

private enum class FastagLifecycleState(
    val label: String,
    val stateGuidance: String,
) {
    ACTIVE_PRIVATE_CAR(
        label = "Active Private Car / Jeep / Van FASTag",
        stateGuidance = "Routine post-activation KYV is discontinued for private cars (effective Feb 1, 2026); keep issuer bank customer KYC complete, maintain sufficient wallet balance & ensure only one active tag is linked.",
    ),
    NEW_OR_REPLACEMENT_TAG(
        label = "New / Replacement FASTag Issuance",
        stateGuidance = "Issuer bank completes Vahan RC validation prior to activation; affix the tag cleanly behind the rear-view mirror on the inner windshield & deactivate any prior tag.",
    ),
    EXCEPTION_KYV_OR_BLACKLIST(
        label = "Low Balance / Blacklisted / Exception KYV Alert",
        stateGuidance = "Exception KYV applies only if a tag is loose, mismatched, duplicated, or flagged for misuse; recharge via UPI/BBPS or resolve bank KYC directly in your issuer's official portal.",
    ),
    COMMERCIAL_OR_USED_TRANSFER(
        label = "Commercial Vehicle / Used Vehicle Handover",
        stateGuidance = "Commercial transport vehicles remain subject to stricter verification; on used-vehicle sale or purchase, close the seller's old FASTag immediately & issue a fresh tag mapped to the new owner.",
    ),
}

private data class FastagKycChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FastagTollKycGuardBottomSheet(
    vehicleTitle: String = "FASTag, KYC & Highway Toll Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var tagState by remember { mutableStateOf(FastagLifecycleState.ACTIVE_PRIVATE_CAR) }
    var walletBalanceInput by remember { mutableStateOf("650") }
    var monthlyHighwayTollsInput by remember { mutableStateOf("1400") }
    var singleActiveTagVerified by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                FastagKycChecklistItem(
                    id = "ftg_one_vehicle_one_tag",
                    title = "Enforce 'One Vehicle, One FASTag' & Check Active Status on IHMCL",
                    detail = "Close legacy or duplicate bank tags to prevent multi-tag blacklisting at plazas",
                    ready = true,
                ),
                FastagKycChecklistItem(
                    id = "ftg_bank_kyc_windshield",
                    title = "Verify Issuer Bank Customer KYC & Inner Windshield Placement",
                    detail = "Keep PAN/Aadhaar KYC active with issuer bank & avoid handheld scanning at booths",
                    ready = true,
                ),
                FastagKycChecklistItem(
                    id = "ftg_dispute_sale_closure",
                    title = "Keep Toll SMS/Statement Logs for Wrong-Deduction Disputes & Resale Closure",
                    detail = "Call 1033 NHAI helpline for plaza overcharges & close tag before handing over sold car",
                    ready = false,
                ),
            ),
        )
    }

    val walletBalanceInr = (walletBalanceInput.toIntOrNull() ?: 650).coerceAtLeast(0)
    val monthlyTollsInr = (monthlyHighwayTollsInput.toIntOrNull() ?: 1400).coerceAtLeast(0)
    val lowBalanceBufferThresholdInr = 250
    val isBalanceHealthy = walletBalanceInr >= lowBalanceBufferThresholdInr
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
                    Icon(Icons.Rounded.Contactless, contentDescription = null, tint = Gold)
                    Text(
                        text = "FASTag & Highway Toll Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (isBalanceHealthy && singleActiveTagVerified) "PLAZA READY" else "CHECK TAG",
                    color = if (isBalanceHealthy && singleActiveTagVerified) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • 2026 NHAI/KYV rules, One-Vehicle-One-Tag & toll buffer ($readyCount/${checklist.size}):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FastagLifecycleState.entries.forEach { state ->
                    FilterChip(
                        selected = tagState == state,
                        onClick = { tagState = state },
                        label = { Text(state.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = walletBalanceInput,
                    onValueChange = { walletBalanceInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Wallet Balance (₹)") },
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
                    value = monthlyHighwayTollsInput,
                    onValueChange = { monthlyHighwayTollsInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Monthly Tolls (₹)") },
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Single Active FASTag Confirmed (No Duplicate Tags)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Multiple active tags on one VRN trigger automatic deactivation under NHAI rules", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = singleActiveTagVerified,
                    onCheckedChange = { singleActiveTagVerified = it },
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
                    FastagMetricRow(
                        label = "Wallet Buffer & Annual Highway Toll Projection",
                        value = "₹${inrFormat.format(walletBalanceInr)} Bal • ~₹${inrFormat.format(monthlyTollsInr * 12)} / yr",
                        valueColor = Gold,
                    )
                    FastagMetricRow(
                        label = "Plaza & KYC Gate (2026 NHAI Policy)",
                        value = when {
                            !singleActiveTagVerified -> "Close Duplicate FASTag Immediately"
                            !isBalanceHealthy -> "Top Up Above ₹$lowBalanceBufferThresholdInr Buffer"
                            else -> "Active • Routine Car KYV Exempt"
                        },
                        valueColor = if (singleActiveTagVerified && isBalanceHealthy) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = tagState.stateGuidance,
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
                    onClick = { openIhmclFastagPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("IHMCL Status", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareFastagSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            balanceFormatted = inrFormat.format(walletBalanceInr),
                            annualTollsFormatted = inrFormat.format(monthlyTollsInr * 12),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Toll Check", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun FastagMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openIhmclFastagPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.ihmcl.co.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open IHMCL FASTag portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareFastagSummary(
    context: Context,
    vehicleTitle: String,
    balanceFormatted: String,
    annualTollsFormatted: String,
) {
    val summary = """
        I WANT — FASTag, KYC & Highway Toll Guard
        Vehicle: $vehicleTitle | Wallet Balance: ₹$balanceFormatted | Est. Annual Tolls: ~₹$annualTollsFormatted
        Checklist: Enforce One Vehicle One FASTag, maintain issuer bank KYC, keep windshield tag clean & close old tag upon sale.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share FASTag Check via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
