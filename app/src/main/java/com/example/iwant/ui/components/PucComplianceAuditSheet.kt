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

private enum class EmissionNormStandard(
    val label: String,
    val ruleNote: String,
) {
    BS6_VEHICLE(
        label = "BS-VI (Registered April 2020 Onwards)",
        ruleNote = "Nov 2026 Rule 115(7A): 3-yr validity (≤6 yrs old), 1-yr (6–10 yrs), 6-mo (>10 yrs) on new renewals.",
    ),
    BS4_VEHICLE(
        label = "BS-IV (Registered 2017 – March 2020)",
        ruleNote = "Mandatory 6-month renewal interval for both private and commercial BS-IV vehicles.",
    ),
    PRE_BS4_LEGACY(
        label = "BS-I / BS-II / BS-III (Pre-2017 Legacy)",
        ruleNote = "Tightened to 3-month renewal cycle under Nov 2026 CMVR Sixteenth Amendment.",
    ),
    PURE_ELECTRIC_EV(
        label = "Pure Electric Vehicle (Zero Tailpipe EV)",
        ruleNote = "100% exempt from tailpipe PUC testing under CMVR 1989.",
    ),
}

private data class PucAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PucComplianceAuditBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    var normStandard by remember { mutableStateOf(EmissionNormStandard.BS6_VEHICLE) }
    var vehicleAgeYears by remember { mutableIntStateOf(3) }
    var isCommercialTransport by remember { mutableStateOf(false) }
    var daysUntilExpiry by remember { mutableIntStateOf(8) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                PucAuditCheckItem(
                    id = "puc_10d_window",
                    title = "Renew Within 10 Days Before Expiry to Keep Unspent Validity Days",
                    detail = "Testing ≤10 days early starts the new certificate from old expiry; late tests start from test date",
                    ready = true,
                ),
                PucAuditCheckItem(
                    id = "puc_vahan_qr",
                    title = "Test Only at Vahan-Linked Authorised PUC Centre with Live Exhaust Probe",
                    detail = "Verify digital QR & expiry date sync immediately on Parivahan PUC / mParivahan",
                    ready = true,
                ),
                PucAuditCheckItem(
                    id = "puc_rto_gate",
                    title = "Active PUC Verified Before Vahan RC Transfer, Address Change or Renewal",
                    detail = "Expired PUC status on Vahan blocks Form 25, Form 29/30, Form 33 & Form 35 filings",
                    ready = false,
                ),
            ),
        )
    }

    val eligibleValidityPeriod = when (normStandard) {
        EmissionNormStandard.PURE_ELECTRIC_EV -> "Exempt (Zero Emission)"
        EmissionNormStandard.PRE_BS4_LEGACY -> "3 Months"
        EmissionNormStandard.BS4_VEHICLE -> "6 Months"
        EmissionNormStandard.BS6_VEHICLE -> when {
            vehicleAgeYears <= 6 && !isCommercialTransport -> "3 Years (36 Months)"
            vehicleAgeYears <= 6 && isCommercialTransport -> "2 Years (24 Months)"
            vehicleAgeYears <= 10 -> "1 Year (12 Months)"
            else -> "6 Months"
        }
    }

    val inTenDayEarlyWindow = daysUntilExpiry in 1..10
    val isExpired = daysUntilExpiry <= 0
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
                    Icon(Icons.Rounded.Co2, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "2026 PUC Validity & Vahan Sync Audit",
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
                text = "$vehicleTitle • Nov 2026 CMVR Rule 115(7A) validity & ₹10,000 Sec 190(2) protection:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EmissionNormStandard.entries.forEach { standard ->
                    FilterChip(
                        selected = normStandard == standard,
                        onClick = { normStandard = standard },
                        label = { Text(standard.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 5, 8, 12).forEach { age ->
                    FilterChip(
                        selected = vehicleAgeYears == age,
                        onClick = { vehicleAgeYears = age },
                        label = { Text("$age Yrs Old") },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(-2, 5, 18, 45).forEach { days ->
                    FilterChip(
                        selected = daysUntilExpiry == days,
                        onClick = { daysUntilExpiry = days },
                        label = { Text(if (days <= 0) "Expired" else "Expires in ${days}d") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Commercial / Yellow-Board Transport Registration", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("BS-VI commercial vehicles ≤6 yrs get 2-yr PUC instead of 3-yr private validity", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = isCommercialTransport,
                    onCheckedChange = { isCommercialTransport = it },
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
                    PucMetricRow("Next Renewal PUC Validity Period", eligibleValidityPeriod, Gold)
                    PucMetricRow(
                        label = "Renewal Timing & Penalty Status",
                        value = when {
                            normStandard == EmissionNormStandard.PURE_ELECTRIC_EV -> "No PUC Needed (EV)"
                            isExpired -> "EXPIRED (Up to ₹10,000 Fine + 3-Mo DL Hold)"
                            inTenDayEarlyWindow -> "Optimal 10-Day Early Window (Zero Days Lost)"
                            else -> "Valid ($daysUntilExpiry Days Remaining)"
                        },
                        valueColor = if (isExpired && normStandard != EmissionNormStandard.PURE_ELECTRIC_EV) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = normStandard.ruleNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openParivahanPucPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Verify PUC Status & Centres on Parivahan PUC", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun PucMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanPucPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://puc.parivahan.gov.in/puc/views/PucCertificate.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan PUC portal", Toast.LENGTH_SHORT).show()
    }
}
