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

private enum class NcbSlabTier(
    val label: String,
    val discountPercent: Int,
    val claimImpactNote: String,
) {
    ZERO_PERCENT("0% NCB (New / Recent Claim)", 0, "A new Own-Damage claim drops active NCB to 0% at renewal."),
    TWENTY_PERCENT("20% NCB (1 Claim-Free Yr)", 20, "An OD claim resets NCB to 0%; compare small repair cost vs. lost discount."),
    TWENTY_FIVE_PERCENT("25% NCB (2 Claim-Free Yrs)", 25, "Protecting a 25% NCB avoids losing two years of bonus progression."),
    THIRTY_FIVE_PERCENT("35% NCB (3 Claim-Free Yrs)", 35, "Small repairs near the compulsory deductible usually pay off out-of-pocket."),
    FORTY_FIVE_PERCENT("45% NCB (4 Claim-Free Yrs)", 45, "High OD discount—avoid claiming minor dents unless repair exceeds bonus value."),
    FIFTY_PERCENT("50% NCB (5+ Claim-Free Yrs)", 50, "Maximum 50% NCB cap—guard carefully against minor claims & keep NCB certificate on sale."),
}

private enum class AddOnCoverTier(
    val label: String,
    val addOnGuidance: String,
) {
    ZERO_DEP_AND_RTI(
        label = "Zero Depreciation + Return to Invoice (RTI)",
        addOnGuidance = "Zero Dep removes part-depreciation deductions on covered OD claims; RTI (typically available up to ~3 yrs old) bridges total-loss/theft payouts toward invoice value.",
    ),
    ZERO_DEP_ONLY(
        label = "Zero Depreciation + Engine / Consumables",
        addOnGuidance = "Protects rubber, plastic, fibre, glass & metal parts without depreciation cuts; useful in Bengaluru monsoon waterlogging & bumper traffic.",
    ),
    STANDARD_OD_ONLY(
        label = "Standard Own-Damage (No Add-Ons)",
        addOnGuidance = "Older vehicles apply age-based depreciation on replaced parts; verify IDV matches current market value and keep TP + PA active.",
    ),
}

