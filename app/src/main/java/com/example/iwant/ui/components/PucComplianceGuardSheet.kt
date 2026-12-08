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
import java.text.NumberFormat
import java.util.Locale

private enum class EmissionVehicleProfile(
    val label: String,
    val validityMonths: Int,
    val estTestFeeInr: Int,
    val emissionRuleNote: String,
) {
    NEW_BS6_FIRST_YEAR(
        label = "New BS-VI Vehicle (< 1 Year from Registration)",
        validityMonths = 12,
        estTestFeeInr = 0,
        emissionRuleNote = "First-year OEM factory emission certificate remains valid for 12 months from date of first registration.",
    ),
    PETROL_CNG_LPG_REGULAR(
        label = "Petrol / CNG / LPG Car or Two-Wheeler (> 1 Yr Old)",
        validityMonths = 6,
        estTestFeeInr = 100,
        emissionRuleNote = "Requires 6-month CO / Hydrocarbon idle & high-RPM test at an authorized Vahan-linked PUC center.",
    ),
    DIESEL_VEHICLE_REGULAR(
        label = "Diesel Car / SUV (> 1 Yr Old — Smoke Density)",
        validityMonths = 6,
        estTestFeeInr = 150,
        emissionRuleNote = "Requires 6-month free-acceleration Hartridge Smoke Unit (HSU) test; warm up engine before testing.",
    ),
    PURE_ELECTRIC_EV(
        label = "Pure Battery Electric Vehicle (BEV — Zero Tailpipe)",
        validityMonths = 0,
        estTestFeeInr = 0,
        emissionRuleNote = "Pure EVs have zero tailpipe emissions and are exempt from PUCC under CMVR (hybrids still need PUC).",
    ),
}

private data class PucGuardCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PucComplianceGuardBottomSheet(
    vehicleTitle: String = "Bengaluru Commuter Vehicle (KA)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var profile by remember { mutableStateOf(EmissionVehicleProfile.PETROL_CNG_LPG_REGULAR) }
    var daysUntilPucExpiry by remember { mutableIntStateOf(14) }
    var vahanSmsSyncConfirmed by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                PucGuardCheckItem(
                    id = "puc_vahan_upload",
                    title = "Verify Live PUCC Upload on Parivahan Vahan & Receive Official SMS",
                    detail = "Handwritten or offline slips are invalid—ensure center uploads reading with plate photo",
                    ready = true,
                ),
                PucGuardCheckItem(
                    id = "puc_ins_sync",
                    title = "Renew PUC at Least 7 Days Before Motor Insurance Renewal Date",
                    detail = "IRDAI guidelines require valid PUCC at policy renewal; prevents portal checkout blocks",
                    ready = true,
                ),
                PucGuardCheckItem(
                    id = "puc_warmup",
                    title = "Warm Up Engine (10–15 Min Drive) & Clean Air Filter Before Emission Test",
                    detail = "Cold catalytic converters cause false high CO/HC or diesel smoke readings",
                    ready = false,
                ),
            ),
        )
    }

    val isExemptEv = profile == EmissionVehicleProfile.PURE_ELECTRIC_EV
    val pucExpired = !isExemptEv && daysUntilPucExpiry <= 0
    val statutoryFineExposureInr = if (pucExpired) 10000 else 0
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
                        text = "PUC Validity & CMVR Emission Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (!pucExpired && vahanSmsSyncConfirmed) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • 6/12-month PUC cycle, Vahan sync & MV Act Sec 190(2) ₹10,000 fine guard:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EmissionVehicleProfile.entries.forEach { option ->
                    FilterChip(
                        selected = profile == option,
                        onClick = { profile = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            if (!isExemptEv) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(-3, 5, 14, 45).forEach { days ->
                        FilterChip(
                            selected = daysUntilPucExpiry == days,
                            onClick = { daysUntilPucExpiry = days },
                            label = {
                                Text(
                                    text = if (days <= 0) "Expired ${-days}d" else "Valid ${days}d",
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
                    Text("Live PUCC Status Synced on Parivahan Vahan", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Required for seamless insurance renewal, Form 25/28/29/30/33/35 & mParivahan display", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vahanSmsSyncConfirmed,
                    onCheckedChange = { vahanSmsSyncConfirmed = it },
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
                    PucMetricRow(
                        label = "Statutory Validity Cycle & Test Fee",
                        value = if (isExemptEv) "Exempt (Pure BEV)" else "${profile.validityMonths} Months (Est. ₹${profile.estTestFeeInr})",
                        valueColor = Gold,
                    )
                    PucMetricRow(
                        label = "MV Act Sec 190(2) Penalty Exposure",
                        value = if (pucExpired) "₹${inrFormat.format(statutoryFineExposureInr)} + 3-Mo DL Suspension Risk" else "₹0 (Compliant)",
                        valueColor = if (pucExpired) Color(0xFFEF5350) else Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = profile.emissionRuleNote,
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
                Text("Verify / Download PUCC on Parivahan Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://puc.parivahan.gov.in/puc/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan PUC portal", Toast.LENGTH_SHORT).show()
    }
}
