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

private enum class HsrpVehicleType(
    val label: String,
    val estReplacementFeeInr: Int,
    val stickerRuleNote: String,
) {
    TWO_WHEELER("Two-Wheeler (Front + Rear HSRP)", 520, "Two-wheelers require front and rear HSRP plates with non-reusable snap-locks; confirm Vahan fitment update."),
    PETROL_CNG_CAR("Petrol / CNG Car (HSRP + Light-Blue 3rd Sticker)", 1150, "Requires front/rear HSRP plates plus inner windscreen 3rd registration sticker with light-blue fuel strip."),
    DIESEL_CAR("Diesel Car / SUV (HSRP + Orange 3rd Sticker)", 1250, "Requires front/rear HSRP plates plus inner windscreen 3rd registration sticker with orange fuel strip."),
    ELECTRIC_EV("Pure Electric Vehicle (Green Plate + EV Sticker)", 950, "Verify EV-compliant plate format & Vahan registration mark alignment on both ends."),
}

private enum class HsrpIssueStatus(
    val label: String,
    val penaltyExposureInr: Int,
    val actionGuidance: String,
) {
    COMPLIANT_INTACT("Plates, Snap-Locks & 3rd Sticker Intact", 0, "Keep Vahan/HSRP booking receipt archived alongside RC & insurance for quick roadside verification."),
    DAMAGED_OR_LOST("Plate Damaged, Lost, Peeling or Snap-Lock Broken", 5000, "Order official replacement on BookMyHSRP / authorized portal & retain order receipt while awaiting fitment."),
    NON_HSRP_OR_MISSING("Non-HSRP / Missing Plate or Missing 3rd Sticker", 10000, "Book official HSRP/sticker immediately; avoid roadside unapproved plates that fail laser-PIN & Vahan checks."),
}

private data class HsrpGuardCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HsrpComplianceGuardBottomSheet(
    vehicleTitle: String = "Bengaluru HSRP & Sticker Audit (KA)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleType by remember { mutableStateOf(HsrpVehicleType.PETROL_CNG_CAR) }
    var issueStatus by remember { mutableStateOf(HsrpIssueStatus.COMPLIANT_INTACT) }
    var vahanLaserPinUpdated by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                HsrpGuardCheckItem(
                    id = "hsrp_snap_locks",
                    title = "Verify Non-Reusable Snap-Locks & Laser-Etched IND / PIN Marking",
                    detail = "Ensure plates are not bolted/screwed loosely or fitted with illegal fancy fonts",
                    ready = true,
                ),
                HsrpGuardCheckItem(
                    id = "hsrp_third_sticker",
                    title = "Confirm Inner Windscreen 3rd Sticker Matches VRN, RTO & Fuel Color",
                    detail = "Light-blue for Petrol/CNG and orange for Diesel on applicable four-wheelers",
                    ready = true,
                ),
                HsrpGuardCheckItem(
                    id = "hsrp_vahan_sync",
                    title = "Check Vahan RC Status for HSRP Serial / Fitment Confirmation",
                    detail = "Prevents friction during ownership transfer (Form 29/30), renewal (Form 25), or NOC (Form 28)",
                    ready = false,
                ),
            ),
        )
    }

    val readyCount = checklist.count { it.ready }
    val needsReplacement = issueStatus != HsrpIssueStatus.COMPLIANT_INTACT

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
                        text = "HSRP & 3rd Sticker Compliance Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (!needsReplacement && readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 50 snap-lock & sticker check, replacement cost & fine risk:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HsrpVehicleType.entries.forEach { option ->
                    FilterChip(
                        selected = vehicleType == option,
                        onClick = { vehicleType = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HsrpIssueStatus.entries.forEach { status ->
                    FilterChip(
                        selected = issueStatus == status,
                        onClick = { issueStatus = status },
                        label = { Text(status.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("HSRP Laser PIN Recorded on Vahan 4.0", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Confirms authorized fitment rather than unauthorized plate duplication", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vahanLaserPinUpdated,
                    onCheckedChange = { vahanLaserPinUpdated = it },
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
                    HsrpMetricRow(
                        label = "Est. Official Replacement / Fitment Cost",
                        value = if (needsReplacement) "~₹${inrFormat.format(vehicleType.estReplacementFeeInr)}" else "₹0 (Compliant)",
                        valueColor = Gold,
                    )
                    HsrpMetricRow(
                        label = "Enforcement Fine Risk Exposure",
                        value = if (issueStatus.penaltyExposureInr > 0) "Up to ₹${inrFormat.format(issueStatus.penaltyExposureInr)}" else "₹0 (No Violation)",
                        valueColor = if (issueStatus.penaltyExposureInr > 0) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${issueStatus.actionGuidance} ${vehicleType.stickerRuleNote}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openBookMyHsrpPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Order / Track HSRP on BookMyHSRP Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun HsrpMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openBookMyHsrpPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://bookmyhsrp.com/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open BookMyHSRP portal", Toast.LENGTH_SHORT).show()
    }
}
