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
import androidx.compose.material.icons.rounded.BuildCircle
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

private enum class EmissionStandardTier(
    val label: String,
    val puccValidityMonths: Int,
    val tierGuidance: String,
) {
    BS6_PETROL_CNG_DIESEL(
        label = "BS-VI Vehicle (12-Month PUCC Validity • NIC Vahan Synced)",
        puccValidityMonths = 12,
        tierGuidance = "New vehicles are exempt for the first 12 months from registration; thereafter renew every 12 months at a Vahan-integrated Bengaluru testing centre so the certificate reflects live on mParivahan.",
    ),
    BS4_AND_EARLIER(
        label = "BS-IV / Pre-BS-VI Vehicle (6-Month PUCC Validity)",
        puccValidityMonths = 6,
        tierGuidance = "Renew every 6 months; driving without a valid Vahan-synced PUCC attracts ₹1,000 first-offence / ₹2,000 repeat penalty under MV Act Sec 190(2) and can trigger DL suspension.",
    ),
    PURE_ELECTRIC_BEV(
        label = "Pure Electric (BEV • Zero Tailpipe Emission Exempt)",
        puccValidityMonths = 0,
        tierGuidance = "Pure battery-electric vehicles produce zero tailpipe emissions and are exempt from PUCC testing; focus on high-voltage battery cooling & scheduled OEM service intervals.",
    ),
}

private data class GuardServiceWarrantyCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuccServiceWarrantyGuardBottomSheet(
    vehicleTitle: String = "PUCC, Service & Warranty Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var emissionTier by remember { mutableStateOf(EmissionStandardTier.BS6_PETROL_CNG_DIESEL) }
    var kmSinceLastServiceInput by remember { mutableStateOf("6800") }
    var serviceIntervalKmInput by remember { mutableStateOf("10000") }
    var puccSyncedOnVahan by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                GuardServiceWarrantyCheckItem(
                    id = "pucc_nic_vahan_live_check",
                    title = "Verify Live PUCC Expiry Date on puc.parivahan.gov.in / mParivahan",
                    detail = "Handwritten or offline slips not uploaded to NIC Vahan are treated as invalid by ITMS cameras",
                    verified = true,
                ),
                GuardServiceWarrantyCheckItem(
                    id = "svc_oem_interval_and_gst_invoice",
                    title = "Log Periodic Service Within OEM Km/Month Window & Archive GST Job Card",
                    detail = "Missing scheduled oil/filter services or unapproved fluid grades can void powertrain warranty",
                    verified = true,
                ),
                GuardServiceWarrantyCheckItem(
                    id = "svc_no_wire_splice_accessories",
                    title = "Use Coupler-to-Coupler Plugs Only (No OEM Wiring Harness Splicing)",
                    detail = "Cutting factory wires for dashcams, horns, or fog lamps gives dealers grounds to deny electrical claims",
                    verified = false,
                ),
            ),
        )
    }

    val kmRun = (kmSinceLastServiceInput.toIntOrNull() ?: 6800).coerceAtLeast(0)
    val intervalKm = (serviceIntervalKmInput.toIntOrNull() ?: 10000).coerceAtLeast(1000)
    val kmRemaining = (intervalKm - kmRun).coerceAtLeast(0)
    val serviceDueSoon = kmRemaining <= 1000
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
                    Icon(Icons.Rounded.BuildCircle, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "PUCC, Service & Warranty Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (puccSyncedOnVahan) "VAHAN OK" else "SYNC PUCC",
                    color = if (puccSyncedOnVahan) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 115 PUCC Vahan sync, service interval & OEM warranty shield:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EmissionStandardTier.entries.forEach { tier ->
                    FilterChip(
                        selected = emissionTier == tier,
                        onClick = { emissionTier = tier },
                        label = { Text(tier.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = kmSinceLastServiceInput,
                    onValueChange = { kmSinceLastServiceInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Km Since Service") },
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
                    value = serviceIntervalKmInput,
                    onValueChange = { serviceIntervalKmInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("OEM Interval (km)") },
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
                    Text("PUCC Certificate Verified Live on Parivahan Vahan", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Prevents ₹1,000–₹2,000 MV Act Sec 190(2) fines & RTO blocks", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = puccSyncedOnVahan,
                    onCheckedChange = { puccSyncedOnVahan = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 150.dp),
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
                    PuccMetricRow(
                        label = "Next Service Cushion & PUCC Cycle",
                        value = "$kmRemaining km left • ${if (emissionTier.puccValidityMonths > 0) "${emissionTier.puccValidityMonths}M PUCC" else "BEV Exempt"}",
                        valueColor = if (!serviceDueSoon) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    PuccMetricRow(
                        label = "Warranty & Emission Readiness Gate",
                        value = "${if (puccSyncedOnVahan) "NIC Synced" else "Check Vahan"} • $verifiedCount/${checklist.size} checks",
                        valueColor = Gold,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = emissionTier.tierGuidance,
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
                    onClick = { openParivahanPuccPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Verify PUCC", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        sharePuccServiceSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            kmRemaining = kmRemaining,
                            puccSynced = puccSyncedOnVahan,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Service Log", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun PuccMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanPuccPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://puc.parivahan.gov.in/puc/views/PucCertificate.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan PUCC portal", Toast.LENGTH_SHORT).show()
    }
}

private fun sharePuccServiceSummary(
    context: Context,
    vehicleTitle: String,
    kmRemaining: Int,
    puccSynced: Boolean,
) {
    val summary = """
        I WANT — PUCC, Service & OEM Warranty Audit
        Vehicle: $vehicleTitle | Next Service Cushion: $kmRemaining km | PUCC Vahan Synced: ${if (puccSynced) "Yes" else "Pending"}
        Checklist: Verify live PUCC on puc.parivahan.gov.in, log OEM scheduled services & avoid wire-spliced accessories.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share PUCC & Service Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
