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

private enum class ChallanResolutionTrack(
    val label: String,
    val settlementFactor: Double,
    val trackGuidance: String,
) {
    KA_50_PERCENT_CONCESSION(
        label = "Karnataka 50% Pending Challan Window (Till Dec 11, 2026)",
        settlementFactor = 0.50,
        trackGuidance = "Eligible Karnataka Police e-challans & 1991–2025 Transport Dept cases settle at 50% via BTP ASTraM, KarnatakaOne/BangaloreOne, or Parivahan eChallan through Dec 11, 2026.",
    ),
    LOK_ADALAT_COURT_CHALLAN(
        label = "Virtual Court / KSLSA National Lok Adalat (Dec 12, 2026)",
        settlementFactor = 0.50,
        trackGuidance = "Challans already escalated to Virtual Court require KSLSA Lok Adalat registration (in-person or e-Lok Adalat) for compoundable offences; drunk driving & injury accidents are excluded.",
    ),
    CONTEST_WRONG_CAMERA_CHALLAN(
        label = "Dispute Wrong Plate / Camera Error (eChallan Grievance)",
        settlementFactor = 0.0,
        trackGuidance = "Capture photo proof showing vehicle make/color/location mismatch and raise a formal grievance on echallan.parivahan.nic.in or BTP public eye portal before paying.",
    ),
}

private data class ChallanCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val cleared: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BtpEchallanLokAdalatBottomSheet(
    vehicleTitle: String = "BTP E-Challan & Lok Adalat Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var resolutionTrack by remember { mutableStateOf(ChallanResolutionTrack.KA_50_PERCENT_CONCESSION) }
    var nominalFineInput by remember { mutableStateOf("4500") }
    var pendingChallanCount by remember { mutableIntStateOf(3) }
    var sellingOrRenewingRcSoon by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                ChallanCheckItem(
                    id = "chl_check_parivahan_btp",
                    title = "Query VRN on Parivahan eChallan & BTP ASTraM for Police + Transport Dues",
                    detail = "Separate regular online e-challans from Virtual Court notices before paying",
                    cleared = true,
                ),
                ChallanCheckItem(
                    id = "chl_verify_photo_offence",
                    title = "Inspect Violation Photo, Timestamp, Location & Compoundable Status",
                    detail = "Confirm offence is compoundable (helmet, speed, signal, lane) and plate matches your vehicle",
                    cleared = true,
                ),
                ChallanCheckItem(
                    id = "chl_archive_receipt_vahan",
                    title = "Download Payment / Lok Adalat Award Receipt & Confirm Vahan Zero-Due Sync",
                    detail = "Portal sync can take a few days; keep receipt handy for Form 29/30 transfer or Form 25 renewal",
                    cleared = false,
                ),
            ),
        )
    }

    val nominalFineInr = (nominalFineInput.toIntOrNull() ?: 4500).coerceAtLeast(0)
    val estimatedSettlementInr = (nominalFineInr * resolutionTrack.settlementFactor).roundToInt()
    val estimatedSavingsInr = (nominalFineInr - estimatedSettlementInr).coerceAtLeast(0)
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
                        text = "BTP E-Challan & Lok Adalat Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (nominalFineInr == 0) "ZERO DUES" else "$pendingChallanCount PENDING",
                    color = if (nominalFineInr == 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • 2026 KA 50% concession, KSLSA Lok Adalat & Vahan clearance ($clearedCount/${checklist.size}):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ChallanResolutionTrack.entries.forEach { track ->
                    FilterChip(
                        selected = resolutionTrack == track,
                        onClick = { resolutionTrack = track },
                        label = { Text(track.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nominalFineInput,
                    onValueChange = { nominalFineInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Total Nominal Fines (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.25f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                listOf(1, 3, 5, 8).forEach { count ->
                    FilterChip(
                        selected = pendingChallanCount == count,
                        onClick = { pendingChallanCount = count },
                        label = { Text("${count}x", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Upcoming RC Transfer, Renewal or NOC Filing", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Pending challans block Vahan Form 29/30 transfer, Form 25 renewal & Form 28 NOC", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = sellingOrRenewingRcSoon,
                    onCheckedChange = { sellingOrRenewingRcSoon = it },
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
                        label = "Est. Settlement Outlay vs. Nominal Fine",
                        value = "₹${inrFormat.format(estimatedSettlementInr)} (Save ~₹${inrFormat.format(estimatedSavingsInr)})",
                        valueColor = Gold,
                    )
                    ChallanMetricRow(
                        label = "Vahan RTO & Enforcement Status",
                        value = if (nominalFineInr == 0) {
                            "Clear for Vahan Filings"
                        } else if (sellingOrRenewingRcSoon) {
                            "Clear Before Form 29/30 / Form 25 / NOC"
                        } else {
                            "$pendingChallanCount Pending Notice(s)"
                        },
                        valueColor = if (nominalFineInr == 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = resolutionTrack.trackGuidance,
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
                        shareChallanSettlementSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            pendingCount = pendingChallanCount,
                            nominalFormatted = inrFormat.format(nominalFineInr),
                            settlementFormatted = inrFormat.format(estimatedSettlementInr),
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
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://echallan.parivahan.nic.in/challan/challan-services"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan eChallan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareChallanSettlementSummary(
    context: Context,
    vehicleTitle: String,
    pendingCount: Int,
    nominalFormatted: String,
    settlementFormatted: String,
) {
    val summary = """
        I WANT — BTP E-Challan & Lok Adalat Settlement Log
        Vehicle: $vehicleTitle | Pending Challans: $pendingCount | Nominal Fines: ₹$nominalFormatted
        Est. Settlement Outlay: ₹$settlementFormatted (2026 KA 50% Concession / Lok Adalat Track)
        Checklist: Verify violation photo on echallan.parivahan.nic.in, download payment receipt & confirm Vahan clearance.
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
