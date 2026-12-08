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

private enum class PolicyAgeDepreciationSlab(
    val label: String,
    val standardImtDepreciation: Double,
) {
    UP_TO_6_MOS("≤ 6 Months Old (5% Depreciation)", 0.05),
    SIX_TO_12_MOS("6–12 Months Old (15% Depreciation)", 0.15),
    ONE_TO_2_YRS("1–2 Years Old (20% Depreciation)", 0.20),
    TWO_TO_3_YRS("2–3 Years Old (30% Depreciation)", 0.30),
    THREE_TO_4_YRS("3–4 Years Old (40% Depreciation)", 0.40),
    FOUR_TO_5_YRS("4–5 Years Old (50% Depreciation)", 0.50),
}

private data class InsuranceAddonItem(
    val id: String,
    val title: String,
    val detail: String,
    val estAddonCostInr: Int,
    val selected: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsuranceIdvNcbAuditBottomSheet(
    vehicleTitle: String = "Motor Insurance & IDV Audit (BLR)",
    defaultExShowroomInr: Int = 1150000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var ageSlab by remember { mutableStateOf(PolicyAgeDepreciationSlab.ONE_TO_2_YRS) }
    var ncbPercent by remember { mutableIntStateOf(20) }
    var pucValidForRenewal by remember { mutableStateOf(true) }

    var addons by remember {
        mutableStateOf(
            listOf(
                InsuranceAddonItem(
                    id = "ins_zero_dep",
                    title = "Zero Depreciation (Bumper-to-Bumper) Cover",
                    detail = "Eliminates plastic/rubber/fiber part depreciation deductions on OD claims",
                    estAddonCostInr = 3800,
                    selected = true,
                ),
                InsuranceAddonItem(
                    id = "ins_engine_protect",
                    title = "Engine & Gearbox Hydrostatic Protect Add-On",
                    detail = "Crucial for Bengaluru waterlogging & underpass flood exposure",
                    estAddonCostInr = 2100,
                    selected = true,
                ),
                InsuranceAddonItem(
                    id = "ins_consumables",
                    title = "Consumables Cover (Oil, Coolant, Nuts, Bolts, Clips)",
                    detail = "Covers shop fluids & fasteners often excluded from standard OD repair",
                    estAddonCostInr = 1250,
                    selected = false,
                ),
                InsuranceAddonItem(
                    id = "ins_rti",
                    title = "Return to Invoice (RTI) Cover",
                    detail = "Bridges gap to invoice + road tax/registration on Total Loss or Theft",
                    estAddonCostInr = 2400,
                    selected = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(30000)
    val benchmarkIdvInr = (exShowroomInr * (1.0 - ageSlab.standardImtDepreciation)).roundToInt()

    val baseOdBeforeNcbInr = (benchmarkIdvInr * 0.021).roundToInt()
    val ncbSavingsInr = (baseOdBeforeNcbInr * (ncbPercent / 100.0)).roundToInt()
    val netOdAfterNcbInr = (baseOdBeforeNcbInr - ncbSavingsInr).coerceAtLeast(500)
    val selectedAddonsTotalInr = addons.filter { it.selected }.sumOf { it.estAddonCostInr }
    val estOdPlusAddonsInr = netOdAfterNcbInr + selectedAddonsTotalInr
    val activeAddonsCount = addons.count { it.selected }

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
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = Gold)
                    Text(
                        text = "Insurance IDV, Add-Ons & NCB Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$ncbPercent% NCB",
                    color = if (ncbPercent >= 20) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Benchmark IDV, NCB discount & Bengaluru add-ons ($activeAddonsCount active):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = exShowroomInput,
                onValueChange = { exShowroomInput = it.filter(Char::isDigit).take(8) },
                label = { Text("Vehicle Ex-Showroom Value (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PolicyAgeDepreciationSlab.entries.forEach { slab ->
                    FilterChip(
                        selected = ageSlab == slab,
                        onClick = { ageSlab = slab },
                        label = { Text(slab.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("NCB:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                listOf(0, 20, 25, 35, 50).forEach { slabPct ->
                    FilterChip(
                        selected = ncbPercent == slabPct,
                        onClick = { ncbPercent = slabPct },
                        label = { Text("$slabPct%", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Valid Vahan-Synced PUCC Ready for Renewal", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Prevents insurer checkout blocks & confirms 90-day NCB retention if renewing late", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = pucValidForRenewal,
                    onCheckedChange = { pucValidForRenewal = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 175.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(addons, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.selected) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.selected,
                                onCheckedChange = { checked ->
                                    addons = addons.map {
                                        if (it.id == item.id) it.copy(selected = checked) else it
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = "+₹${inrFormat.format(item.estAddonCostInr)}",
                                color = if (item.selected) Gold else Color.Gray,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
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
                    InsuranceAuditRow(
                        label = "Benchmark IDV (Max Total-Loss Payout Ceiling)",
                        value = "₹${inrFormat.format(benchmarkIdvInr)}",
                        valueColor = Gold,
                    )
                    InsuranceAuditRow(
                        label = "NCB Discount Saved ($ncbPercent% on Base OD)",
                        value = "-₹${inrFormat.format(ncbSavingsInr)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    InsuranceAuditRow(
                        label = "Est. OD + Selected Add-Ons (Excl. TP & GST)",
                        value = "₹${inrFormat.format(estOdPlusAddonsInr)}",
                        valueColor = Color.White,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (pucValidForRenewal) {
                            "Renewal Tip: Lock your target IDV & NCB certificate before comparing quotes; NCB can be retained up to 90 days after policy expiry."
                        } else {
                            "Action Required: Renew PUCC first so Vahan status is active before binding your motor insurance renewal."
                        },
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareInsuranceAuditBrief(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        idvFormatted = inrFormat.format(benchmarkIdvInr),
                        ncbPercent = ncbPercent,
                        addonsList = addons.filter { it.selected }.joinToString(", ") { it.title.substringBefore(" (") },
                        estTotalFormatted = inrFormat.format(estOdPlusAddonsInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share IDV, Add-On & NCB Renewal Brief", color = Gold, fontWeight = FontWeight.Bold)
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
private fun InsuranceAuditRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareInsuranceAuditBrief(
    context: Context,
    vehicleTitle: String,
    idvFormatted: String,
    ncbPercent: Int,
    addonsList: String,
    estTotalFormatted: String,
) {
    val brief = """
        I WANT — Motor Insurance Renewal Benchmark
        Vehicle: $vehicleTitle | Target IDV: ₹$idvFormatted | NCB: $ncbPercent%
        Requested Add-Ons: ${addonsList.ifBlank { "Standard OD only" }}
        Est. OD + Add-Ons (Excl. TP & GST): ₹$estTotalFormatted
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, brief)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Insurance Brief via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
