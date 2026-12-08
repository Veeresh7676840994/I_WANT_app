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
import androidx.compose.material.icons.rounded.Gavel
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
import kotlin.math.roundToInt

private enum class ChallanResolutionChannel(
    val label: String,
    val channelGuidance: String,
) {
    ONLINE_ECHALLAN_PORTAL(
        label = "Online e-Challan / BTP Settlement",
        channelGuidance = "Verify each challan number, camera photo/timestamp, vehicle registration & owner name on the official e-challan portal before paying; save receipt PDFs for Vahan clearance.",
    ),
    NATIONAL_LOK_ADALAT(
        label = "National Lok Adalat / Court Referral",
        channelGuidance = "For challans referred to virtual court or Lok Adalat, check token/slot availability, carry RC/insurance/ID & payment proof, and confirm case closure status afterward.",
    ),
    WRONG_VEHICLE_DISPUTE(
        label = "Dispute Wrong VRN / Clone Plate Challan",
        channelGuidance = "If a camera challan belongs to a different vehicle or mismatched chassis/color/model, gather timestamped evidence & file a grievance/representation with traffic police promptly.",
    ),
}

private data class ChallanAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val cleared: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BtpChallanLokAdalatBottomSheet(
    vehicleTitle: String = "BTP e-Challan & Lok Adalat Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var channel by remember { mutableStateOf(ChallanResolutionChannel.ONLINE_ECHALLAN_PORTAL) }
    var pendingChallanCount by remember { mutableIntStateOf(2) }
    var totalPendingFineInput by remember { mutableStateOf("1500") }
    var lokAdalatConcessionPct by remember { mutableIntStateOf(50) }
    var blockingRtoTransaction by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                ChallanAuditCheckItem(
                    id = "chl_verify_vrn_photo",
                    title = "Verify Challan VRN, Timestamp, Junction & Evidence Photo",
                    detail = "Rule out duplicate notices, sold-vehicle post-handover dates, or wrong-plate errors",
                    cleared = true,
                ),
                ChallanAuditCheckItem(
                    id = "chl_save_payment_receipt",
                    title = "Download Payment / Lok Adalat Order Receipt & Confirm Zero Dues",
                    detail = "Keep transaction IDs & challan closure proof ready for RTO / Vahan verification",
                    cleared = false,
                ),
                ChallanAuditCheckItem(
                    id = "chl_vahan_status_check",
                    title = "Re-Check Vahan / mParivahan Before Form 29/30, 28, 35, 25 or 26",
                    detail = "Prevents last-minute rejection at the RTO counter after documents are submitted",
                    cleared = false,
                ),
            ),
        )
    }

    val pendingFineInr = (totalPendingFineInput.toIntOrNull() ?: 1500).coerceAtLeast(0)
    val estLokAdalatOutlayInr = if (channel == ChallanResolutionChannel.NATIONAL_LOK_ADALAT) {
        (pendingFineInr * (1.0 - (lokAdalatConcessionPct / 100.0))).roundToInt()
    } else {
        pendingFineInr
    }
    val estSavingsInr = (pendingFineInr - estLokAdalatOutlayInr).coerceAtLeast(0)
    val clearedCount = checklist.count { it.cleared }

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
                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = Gold)
                    Text(
                        text = "BTP Challan & Lok Adalat",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (pendingChallanCount == 0) "0 PENDING" else "$pendingChallanCount Pending",
                    color = if (pendingChallanCount == 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Pending fine tally, Lok Adalat settlement & Vahan clearance check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ChallanResolutionChannel.entries.forEach { option ->
                    FilterChip(
                        selected = channel == option,
                        onClick = { channel = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Challans:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                listOf(0, 1, 2, 4, 6).forEach { count ->
                    FilterChip(
                        selected = pendingChallanCount == count,
                        onClick = { pendingChallanCount = count },
                        label = { Text("$count", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = totalPendingFineInput,
                onValueChange = { totalPendingFineInput = it.filter(Char::isDigit).take(7) },
                label = { Text("Total Pending Challan Amount (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            if (channel == ChallanResolutionChannel.NATIONAL_LOK_ADALAT) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Lok Adalat Relief:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    listOf(0, 25, 50, 75).forEach { pct ->
                        FilterChip(
                            selected = lokAdalatConcessionPct == pct,
                            onClick = { lokAdalatConcessionPct = pct },
                            label = { Text("$pct%", style = MaterialTheme.typography.labelSmall) },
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
                    Text("Required Before RTO Transfer / NOC / Renewal", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Pending challans commonly hold up Vahan ownership transfer, NOC & RC actions", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = blockingRtoTransaction,
                    onCheckedChange = { blockingRtoTransaction = it },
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
                            if (item.cleared) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.cleared,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(cleared = checked) else it }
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
                    ChallanMetricRow(
                        label = "Estimated Settlement Outlay",
                        value = "₹${inrFormat.format(estLokAdalatOutlayInr)}${if (estSavingsInr > 0) " (Save ~₹${inrFormat.format(estSavingsInr)})" else ""}",
                        valueColor = Gold,
                    )
                    ChallanMetricRow(
                        label = "RTO / Vahan Clearance Gate",
                        value = when {
                            pendingChallanCount == 0 -> "Clear — Zero Pending Challans"
                            blockingRtoTransaction -> "Hold Vahan Filing Until Settled/Disputed ($clearedCount/${checklist.size})"
                            else -> "$pendingChallanCount Challan(s) Logged ($clearedCount/${checklist.size} checked)"
                        },
                        valueColor = if (pendingChallanCount == 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = channel.channelGuidance,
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
                    onClick = { openOfficialEchallanPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("e-Challan Portal", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareChallanSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            pendingCount = pendingChallanCount,
                            outlayFormatted = inrFormat.format(estLokAdalatOutlayInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Challan Log", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun ChallanMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openOfficialEchallanPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://echallan.parivahan.gov.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open e-Challan portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareChallanSummary(
    context: Context,
    vehicleTitle: String,
    pendingCount: Int,
    outlayFormatted: String,
) {
    val summary = """
        I WANT — BTP e-Challan & Lok Adalat Clearance Log
        Vehicle: $vehicleTitle | Pending Challans: $pendingCount
        Estimated Settlement Outlay: ₹$outlayFormatted
        Checklist: Verify VRN/photo/date, settle or dispute eligible notices, save payment receipts & confirm Vahan clearance before RTO filings.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Challan Log via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