private data class FourLayerInsuranceCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotorInsuranceIdvNcbBottomSheet(
    vehicleTitle: String = "Motor Insurance IDV & NCB Guard (BLR)",
    defaultExShowroomInr: Int = 950000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var vehicleAgeYears by remember { mutableIntStateOf(2) }
    var ncbTier by remember { mutableStateOf(NcbSlabTier.TWENTY_FIVE_PERCENT) }
    var addOnTier by remember { mutableStateOf(AddOnCoverTier.ZERO_DEP_AND_RTI) }
    var estimatedRepairCostInput by remember { mutableStateOf("6500") }
    var fourLayerAndPuccVerified by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                FourLayerInsuranceCheckItem(
                    id = "ins_idv_match_depreciation",
                    title = "Verify IDV Against Age Slab & Confirm Zero Depreciation / RTI Eligibility",
                    detail = "Too-low IDV shrinks theft/total-loss settlement; confirm four-layer CIS & option form details",
                    verified = true,
                ),
                FourLayerInsuranceCheckItem(
                    id = "ins_ncb_claim_breakeven",
                    title = "Compare Minor Repair Cost Against NCB Loss Before Filing an OD Claim",
                    detail = "Compulsory deductible (₹1,000 ≤1500cc / ₹2,000 >1500cc) + NCB reset can outweigh small claims",
                    verified = true,
                ),
                FourLayerInsuranceCheckItem(
                    id = "ins_puc_hypothecation_sync",
                    title = "Keep Active Vahan PUCC, Correct Hypothecation/Nominee & Timely Renewal",
                    detail = "Prevents renewal holds, claim delays & lapses in mandatory Third-Party / PA cover",
                    verified = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(30000)
    val repairCostInr = (estimatedRepairCostInput.toIntOrNull() ?: 6500).coerceAtLeast(0)

    val standardIdvFactor = when (vehicleAgeYears) {
        0, 1 -> 0.85
        2 -> 0.80
        3 -> 0.70
        4 -> 0.60
        5 -> 0.50
        6 -> 0.45
        else -> 0.35
    }
    val recommendedIdvInr = (exShowroomInr * standardIdvFactor).roundToInt()
    val baseOdPremiumInr = (recommendedIdvInr * 0.028).roundToInt().coerceAtLeast(1800)
    val ncbDiscountSavedInr = (baseOdPremiumInr * (ncbTier.discountPercent / 100.0)).roundToInt()

    val compulsoryDeductibleInr = 2000
    val insurerOdPayoutIfClaimedInr = if (addOnTier == AddOnCoverTier.STANDARD_OD_ONLY) {
        ((repairCostInr - compulsoryDeductibleInr) * 0.80).roundToInt().coerceAtLeast(0)
    } else {
        (repairCostInr - compulsoryDeductibleInr).coerceAtLeast(0)
    }
    val claimWorthFiling = insurerOdPayoutIfClaimedInr > ncbDiscountSavedInr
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
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF66BB6A))
                    Text(
                        text = "Insurance IDV & NCB Auditor",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "${ncbTier.discountPercent}% NCB",
                    color = if (ncbTier.discountPercent >= 25) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Target IDV, NCB claim break-even & four-layer coverage audit:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1, 2, 3, 5, 7).forEach { age ->
                    FilterChip(
                        selected = vehicleAgeYears == age,
                        onClick = { vehicleAgeYears = age },
                        label = { Text("${age}y", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                NcbSlabTier.entries.forEach { tier ->
                    FilterChip(
                        selected = ncbTier == tier,
                        onClick = { ncbTier = tier },
                        label = { Text("${tier.discountPercent}%", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                AddOnCoverTier.entries.forEach { addon ->
                    FilterChip(
                        selected = addOnTier == addon,
                        onClick = { addOnTier = addon },
                        label = { Text(addon.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = exShowroomInput,
                    onValueChange = { exShowroomInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Ex-Showroom (₹)") },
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
                    value = estimatedRepairCostInput,
                    onValueChange = { estimatedRepairCostInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Est. Damage (₹)") },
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
                    Text("TP + PA Mandatory Cover Active & Vahan PUCC Linked", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Review four-layer policy schedule & Customer Information Sheet (CIS) at renewal", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = fourLayerAndPuccVerified,
                    onCheckedChange = { fourLayerAndPuccVerified = it },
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
                    InsuranceMetricRow(
                        label = "Recommended IDV ($vehicleAgeYears Yr) & NCB Saved",
                        value = "~₹${inrFormat.format(recommendedIdvInr)} IDV • ~₹${inrFormat.format(ncbDiscountSavedInr)} NCB Saved",
                        valueColor = Gold,
                    )
                    InsuranceMetricRow(
                        label = "Claim vs. NCB Break-Even (₹${inrFormat.format(repairCostInr)} Repair)",
                        value = if (claimWorthFiling) {
                            "Net OD Payout ~₹${inrFormat.format(insurerOdPayoutIfClaimedInr)} > NCB Loss"
                        } else {
                            "Pay Cash (~₹${inrFormat.format(repairCostInr)}) to Keep ${ncbTier.discountPercent}% NCB ($verifiedCount/${checklist.size})"
                        },
                        valueColor = if (!claimWorthFiling && fourLayerAndPuccVerified) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${addOnTier.addOnGuidance} ${ncbTier.claimImpactNote}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareInsuranceAuditSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        idvFormatted = inrFormat.format(recommendedIdvInr),
                        ncbPercent = ncbTier.discountPercent,
                        ncbSavedFormatted = inrFormat.format(ncbDiscountSavedInr),
                        claimRecommendation = if (claimWorthFiling) "Claim via OD" else "Pay Out-of-Pocket to Protect NCB",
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

private fun shareInsuranceAuditSummary(
    context: Context,
    vehicleTitle: String,
    idvFormatted: String,
    ncbPercent: Int,
    ncbSavedFormatted: String,
    claimRecommendation: String,
) {
    val summary = """
        I WANT — Motor Insurance IDV, NCB & Coverage Audit
        Vehicle: $vehicleTitle | Recommended IDV: ~₹$idvFormatted
        Active NCB: $ncbPercent% (~₹$ncbSavedFormatted OD Savings) | Action: $claimRecommendation
        Checklist: Verify IDV & four-layer policy schedule, weigh small repair cost against NCB reset & keep TP/PA/PUCC active.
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
