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

private enum class HsrpColorFuelStickerType(
    val label: String,
    val stickerColorLabel: String,
    val stickerColorHex: Color,
    val basePlateAndStickerBenchmarkInr: Int,
    val ruleGuidance: String,
) {
    PETROL_CNG_LIGHT_BLUE(
        label = "Petrol / CNG (Light Blue Sticker)",
        stickerColorLabel = "Light Blue Third Mark",
        stickerColorHex = Color(0xFF64B5F6),
        basePlateAndStickerBenchmarkInr = 1150,
        ruleGuidance = "CMVR Rule 50 specifies a light blue color-coded fuel sticker (with registration mark & fuel type) on the inner front windshield alongside laser-marked HSRP plates with snap locks.",
    ),
    DIESEL_ORANGE(
        label = "Diesel (Orange Sticker)",
        stickerColorLabel = "Orange Third Mark",
        stickerColorHex = Color(0xFFFFB74D),
        basePlateAndStickerBenchmarkInr = 1200,
        ruleGuidance = "CMVR Rule 50 specifies an orange color-coded fuel sticker on the inner front windshield alongside front and rear HSRP plates linked to your Vahan chassis/engine record.",
    ),
    ELECTRIC_EV_GREEN_PLATE(
        label = "Electric Vehicle (EV Green Plate)",
        stickerColorLabel = "EV Green Plate + Sticker",
        stickerColorHex = Color(0xFF66BB6A),
        basePlateAndStickerBenchmarkInr = 1150,
        ruleGuidance = "Verify green-background HSRP with white/yellow characters per vehicle category, intact non-reusable snap locks, and live HSRP serial sync on Vahan.",
    ),
}

private enum class HsrpComplianceStatus(
    val label: String,
    val statusGuidance: String,
) {
    FULLY_COMPLIANT(
        label = "HSRP & Sticker Fitted + Vahan Synced",
        statusGuidance = "Confirm laser-etched PIN, intact non-reusable snap locks, legible registration digits, and active HSRP details on Parivahan Vahan.",
    ),
    MISSING_OR_DAMAGED_PLATE_OR_STICKER(
        label = "Missing / Damaged Plate or Sticker",
        statusGuidance = "Book an authorized HSRP/OEM replacement slot immediately; damaged or non-HSRP plates/stickers invite traffic fines and stall RTO Form 25/26/28/29-30/33/35 filings.",
    ),
    PENDING_AFFFIXATION_SLOT(
        label = "Slot Booked — Awaiting Affixation",
        statusGuidance = "Carry RC copy, mobile OTP access & existing vehicle/chassis details to the dealer or home-fitment appointment and retain the affixation receipt.",
    ),
}

private data class HsrpAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HsrpColorStickerGuardBottomSheet(
    vehicleTitle: String = "HSRP & Color Sticker Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var fuelStickerType by remember { mutableStateOf(HsrpColorFuelStickerType.PETROL_CNG_LIGHT_BLUE) }
    var complianceStatus by remember { mutableStateOf(HsrpComplianceStatus.FULLY_COMPLIANT) }
    var homeFitmentSelected by remember { mutableStateOf(false) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                HsrpAuditCheckItem(
                    id = "hsrp_laser_pin_snaplock",
                    title = "Verify Laser-Etched PIN, Chakra Hologram & Non-Reusable Snap Locks",
                    detail = "Ensure plates are not tampered, repainted, or fitted with ordinary screws",
                    verified = true,
                ),
                HsrpAuditCheckItem(
                    id = "hsrp_windshield_sticker",
                    title = "Confirm Color-Coded Fuel Sticker on Inner Front Windshield",
                    detail = "Light Blue for Petrol/CNG or Orange for Diesel with matching registration details",
                    verified = true,
                ),
                HsrpAuditCheckItem(
                    id = "hsrp_vahan_sync_rto_gate",
                    title = "Verify HSRP Serial Sync on Vahan Before RC Renewal, Transfer or NOC",
                    detail = "Prevents Vahan service rejection on Form 25, Form 26, Form 28, Form 29/30, Form 33 & Form 35",
                    verified = false,
                ),
            ),
        )
    }

    val homeFitmentSurchargeInr = if (homeFitmentSelected) 250 else 0
    val estimatedOutlayInr = fuelStickerType.basePlateAndStickerBenchmarkInr + homeFitmentSurchargeInr
    val verifiedCount = checklist.count { it.verified }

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
                    Icon(Icons.Rounded.Badge, contentDescription = null, tint = fuelStickerType.stickerColorHex)
                    Text(
                        text = "HSRP & Color Sticker Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (complianceStatus == HsrpComplianceStatus.FULLY_COMPLIANT) "COMPLIANT" else "ACTION DUE",
                    color = if (complianceStatus == HsrpComplianceStatus.FULLY_COMPLIANT) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 50 plates, fuel sticker color & Vahan sync ($verifiedCount/${checklist.size}):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HsrpColorFuelStickerType.entries.forEach { fuelType ->
                    FilterChip(
                        selected = fuelStickerType == fuelType,
                        onClick = { fuelStickerType = fuelType },
                        label = { Text(fuelType.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HsrpComplianceStatus.entries.forEach { status ->
                    FilterChip(
                        selected = complianceStatus == status,
                        onClick = { complianceStatus = status },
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
                    Text("Include Home / Office Fitment Convenience Slot", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Available on select authorized portals for Bengaluru (KA-01–KA-53) fitments", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = homeFitmentSelected,
                    onCheckedChange = { homeFitmentSelected = it },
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
                            if (item.verified) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.verified,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(verified = checked) else it }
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
                        label = "Sticker Spec & Replacement Benchmark",
                        value = "${fuelStickerType.stickerColorLabel} • ~₹${inrFormat.format(estimatedOutlayInr)}",
                        valueColor = Gold,
                    )
                    HsrpMetricRow(
                        label = "Compliance & Vahan Gate",
                        value = complianceStatus.label,
                        valueColor = if (complianceStatus == HsrpComplianceStatus.FULLY_COMPLIANT) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${fuelStickerType.ruleGuidance} ${complianceStatus.statusGuidance}",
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
                    onClick = { openParivahanHsrpPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vahan Portal", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareHsrpAuditSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            fuelStickerLabel = fuelStickerType.label,
                            statusLabel = complianceStatus.label,
                            estimatedOutlayFormatted = inrFormat.format(estimatedOutlayInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share HSRP Check", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun HsrpMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanHsrpPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareHsrpAuditSummary(
    context: Context,
    vehicleTitle: String,
    fuelStickerLabel: String,
    statusLabel: String,
    estimatedOutlayFormatted: String,
) {
    val summary = """
        I WANT — HSRP & Color-Coded Fuel Sticker Audit (CMVR Rule 50)
        Vehicle: $vehicleTitle | Fuel/Sticker: $fuelStickerLabel
        Status: $statusLabel | Replacement Benchmark: ~₹$estimatedOutlayFormatted
        Checklist: Verify laser PIN, snap locks, windshield fuel sticker & Vahan HSRP sync before RTO transactions.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share HSRP Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
