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

private enum class ChallanViolationType(
    val label: String,
    val typicalFineInr: Int,
    val statutoryBasisAndNote: String,
) {
    RED_LIGHT_STOP_LINE(
        label = "Signal Jump / Stop Line Violation (ITMS Camera)",
        typicalFineInr = 1000,
        statutoryBasisAndNote = "Check camera timestamp, signal phase & vehicle plate capture before paying or contesting.",
    ),
    NO_HELMET_SEATBELT(
        label = "No Helmet (Rider/Pillion) or No Seatbelt",
        typicalFineInr = 500,
        statutoryBasisAndNote = "Verify rider/occupant visibility in high-res evidence snap; repeat violations carry higher scrutiny.",
    ),
    WRONG_SIDE_NO_ENTRY(
        label = "Wrong-Side Driving / One-Way / No-Entry",
        typicalFineInr = 1500,
        statutoryBasisAndNote = "High safety enforcement priority in Bengaluru; check junction signage & lane markings.",
    ),
    SPEEDING_HSRP_TINT(
        label = "Overspeeding / Non-HSRP Plate / Sun Film",
        typicalFineInr = 1000,
        statutoryBasisAndNote = "Ensure HSRP plates have non-reusable snap-locks and window light transmittance complies with rules.",
    ),
}

private enum class ChallanResolutionPath(
    val label: String,
    val settlementNote: String,
) {
    PAY_OFFICIAL_PORTAL(
        label = "Pay Directly on Official e-Challan / BTP Portal",
        settlementNote = "Fastest way to clear a Vahan RC hold so Form 25/28/29/30/33/35 filings proceed immediately.",
    ),
    VIRTUAL_COURT_CONTEST(
        label = "Contest / Refer via Traffic Virtual Court / Lok Adalat",
        settlementNote = "Use when plate misread, wrong vehicle, sold-prior-to-date, or duplicate challan occurs; keep evidence ready.",
    ),
}

private data class ChallanGuardCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BtpEchallanGuardBottomSheet(
    vehicleTitle: String = "Bengaluru Vehicle (KA-01–KA-53)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vrnInput by remember { mutableStateOf("") }
    var violationType by remember { mutableStateOf(ChallanViolationType.RED_LIGHT_STOP_LINE) }
    var openChallanCount by remember { mutableIntStateOf(2) }
    var resolutionPath by remember { mutableStateOf(ChallanResolutionPath.PAY_OFFICIAL_PORTAL) }
    var blockingVahanFiling by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                ChallanGuardCheckItem(
                    id = "btp_evidence_photo",
                    title = "Inspect Challan Evidence Photo, Timestamp & Location on Official Portal",
                    detail = "Never pay via unverified SMS/WhatsApp APK links or unofficial third-party discount agents",
                    ready = true,
                ),
                ChallanGuardCheckItem(
                    id = "btp_vahan_receipt",
                    title = "Download & Archive Official Payment Receipt / Court Disposal Order",
                    detail = "Confirm open challan count drops to 0 on Parivahan before submitting RTO forms",
                    ready = false,
                ),
                ChallanGuardCheckItem(
                    id = "btp_dispute_proof",
                    title = "If Wrongly Issued: Log Sale Delivery Note, GPS Trip Log or Plate Photo",
                    detail = "Supports grievance / Virtual Court representation when challan does not belong to you",
                    ready = false,
                ),
            ),
        )
    }

    val cleanVrn = vrnInput.trim().uppercase()
    val totalOpenFineExposureInr = openChallanCount * violationType.typicalFineInr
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
                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = Gold)
                    Text(
                        text = "BTP E-Challan & Virtual Court Guard",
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
                text = "$vehicleTitle • Audit BTP notices, Vahan transfer blocks & Virtual Court options:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = cleanVrn,
                    onValueChange = { vrnInput = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(10) },
                    label = { Text("Vehicle No. (e.g. KA01AB1234)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.2f),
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
                    modifier = Modifier.weight(0.8f),
                ) {
                    listOf(1, 2, 3, 5).forEach { count ->
                        FilterChip(
                            selected = openChallanCount == count,
                            onClick = { openChallanCount = count },
                            label = { Text("$count", style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ChallanViolationType.entries.forEach { option ->
                    FilterChip(
                        selected = violationType == option,
                        onClick = { violationType = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ChallanResolutionPath.entries.forEach { path ->
                    FilterChip(
                        selected = resolutionPath == path,
                        onClick = { resolutionPath = path },
                        label = { Text(path.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Pending Challans Blocking RC Transfer / NOC / Renewal", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Clearance is typically required before Vahan processes ownership, NOC, or fitness requests", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = blockingVahanFiling,
                    onCheckedChange = { blockingVahanFiling = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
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
                    ChallanMetricRow(
                        label = "Est. Challan Exposure ($openChallanCount × ₹${inrFormat.format(violationType.typicalFineInr)})",
                        value = "₹${inrFormat.format(totalOpenFineExposureInr)}",
                        valueColor = Gold,
                    )
                    ChallanMetricRow(
                        label = "Vahan RC Workflow Status",
                        value = if (blockingVahanFiling) "HOLD RISK (Clear Before Filing)" else "No Active Filing Block",
                        valueColor = if (blockingVahanFiling) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${resolutionPath.settlementNote} ${violationType.statutoryBasisAndNote}",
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
                        shareChallanAuditSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            vrn = cleanVrn.ifBlank { "Enter KA Registration" },
                            openCount = openChallanCount,
                            exposureFormatted = inrFormat.format(totalOpenFineExposureInr),
                            pathLabel = resolutionPath.label,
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
        Toast.makeText(context, "No browser found to open Parivahan e-Challan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareChallanAuditSummary(
    context: Context,
    vehicleTitle: String,
    vrn: String,
    openCount: Int,
    exposureFormatted: String,
    pathLabel: String,
) {
    val log = """
        I WANT — BTP E-Challan Audit Summary
        Vehicle: $vehicleTitle ($vrn)
        Open Challans Tracked: $openCount | Estimated Exposure: ₹$exposureFormatted
        Action Plan: $pathLabel
        Verification: Always check evidence photo & pay/contest only on official Parivahan / BTP portals.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, log)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Challan Log via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
