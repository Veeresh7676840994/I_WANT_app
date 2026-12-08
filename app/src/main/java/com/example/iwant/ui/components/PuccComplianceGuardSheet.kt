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
import androidx.compose.material.icons.rounded.Eco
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

private enum class PuccFuelAndStandard(
    val label: String,
    val typicalCycleMonths: Int,
    val readinessNote: String,
) {
    PETROL_CNG_BS6("Petrol / CNG (BS-VI)", 12, "Check CO, HC & Lambda readings; take a brisk 15–20 min warm-up drive before testing so catalytic converter & sensors are at operating temperature."),
    PETROL_CNG_BS4_OLDER("Petrol / CNG (BS-IV or Older)", 6, "Typically requires renewal every 6 months; confirm exact printed PUCC expiry date & Vahan emission status."),
    DIESEL_BS6_DPF("Diesel BS-VI (With DPF / SCR)", 12, "Avoid short low-RPM city-only idling right before test; ensure Diesel Particulate Filter (DPF) regeneration is healthy so smoke/opacity passes cleanly."),
    DIESEL_BS4_OLDER("Diesel (BS-IV or Older)", 6, "Typically requires renewal every 6 months; check air filter & injector health if smoke opacity runs high."),
}

private data class PuccChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuccComplianceGuardBottomSheet(
    vehicleTitle: String = "PUCC & Emission Audit (Bengaluru)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var fuelStandard by remember { mutableStateOf(PuccFuelAndStandard.PETROL_CNG_BS6) }
    var daysUntilPuccExpiry by remember { mutableIntStateOf(14) }
    var vahanEmissionSynced by remember { mutableStateOf(true) }
    var insuranceOrRtoRenewalUpcoming by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                PuccChecklistItem(
                    id = "puc_vahan_reflect",
                    title = "Verify PUCC Record Reflects on Vahan / mParivahan (Not Just Slip)",
                    detail = "Insurers & Vahan RTO workflows check central emission status when issuing policies or transfers",
                    ready = true,
                ),
                PuccChecklistItem(
                    id = "puc_warm_exhaust",
                    title = "Warm Up Engine & Check Exhaust Leak / Warning Lamps Before Test",
                    detail = "Leaking exhaust pipes or engine check lights can fail emission sampling or skew readings",
                    ready = true,
                ),
                PuccChecklistItem(
                    id = "puc_archive_copy",
                    title = "Save Digital & Physical PUCC Copy Alongside RC & Insurance",
                    detail = "Keeps roadside compliance and upcoming renewals friction-free",
                    ready = false,
                ),
            ),
        )
    }

    val isExpired = daysUntilPuccExpiry <= 0
    val isExpiringSoon = daysUntilPuccExpiry in 1..21
    val estPuccFeeInr = if (fuelStandard.name.startsWith("DIESEL")) 150 else 110
    val penaltyExposureInr = if (isExpired) 10000 else 0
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
                    Icon(Icons.Rounded.Eco, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "PUCC & Vahan Emission Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (isExpired) "EXPIRED" else "${daysUntilPuccExpiry}d Left",
                    color = when {
                        isExpired -> Color(0xFFEF5350)
                        isExpiringSoon -> Color(0xFFFFB74D)
                        else -> Color(0xFF66BB6A)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • CMVR Rule 115 validity, Vahan sync & MV Act Sec 190(2) check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PuccFuelAndStandard.entries.forEach { option ->
                    FilterChip(
                        selected = fuelStandard == option,
                        onClick = { fuelStandard = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(45, 14, 5, -7).forEach { days ->
                    FilterChip(
                        selected = daysUntilPuccExpiry == days,
                        onClick = { daysUntilPuccExpiry = days },
                        label = {
                            Text(
                                text = if (days > 0) "${days}d Left" else "Expired ${-days}d",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Emission Certificate Synced on Vahan", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Un-synced PUCC can block online motor insurance renewal or RTO filings", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vahanEmissionSynced,
                    onCheckedChange = { vahanEmissionSynced = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Insurance Renewal or RTO Filing Coming Up", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Renew PUCC early so active emission status is live during checkout", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = insuranceOrRtoRenewalUpcoming,
                    onCheckedChange = { insuranceOrRtoRenewalUpcoming = it },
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
                    PuccMetricRow(
                        label = "Typical Cycle: ${fuelStandard.typicalCycleMonths} Mos | Est. Test Fee",
                        value = "~₹${inrFormat.format(estPuccFeeInr)}",
                        valueColor = Gold,
                    )
                    PuccMetricRow(
                        label = "MV Act Sec 190(2) / Renewal Block Status",
                        value = when {
                            isExpired -> "Expired — Fine Risk Up to ₹${inrFormat.format(penaltyExposureInr)}"
                            !vahanEmissionSynced -> "Check Vahan Sync Before Renewal"
                            isExpiringSoon -> "Renew Within ${daysUntilPuccExpiry} Days ($readyCount/${checklist.size} Ready)"
                            else -> "Compliant & Active"
                        },
                        valueColor = when {
                            isExpired -> Color(0xFFEF5350)
                            !vahanEmissionSynced || isExpiringSoon -> Color(0xFFFFB74D)
                            else -> Color(0xFF66BB6A)
                        },
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = fuelStandard.readinessNote,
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
                    Text("PUC Status", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        sharePuccReminder(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            fuelLabel = fuelStandard.label,
                            daysRemaining = daysUntilPuccExpiry,
                            vahanSynced = vahanEmissionSynced,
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
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://puc.parivahan.gov.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan PUC portal", Toast.LENGTH_SHORT).show()
    }
}

private fun sharePuccReminder(
    context: Context,
    vehicleTitle: String,
    fuelLabel: String,
    daysRemaining: Int,
    vahanSynced: Boolean,
) {
    val statusText = if (daysRemaining > 0) "$daysRemaining days remaining" else "EXPIRED by ${-daysRemaining} days"
    val note = """
        I WANT — PUCC Emission Compliance Check
        Vehicle: $vehicleTitle | Standard: $fuelLabel
        Status: $statusText | Vahan Synced: ${if (vahanSynced) "Yes" else "Verify / Sync Needed"}
        Reminder: Keep PUCC active and reflected on Vahan before roadside checks, insurance renewal, or RTO filings.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, note)
    }
    val chooser = Intent.createChooser(sendIntent, "Share PUCC Check via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
