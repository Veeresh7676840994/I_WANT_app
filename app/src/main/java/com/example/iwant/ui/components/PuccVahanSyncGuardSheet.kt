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
import androidx.compose.material.icons.rounded.Co2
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

private enum class PuccEmissionStandard(
    val label: String,
    val validityMonths: Int,
    val feeBenchmarkInr: Int,
    val normGuidance: String,
) {
    BS6_OR_BS4_COMPLIANT(
        label = "BS-IV / BS-VI Petrol, CNG or Diesel",
        validityMonths = 12,
        feeBenchmarkInr = 120,
        normGuidance = "Carries 12-month PUCC validity (new vehicles get a 1-year initial exemption from first registration date); verify live upload on Parivahan PUCC.",
    ),
    PRE_BS4_LEGACY(
        label = "Pre-BS-IV / Legacy Vehicle",
        validityMonths = 6,
        feeBenchmarkInr = 100,
        normGuidance = "Requires PUCC renewal every 6 months at a Vahan-linked emission testing center; keep air filter & engine tune clean before testing.",
    ),
    PURE_ELECTRIC_EV(
        label = "Battery Electric Vehicle (Zero Tailpipe)",
        validityMonths = 0,
        feeBenchmarkInr = 0,
        normGuidance = "Pure Battery Electric Vehicles (BEVs) have zero tailpipe emissions and are exempt from PUCC; hybrid/CNG vehicles still require valid PUCC.",
    ),
}

private data class PuccCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuccVahanSyncGuardBottomSheet(
    vehicleTitle: String = "PUCC & Vahan Sync Guard (BLR)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var emissionStandard by remember { mutableStateOf(PuccEmissionStandard.BS6_OR_BS4_COMPLIANT) }
    var daysUntilPuccExpiry by remember { mutableIntStateOf(22) }
    var liveOnParivahanPortal by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                PuccCheckItem(
                    id = "puc_vahan_online_check",
                    title = "Confirm PUCC Serial Number & Expiry Live on Parivahan PUCC Portal",
                    detail = "Handwritten or offline slips without Vahan server sync do not clear RTO or insurance checks",
                    verified = true,
                ),
                PuccCheckItem(
                    id = "puc_vrn_fuel_match",
                    title = "Verify Exact Registration Number, Fuel Type & Reading Values on Certificate",
                    detail = "Ensure CO/HC or smoke density readings & vehicle class match RC records",
                    verified = true,
                ),
                PuccCheckItem(
                    id = "puc_ins_rto_gate",
                    title = "Keep Active PUCC Ready Before Motor Insurance Renewal or Vahan Filings",
                    detail = "Required for insurance renewal, Form 29/30 transfer, Form 25 renewal & Form 28 NOC",
                    verified = false,
                ),
            ),
        )
    }

    val isExpired = emissionStandard != PuccEmissionStandard.PURE_ELECTRIC_EV && daysUntilPuccExpiry < 0
    val isDueSoon = emissionStandard != PuccEmissionStandard.PURE_ELECTRIC_EV && daysUntilPuccExpiry in 0..15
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
                    Icon(Icons.Rounded.Co2, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "PUCC & Vahan Sync Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = when {
                        emissionStandard == PuccEmissionStandard.PURE_ELECTRIC_EV -> "BEV EXEMPT"
                        isExpired -> "EXPIRED"
                        !liveOnParivahanPortal -> "SYNC GAP"
                        else -> "${daysUntilPuccExpiry}d LEFT"
                    },
                    color = when {
                        emissionStandard == PuccEmissionStandard.PURE_ELECTRIC_EV -> Color(0xFF66BB6A)
                        isExpired || !liveOnParivahanPortal -> Color(0xFFFFB74D)
                        else -> Color(0xFF66BB6A)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Emission norm validity, Vahan portal sync & MV Act Sec 190(2) guard:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PuccEmissionStandard.entries.forEach { norm ->
                    FilterChip(
                        selected = emissionStandard == norm,
                        onClick = { emissionStandard = norm },
                        label = { Text(norm.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            if (emissionStandard != PuccEmissionStandard.PURE_ELECTRIC_EV) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(90, 22, 7, -10).forEach { days ->
                        FilterChip(
                            selected = daysUntilPuccExpiry == days,
                            onClick = { daysUntilPuccExpiry = days },
                            label = {
                                Text(
                                    text = if (days >= 0) "${days}d Left" else "Exp ${-days}d",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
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
                    Text("Certificate Reflected Live on Parivahan PUCC", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Ensures traffic cameras, insurers & RTOs see an active PUCC record", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = liveOnParivahanPortal,
                    onCheckedChange = { liveOnParivahanPortal = it },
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
                        label = "Cycle & Testing Fee Benchmark",
                        value = if (emissionStandard == PuccEmissionStandard.PURE_ELECTRIC_EV) {
                            "Exempt (Zero Tailpipe BEV)"
                        } else {
                            "${emissionStandard.validityMonths}-Month Cycle • ~₹${inrFormat.format(emissionStandard.feeBenchmarkInr)}"
                        },
                        valueColor = Gold,
                    )
                    PuccMetricRow(
                        label = "Vahan Sync & Enforcement Status",
                        value = when {
                            emissionStandard == PuccEmissionStandard.PURE_ELECTRIC_EV -> "No PUCC Needed ($verifiedCount/${checklist.size} checked)"
                            isExpired -> "Renew Immediately — Sec 190(2) Fine Risk"
                            !liveOnParivahanPortal -> "Re-Test at Vahan-Linked Center"
                            isDueSoon -> "Renew Within $daysUntilPuccExpiry Day(s)"
                            else -> "Active & Synced ($verifiedCount/${checklist.size} checked)"
                        },
                        valueColor = if (isExpired || !liveOnParivahanPortal || isDueSoon) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = emissionStandard.normGuidance,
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
                    Text("Verify PUCC Online", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        sharePuccSummary(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            normLabel = emissionStandard.label,
                            daysLeft = daysUntilPuccExpiry,
                            vahanSynced = liveOnParivahanPortal,
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share PUCC Check", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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

private fun sharePuccSummary(
    context: Context,
    vehicleTitle: String,
    normLabel: String,
    daysLeft: Int,
    vahanSynced: Boolean,
) {
    val statusText = if (daysLeft >= 0) "$daysLeft day(s) remaining" else "Expired ${-daysLeft} day(s) ago"
    val summary = """
        I WANT — PUCC Validity & Vahan Sync Check
        Vehicle: $vehicleTitle | Norm: $normLabel
        Validity Status: $statusText | Parivahan PUCC Sync: ${if (vahanSynced) "Verified Live" else "Action Required"}
        Checklist: Verify serial number on puc.parivahan.gov.in and keep active PUCC before insurance renewal or RTO filings.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share PUCC Check via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
