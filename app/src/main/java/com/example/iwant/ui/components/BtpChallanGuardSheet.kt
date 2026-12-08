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

private enum class ChallanResolutionMode(
    val label: String,
    val settlementGuidance: String,
) {
    COMPOUNDABLE_ONLINE(
        label = "Compoundable E-Challan (Pay / Verify on Portal)",
        settlementGuidance = "Verify violation photo, VRN & timestamp on Parivahan / BTP portal; pay valid compoundable fines and save the transaction receipt.",
    ),
    LOK_ADALAT_CONTESTED(
        label = "Lok Adalat / Wrong-VRN / Disputed Notice",
        settlementGuidance = "Keep timestamped GPS photos, dashcam video, or wrong-plate/wrong-vehicle proof ready; check Karnataka State Legal Services Authority (KSLSA) Lok Adalat listings or file a formal dispute with evidence.",
    ),
}

private data class ChallanGuardItem(
    val id: String,
    val title: String,
    val detail: String,
    val amountInr: Int,
    val selectedForAction: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BtpChallanGuardBottomSheet(
    vehicleTitle: String = "BTP E-Challan & Vahan Audit (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var resolutionMode by remember { mutableStateOf(ChallanResolutionMode.COMPOUNDABLE_ONLINE) }
    var lokAdalatWaiverPct by remember { mutableIntStateOf(0) }
    var vahanFilingPlannedSoon by remember { mutableStateOf(true) }

    var challanItems by remember {
        mutableStateOf(
            listOf(
                ChallanGuardItem(
                    id = "ch_signal_itms",
                    title = "ITMS Junction Signal / Stop-Line E-Challan",
                    detail = "Verify camera snapshot timestamp & vehicle registration plate clarity",
                    amountInr = 500,
                    selectedForAction = true,
                ),
                ChallanGuardItem(
                    id = "ch_no_parking",
                    title = "No-Parking / Obstruction Notice (Corridor Enforcement)",
                    detail = "Confirm whether vehicle was parked in a signed restriction zone",
                    amountInr = 1000,
                    selectedForAction = true,
                ),
                ChallanGuardItem(
                    id = "ch_disputed_vrn",
                    title = "Disputed / Wrong-VRN or Unclear Snapshot Entry",
                    detail = "Flag for photo verification or Lok Adalat / dispute packet rather than blind payment",
                    amountInr = 1500,
                    selectedForAction = false,
                ),
            ),
        )
    }

    val activeChallansTotalInr = challanItems.filter { it.selectedForAction }.sumOf { it.amountInr }
    val waiverDiscountInr = if (resolutionMode == ChallanResolutionMode.LOK_ADALAT_CONTESTED) {
        (activeChallansTotalInr * (lokAdalatWaiverPct / 100.0)).roundToInt()
    } else {
        0
    }
    val netPayableInr = (activeChallansTotalInr - waiverDiscountInr).coerceAtLeast(0)
    val selectedCount = challanItems.count { it.selectedForAction }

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
                        text = "BTP E-Challan & Lok Adalat Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$selectedCount Selected",
                    color = if (selectedCount == 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Check Vahan transfer blocks, Lok Adalat options & receipt archive:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ChallanResolutionMode.entries.forEach { mode ->
                    FilterChip(
                        selected = resolutionMode == mode,
                        onClick = { resolutionMode = mode },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            if (resolutionMode == ChallanResolutionMode.LOK_ADALAT_CONTESTED) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Est. Lok Adalat Rebate:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    listOf(0, 25, 50).forEach { pct ->
                        FilterChip(
                            selected = lokAdalatWaiverPct == pct,
                            onClick = { lokAdalatWaiverPct = pct },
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
                    Text("RTO Filing Planned Soon (Form 25 / 28 / 29-30 / 33 / 35)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Unresolved challans can stall Vahan transactions—clear or document status beforehand", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vahanFilingPlannedSoon,
                    onCheckedChange = { vahanFilingPlannedSoon = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 175.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(challanItems, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.selectedForAction) Color(0xFFFFB74D).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.selectedForAction,
                                onCheckedChange = { checked ->
                                    challanItems = challanItems.map {
                                        if (it.id == item.id) it.copy(selectedForAction = checked) else it
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = "₹${inrFormat.format(item.amountInr)}",
                                color = if (item.selectedForAction) Gold else Color.Gray,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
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
                        label = "Net Estimated Challan Outlay",
                        value = "₹${inrFormat.format(netPayableInr)}",
                        valueColor = if (netPayableInr == 0) Color(0xFF66BB6A) else Gold,
                    )
                    ChallanMetricRow(
                        label = "Vahan Transaction Clearance Risk",
                        value = if (vahanFilingPlannedSoon && selectedCount > 0) "Resolve Before RTO Submission" else "Clear / Monitored",
                        valueColor = if (vahanFilingPlannedSoon && selectedCount > 0) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = resolutionMode.settlementGuidance,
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
                    onClick = { openParivahanEchallanPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("eChallan Portal", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareChallanAuditSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            selectedCount = selectedCount,
                            netPayableFormatted = inrFormat.format(netPayableInr),
                            modeLabel = resolutionMode.label,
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

private fun openParivahanEchallanPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://echallan.parivahan.gov.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan eChallan portal", Toast.LENGTH_SHORT).show()
    }
}

private fun shareChallanAuditSummary(
    context: Context,
    vehicleTitle: String,
    selectedCount: Int,
    netPayableFormatted: String,
    modeLabel: String,
) {
    val summary = """
        I WANT — BTP E-Challan & Settlement Log
        Vehicle: $vehicleTitle | Mode: $modeLabel
        Selected Challans: $selectedCount | Net Estimated Outlay: ₹$netPayableFormatted
        Action: Verify camera snapshots on Parivahan eChallan, retain payment receipts, and compile evidence for any contested/wrong-VRN notice.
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
