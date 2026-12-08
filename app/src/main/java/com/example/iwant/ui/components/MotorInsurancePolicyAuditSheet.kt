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
import androidx.compose.material.icons.rounded.HealthAndSafety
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

private enum class InsuranceVehicleAgeSlab(
    val label: String,
    val tariffIdvDepreciationPct: Int,
    val rtiEligible: Boolean,
) {
    BRAND_NEW_UNDER_6M("Brand New (< 6 Months — 5% Tariff Dep.)", 5, true),
    ONE_TO_TWO_YRS("1 to 2 Years Old (20% Tariff Dep.)", 20, true),
    TWO_TO_THREE_YRS("2 to 3 Years Old (30% Tariff Dep.)", 30, true),
    THREE_TO_FOUR_YRS("3 to 4 Years Old (40% Tariff Dep.)", 40, false),
    FOUR_TO_FIVE_YRS("4 to 5 Years Old (50% Tariff Dep.)", 50, false),
}

private data class PolicyAddonAuditItem(
    val id: String,
    val title: String,
    val detail: String,
    val estAnnualCostInr: Int,
    val bengaluruEssential: Boolean,
    val selected: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotorInsurancePolicyAuditBottomSheet(
    vehicleTitle: String = "Motor Policy Renewal / Purchase (BLR)",
    defaultExShowroomInr: Int = 1250000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var ageSlab by remember { mutableStateOf(InsuranceVehicleAgeSlab.ONE_TO_TWO_YRS) }
    var currentNcbPct by remember { mutableIntStateOf(25) }
    var daysUntilPolicyExpiry by remember { mutableIntStateOf(12) }

    var addons by remember {
        mutableStateOf(
            listOf(
                PolicyAddonAuditItem(
                    id = "ins_zero_dep",
                    title = "Zero Depreciation (Bumper-to-Bumper Cover)",
                    detail = "Eliminates 30%–50% depreciation cuts on fibre, glass, rubber & metal parts",
                    estAnnualCostInr = 3800,
                    bengaluruEssential = true,
                    selected = true,
                ),
                PolicyAddonAuditItem(
                    id = "ins_engine_protect",
                    title = "Engine & Gearbox Hydrostatic Lock Protect",
                    detail = "Critical for Bengaluru monsoon waterlogging; covers con-rod & gearbox water ingress",
                    estAnnualCostInr = 2100,
                    bengaluruEssential = true,
                    selected = true,
                ),
                PolicyAddonAuditItem(
                    id = "ins_rti",
                    title = "Return to Invoice (RTI — Cars ≤ 3 Years Old)",
                    detail = "Bridges gap between depreciated IDV & current on-road invoice on Total Loss / Theft",
                    estAnnualCostInr = 2400,
                    bengaluruEssential = true,
                    selected = true,
                ),
                PolicyAddonAuditItem(
                    id = "ins_consumables_ncb",
                    title = "Consumables + NCB Protect + Key/Tyre Cover",
                    detail = "Covers engine oil, coolant, nuts/bolts & preserves up to 50% NCB after 1 OD claim",
                    estAnnualCostInr = 2250,
                    bengaluruEssential = false,
                    selected = true,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(50000)
    val fairTariffIdvInr = (exShowroomInr * ((100 - ageSlab.tariffIdvDepreciationPct) / 100.0)).roundToInt()

    val baseOdBeforeNcbInr = (fairTariffIdvInr * 0.022).roundToInt()
    val netOdAfterNcbInr = (baseOdBeforeNcbInr * ((100 - currentNcbPct) / 100.0)).roundToInt()
    val mandatoryThirdPartyInr = 3416
    val selectedAddonsTotalInr = addons.filter { it.selected && (it.id != "ins_rti" || ageSlab.rtiEligible) }
        .sumOf { it.estAnnualCostInr }
    val estimatedTotalRenewalInclGstInr = ((netOdAfterNcbInr + mandatoryThirdPartyInr + selectedAddonsTotalInr) * 1.18).roundToInt()

    val policyExpired = daysUntilPolicyExpiry <= 0
    val ncbAtRiskOfLapse = daysUntilPolicyExpiry < -90
    val selectedCount = addons.count { it.selected }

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
                    Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = Gold)
                    Text(
                        text = "Motor Insurance IDV & Add-On Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$selectedCount Add-Ons",
                    color = Color(0xFF66BB6A),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Fair tariff IDV, monsoon add-ons & 90-day NCB grace clock:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = exShowroomInput,
                onValueChange = { exShowroomInput = it.filter(Char::isDigit).take(8) },
                label = { Text("Current Ex-Showroom Price (₹)") },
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
                InsuranceVehicleAgeSlab.entries.forEach { slab ->
                    FilterChip(
                        selected = ageSlab == slab,
                        onClick = { ageSlab = slab },
                        label = { Text(slab.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 20, 25, 35, 45, 50).forEach { ncb ->
                    FilterChip(
                        selected = currentNcbPct == ncb,
                        onClick = { currentNcbPct = ncb },
                        label = { Text("$ncb% NCB", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(-95, -5, 12, 30).forEach { days ->
                    FilterChip(
                        selected = daysUntilPolicyExpiry == days,
                        onClick = { daysUntilPolicyExpiry = days },
                        label = {
                            Text(
                                text = when {
                                    days <= -90 -> "Expired >90d"
                                    days <= 0 -> "Expired ${-days}d"
                                    else -> "Due in ${days}d"
                                },
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 185.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(addons, key = { it.id }) { addon ->
                    val rtiDisabledByAge = addon.id == "ins_rti" && !ageSlab.rtiEligible
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            when {
                                rtiDisabledByAge -> Color.White.copy(alpha = 0.05f)
                                addon.selected -> Color(0xFF66BB6A).copy(alpha = 0.6f)
                                else -> Color.White.copy(alpha = 0.08f)
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = addon.selected && !rtiDisabledByAge,
                                enabled = !rtiDisabledByAge,
                                onCheckedChange = { checked ->
                                    addons = addons.map { if (it.id == addon.id) it.copy(selected = checked) else it }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (rtiDisabledByAge) "${addon.title} (Ineligible >3 Yrs)" else addon.title,
                                    color = if (rtiDisabledByAge) Color.Gray else Color.White,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(addon.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = "+₹${inrFormat.format(addon.estAnnualCostInr)}",
                                color = if (addon.selected && !rtiDisabledByAge) Gold else Color.Gray,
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
                    InsuranceMetricRow("Tariff Fair Market IDV (${100 - ageSlab.tariffIdvDepreciationPct}%)", "₹${inrFormat.format(fairTariffIdvInr)}", Gold)
                    InsuranceMetricRow("Est. Renewal Premium (Incl. TP, Add-Ons & 18% GST)", "₹${inrFormat.format(estimatedTotalRenewalInclGstInr)}", Color.White)
                    InsuranceMetricRow(
                        label = "Renewal Continuity & NCB Status",
                        value = when {
                            ncbAtRiskOfLapse -> "NCB RESET TO 0% (>90 Days Expired)"
                            policyExpired -> "Break-In Video Inspection Needed (NCB Safe)"
                            else -> "Active Continuity ($currentNcbPct% NCB Preserved)"
                        },
                        valueColor = when {
                            ncbAtRiskOfLapse -> Color(0xFFEF5350)
                            policyExpired -> Color(0xFFFFB74D)
                            else -> Color(0xFF66BB6A)
                        },
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "Tip: Renew before expiry to skip video break-in inspection and keep Zero-Dep/RTI continuity without underwriting cuts.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareInsuranceQuoteSpec(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        idvFormatted = inrFormat.format(fairTariffIdvInr),
                        ncbPct = currentNcbPct,
                        estPremiumFormatted = inrFormat.format(estimatedTotalRenewalInclGstInr),
                        selectedAddons = addons.filter { it.selected && (it.id != "ins_rti" || ageSlab.rtiEligible) }
                            .joinToString(", ") { it.title.substringBefore(" (") },
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Exact IDV & Add-On Quote Brief", color = Gold, fontWeight = FontWeight.Bold)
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

private fun shareInsuranceQuoteSpec(
    context: Context,
    vehicleTitle: String,
    idvFormatted: String,
    ncbPct: Int,
    estPremiumFormatted: String,
    selectedAddons: String,
) {
    val brief = """
        I WANT — Motor Insurance Quote Specification
        Vehicle: $vehicleTitle
        Target Insured Declared Value (IDV): ₹$idvFormatted
        Verified No Claim Bonus (NCB): $ncbPct%
        Required Add-Ons: ${selectedAddons.ifBlank { "Comprehensive OD + TP" }}
        Target Benchmark Premium (Incl. GST): ₹$estPremiumFormatted
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, brief)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Insurance Spec via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
