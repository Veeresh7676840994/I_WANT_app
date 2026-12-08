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
import androidx.compose.material.icons.rounded.Badge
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

private enum class DuplicateRcCategory(
    val label: String,
    val rule81DuplicateFeeInr: Int,
    val smartCardFeeInr: Int,
) {
    TWO_WHEELER("Two-Wheeler (Bike / Scooter)", 150, 200),
    PRIVATE_CAR_LMV("Private Car / SUV (LMV)", 300, 200),
}

private enum class RecoveryIncidentMode(
    val label: String,
    val requiresPoliceComplaint: Boolean,
    val guidanceNote: String,
) {
    RC_LOST_OR_STOLEN(
        label = "Form 26: RC Lost / Stolen",
        requiresPoliceComplaint = true,
        guidanceNote = "File police report/FIR immediately with exact date; keep mParivahan / DigiLocker RC copy handy while processing.",
    ),
    RC_TORN_OR_DAMAGED(
        label = "Form 26: RC Torn / Chip Damaged",
        requiresPoliceComplaint = false,
        guidanceNote = "Surrender the damaged/mutilated RC card at the RTO; no police report needed unless lost/stolen.",
    ),
    HSRP_LOST_OR_DAMAGED(
        label = "HSRP Plate Lost / Cracked / Faded",
        requiresPoliceComplaint = true,
        guidanceNote = "Order replacement HSRP via authorized OEM/HSRP portal with snap-locks; file FIR/NCR if stolen or lost.",
    ),
}

private data class RecoveryCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuplicateRcAndHsrpBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleClass by remember { mutableStateOf(DuplicateRcCategory.PRIVATE_CAR_LMV) }
    var incidentMode by remember { mutableStateOf(RecoveryIncidentMode.RC_LOST_OR_STOLEN) }
    var hasActiveHypothecation by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                RecoveryCheckItem(
                    id = "rec_police_fir",
                    title = "Police FIR / Lost Report Copy (When Lost or Stolen)",
                    detail = "Mandatory for lost/stolen RC or HSRP replacement; record police station & complaint date",
                    ready = true,
                ),
                RecoveryCheckItem(
                    id = "rec_financier_noc",
                    title = "Financier NOC / Consent on Form 26 (If Under Active Loan)",
                    detail = "Form 26 is submitted in duplicate; active hypothecation carries forward on the new RC",
                    ready = false,
                ),
                RecoveryCheckItem(
                    id = "rec_ins_puc_challan",
                    title = "Valid Insurance, Active PUC, Owner ID & Cleared E-Challans",
                    detail = "Clear pending traffic challans so Vahan application does not stall during RTO scrutiny",
                    ready = true,
                ),
                RecoveryCheckItem(
                    id = "rec_hsrp_snaplock",
                    title = "Book Authorized HSRP Replacement with Non-Reusable Snap-Locks",
                    detail = "Match fuel sticker color (Blue Petrol/CNG, Orange Diesel, Green EV) & chassis/engine details",
                    ready = false,
                ),
            ),
        )
    }

    val estimatedVahanFeeInr = if (incidentMode == RecoveryIncidentMode.HSRP_LOST_OR_DAMAGED) {
        0
    } else {
        vehicleClass.rule81DuplicateFeeInr + vehicleClass.smartCardFeeInr
    }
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
                    Icon(Icons.Rounded.Badge, contentDescription = null, tint = Gold)
                    Text(
                        text = "Duplicate RC (Form 26) & HSRP Guard",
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
                text = "$vehicleTitle • CMVR Rule 53 duplicate RC & authorized HSRP replacement:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                RecoveryIncidentMode.entries.forEach { mode ->
                    FilterChip(
                        selected = incidentMode == mode,
                        onClick = { incidentMode = mode },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DuplicateRcCategory.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleClass == option,
                        onClick = { vehicleClass = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Active Loan / Hypothecation on RC", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Requires lender NOC/consent on Form 26; loan endorsement stays on duplicate RC", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasActiveHypothecation,
                    onCheckedChange = { hasActiveHypothecation = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 180.dp),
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
                    DuplicateMetricRow(
                        label = if (incidentMode == RecoveryIncidentMode.HSRP_LOST_OR_DAMAGED) {
                            "Vahan Duplicate RC Fee (HSRP Selected)"
                        } else {
                            "Rule 81 Duplicate RC + Smart Card Fee"
                        },
                        value = if (estimatedVahanFeeInr > 0) "₹${inrFormat.format(estimatedVahanFeeInr)}" else "Pay OEM HSRP Fee",
                        valueColor = Gold,
                    )
                    DuplicateMetricRow(
                        label = "Police Report / FIR Requirement",
                        value = if (incidentMode.requiresPoliceComplaint) "Required (If Lost/Stolen)" else "Not Needed (Damaged Card)",
                        valueColor = if (incidentMode.requiresPoliceComplaint) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = incidentMode.guidanceNote,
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
                    onClick = { openParivahanDuplicateRcPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Form 26 on Vahan", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { openBookMyHsrpPortal(context) },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("HSRP Replacement", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun DuplicateMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanDuplicateRcPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun openBookMyHsrpPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://bookmyhsrp.com/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open HSRP portal", Toast.LENGTH_SHORT).show()
    }
}
