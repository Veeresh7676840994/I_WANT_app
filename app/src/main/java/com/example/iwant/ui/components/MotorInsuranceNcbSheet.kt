package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.rounded.Security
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

private enum class InsuranceCoverageScope(
    val label: String,
    val coverageGuidance: String,
) {
    COMPREHENSIVE_OD_PLUS_TP(
        label = "Comprehensive (Own Damage + Third-Party)",
        coverageGuidance = "Covers third-party liability plus own-vehicle collision, fire, theft, storm & waterlogging damage subject to policy terms and add-ons.",
    ),
    STANDALONE_OD_RENEWAL(
        label = "Standalone Own Damage (OD) Renewal",
        coverageGuidance = "Renews own-damage cover & NCB slab for vehicles carrying a multi-year Third-Party policy; verify active TP policy dates & Vahan sync.",
    ),
    THIRD_PARTY_ONLY(
        label = "Third-Party (TP) Liability Only",
        coverageGuidance = "Satisfies statutory MV Act Sec 146 third-party requirement, but leaves accidental damage, theft & monsoon repair costs completely self-funded.",
    ),
}

private data class InsuranceCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotorInsuranceNcbBottomSheet(
    vehicleTitle: String = "Motor Insurance, IDV & NCB Guard (BLR)",
    defaultExShowroomInr: Int = 980000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var coverageScope by remember { mutableStateOf(InsuranceCoverageScope.COMPREHENSIVE_OD_PLUS_TP) }
    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var vehicleAgeYears by remember { mutableIntStateOf(2) }
    var currentNcbPct by remember { mutableIntStateOf(25) }
    var zeroDepAndRsaSelected by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                InsuranceCheckItem(
                    id = "ins_idv_ncb_match",
                    title = "Verify Insured Declared Value (IDV) & Previous Policy NCB Slab",
                    detail = "Too-low IDV cuts theft/total-loss payout; confirm NCB carries forward accurately",
                    ready = true,
                ),
                InsuranceCheckItem(
                    id = "ins_puc_vahan_sync",
                    title = "Keep Active Vahan PUCC & Accurate Vehicle / Hypothecation Details",
                    detail = "Expired PUCC or mismatched RC/financier details can delay renewal or claims",
                    ready = true,
                ),
                InsuranceCheckItem(
                    id = "ins_addons_claim_mode",
                    title = "Compare Cashless Network Garages & Needed Add-Ons Before Expiry",
                    detail = "Evaluate Zero-Dep, Engine/Hydro Protect & RSA against vehicle age and Bengaluru commute",
                    ready = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(30000)
    val standardIdvDepreciationFactor = when {
        vehicleAgeYears <= 0 -> 0.95
        vehicleAgeYears == 1 -> 0.85
        vehicleAgeYears == 2 -> 0.80
        vehicleAgeYears == 3 -> 0.70
        vehicleAgeYears == 4 -> 0.60
        else -> 0.50
    }
    val benchmarkIdvInr = (exShowroomInr * standardIdvDepreciationFactor).roundToInt()

    // Indicative OD base + add-on estimate before NCB discount (for OD/Comprehensive modes)
    val indicativeBaseOdInr = if (coverageScope == InsuranceCoverageScope.THIRD_PARTY_ONLY) {
        0
    } else {
        val rawOd = (benchmarkIdvInr * 0.024).roundToInt()
        val addonLoad = if (zeroDepAndRsaSelected) (benchmarkIdvInr * 0.008).roundToInt() else 0
        rawOd + addonLoad
    }
    val estNcbDiscountInr = (indicativeBaseOdInr * (currentNcbPct / 100.0)).roundToInt()
    val estNetOdAfterNcbInr = (indicativeBaseOdInr - estNcbDiscountInr).coerceAtLeast(0)
    val nextNcbSlabPct = when {
        currentNcbPct < 20 -> 20
        currentNcbPct < 25 -> 25
        currentNcbPct < 35 -> 35
        currentNcbPct < 45 -> 45
        else -> 50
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
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "Insurance, IDV & NCB Guard",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$currentNcbPct% NCB",
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Benchmark IDV, NCB discount & renewal readiness ($readyCount/${checklist.size} ready):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                InsuranceCoverageScope.entries.forEach { scope ->
                    FilterChip(
                        selected = coverageScope == scope,
                        onClick = { coverageScope = scope },
                        label = { Text(scope.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = exShowroomInput,
                    onValueChange = { exShowroomInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Ex-Showroom (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                listOf(1, 2, 3, 5).forEach { age ->
                    FilterChip(
                        selected = vehicleAgeYears == age,
                        onClick = { vehicleAgeYears = age },
                        label = { Text("${age}y", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("NCB:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                listOf(0, 20, 25, 35, 50).forEach { ncb ->
                    FilterChip(
                        selected = currentNcbPct == ncb,
                        onClick = { currentNcbPct = ncb },
                        label = { Text("$ncb%", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Include Zero-Dep + RSA Add-On Estimate", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Benchmarks depreciation waiver & roadside recovery add-ons on OD cover", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = zeroDepAndRsaSelected,
                    onCheckedChange = { zeroDepAndRsaSelected = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 155.dp),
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
                    InsuranceMetricRow(
                        label = "Benchmark IDV ($vehicleAgeYears Yr)",
                        value = "~₹${inrFormat.format(benchmarkIdvInr)}",
                        valueColor = Gold,
                    )
                    InsuranceMetricRow(
                        label = "Est. OD Outlay (After $currentNcbPct% NCB)",
                        value = if (coverageScope == InsuranceCoverageScope.THIRD_PARTY_ONLY) {
                            "TP Only — Next NCB Target: $nextNcbSlabPct%"
                        } else {
                            "~₹${inrFormat.format(estNetOdAfterNcbInr)} (Save ~₹${inrFormat.format(estNcbDiscountInr)} • Next: $nextNcbSlabPct%)"
                        },
                        valueColor = Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = coverageScope.coverageGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareInsuranceSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        idvFormatted = inrFormat.format(benchmarkIdvInr),
                        ncbPct = currentNcbPct,
                        netOdFormatted = inrFormat.format(estNetOdAfterNcbInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share IDV & NCB Audit", color = Gold, fontWeight = FontWeight.Bold)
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
private fun InsuranceMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareInsuranceSummary(
    context: Context,
    vehicleTitle: String,
    idvFormatted: String,
    ncbPct: Int,
    netOdFormatted: String,
) {
    val summary = """
        I WANT — Motor Insurance, IDV & NCB Audit
        Vehicle: $vehicleTitle | Benchmark IDV: ~₹$idvFormatted | Current NCB: $ncbPct%
        Indicative OD Outlay After NCB: ~₹$netOdFormatted
        Checklist: Verify IDV & NCB carry-forward, keep active Vahan PUCC & renew before expiry to protect NCB and statutory TP cover.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Insurance Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
