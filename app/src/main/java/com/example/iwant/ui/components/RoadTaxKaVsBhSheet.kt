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
import androidx.compose.material.icons.rounded.AccountBalance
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

private enum class TaxFuelType(
    val label: String,
    val kaCarTaxRate: Double,
    val bhRateAdjustment: Double,
) {
    PETROL_CNG("Petrol / CNG / Hybrid", 0.173, 0.0),
    DIESEL("Diesel Car / SUV", 0.185, 0.02),
    ELECTRIC_EV("Pure Electric Vehicle (EV)", 0.0, -0.02),
}

private enum class BhApplicantCategory(
    val label: String,
    val eligibleForBh: Boolean,
    val eligibilityNote: String,
) {
    MULTI_STATE_PRIVATE("Private Co. with Offices in 4+ States/UTs (Form 60)", true, "Requires Employer Working Certificate (Form 60) proving offices in ≥ 4 States/UTs."),
    GOVT_PSU_DEFENCE("Central/State Govt, Defence, PSU or Bank Employee", true, "Eligible via official service ID / employer certificate without 4-state office threshold."),
    SINGLE_STATE_KA_ONLY("Single-State / Freelancer / Local Business Only", false, "Not eligible for BH-series; register under Karnataka (KA) state series."),
}

private data class TaxAuditChecklistItem(
    val id: String,
    val title: String,
    val detail: String,
    val verified: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadTaxKaVsBhBottomSheet(
    vehicleTitle: String = "KA vs. BH Road Tax Audit (Bengaluru)",
    defaultExShowroomInr: Int = 1250000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var fuelType by remember { mutableStateOf(TaxFuelType.PETROL_CNG) }
    var bhCategory by remember { mutableStateOf(BhApplicantCategory.MULTI_STATE_PRIVATE) }
    var ownershipYearsPlanned by remember { mutableIntStateOf(6) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                TaxAuditChecklistItem(
                    id = "tax_form60_4states",
                    title = "Verify Form 60 / Employer Proof & 4-State Office Footprint (For BH)",
                    detail = "Ensure company has active establishments in at least 4 States/UTs before applying BH",
                    verified = true,
                ),
                TaxAuditChecklistItem(
                    id = "tax_exit_rule",
                    title = "Factor 12-Month Re-Registration Rule If BH Eligibility Ends",
                    detail = "If switching to a single-state job, RC must move to state registration within 12 months",
                    verified = true,
                ),
                TaxAuditChecklistItem(
                    id = "tax_ka_pro_rata",
                    title = "Track KA Lifetime Tax Pro-Rata Refund Option If Relocating Out of State",
                    detail = "Useful when staying in Karnataka long-term and avoiding BH eligibility change headaches",
                    verified = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(50000)

    val kaUpfrontLifetimeTaxInr = (exShowroomInr * fuelType.kaCarTaxRate).roundToInt()

    val bhBaseSlabRate = when {
        exShowroomInr <= 1000000 -> 0.08
        exShowroomInr <= 2000000 -> 0.10
        else -> 0.12
    }
    val effectiveBhRate = (bhBaseSlabRate + fuelType.bhRateAdjustment).coerceAtLeast(0.06)
    val bhTwoYearInstallmentInr = (exShowroomInr * effectiveBhRate).roundToInt()
    val bhCyclesForPlannedYears = ((ownershipYearsPlanned + 1) / 2).coerceAtLeast(1)
    val bhCumulativeOutlayInr = bhTwoYearInstallmentInr * bhCyclesForPlannedYears
    val kaProratedForPlannedYearsInr = ((kaUpfrontLifetimeTaxInr / 15.0) * ownershipYearsPlanned.coerceAtMost(15)).roundToInt()
    val plannedHorizonDiffInr = kaProratedForPlannedYearsInr - bhCumulativeOutlayInr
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
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = Gold)
                    Text(
                        text = "KA vs. BH Road Tax Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$verifiedCount / ${checklist.size} Verified",
                    color = if (verifiedCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Upfront KA tax vs. 2-year BH installments & eligibility check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = exShowroomInput,
                onValueChange = { exShowroomInput = it.filter(Char::isDigit).take(8) },
                label = { Text("Ex-Showroom Price (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TaxFuelType.entries.forEach { fuel ->
                    FilterChip(
                        selected = fuelType == fuel,
                        onClick = { fuelType = fuel },
                        label = { Text(fuel.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BhApplicantCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = bhCategory == cat,
                        onClick = { bhCategory = cat },
                        label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(4, 6, 8, 10).forEach { yrs ->
                    FilterChip(
                        selected = ownershipYearsPlanned == yrs,
                        onClick = { ownershipYearsPlanned = yrs },
                        label = { Text("$yrs Yrs Hold", style = MaterialTheme.typography.labelSmall) },
                    )
                }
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
                    TaxMetricRow("KA Upfront 15-Yr Lifetime Tax", "₹${inrFormat.format(kaUpfrontLifetimeTaxInr)}", Color.White)
                    TaxMetricRow(
                        label = "BH 2-Yr Slab (${String.format(Locale.US, "%.1f", effectiveBhRate * 100)}%) × $bhCyclesForPlannedYears Cycles ($ownershipYearsPlanned Yrs)",
                        value = "₹${inrFormat.format(bhCumulativeOutlayInr)} (₹${inrFormat.format(bhTwoYearInstallmentInr)}/2 yrs)",
                        valueColor = Gold,
                    )
                    TaxMetricRow(
                        label = "$ownershipYearsPlanned-Yr Tax Cash-Flow Spread vs. KA Pro-Rata",
                        value = when {
                            !bhCategory.eligibleForBh -> "BH Ineligible — Use KA Series"
                            plannedHorizonDiffInr >= 0 -> "BH Lower by ~₹${inrFormat.format(plannedHorizonDiffInr)}"
                            else -> "KA Lower by ~₹${inrFormat.format(-plannedHorizonDiffInr)} Over $ownershipYearsPlanned Yrs"
                        },
                        valueColor = if (bhCategory.eligibleForBh && plannedHorizonDiffInr >= 0) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = bhCategory.eligibilityNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareKaVsBhComparison(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        exShowroomFormatted = inrFormat.format(exShowroomInr),
                        kaUpfrontFormatted = inrFormat.format(kaUpfrontLifetimeTaxInr),
                        bhInstallmentFormatted = inrFormat.format(bhTwoYearInstallmentInr),
                        bhCumulativeFormatted = inrFormat.format(bhCumulativeOutlayInr),
                        years = ownershipYearsPlanned,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share KA vs. BH Tax Comparison", color = Gold, fontWeight = FontWeight.Bold)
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
private fun TaxMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareKaVsBhComparison(
    context: Context,
    vehicleTitle: String,
    exShowroomFormatted: String,
    kaUpfrontFormatted: String,
    bhInstallmentFormatted: String,
    bhCumulativeFormatted: String,
    years: Int,
) {
    val summary = """
        I WANT — Karnataka (KA) vs. BH-Series Road Tax Audit
        Vehicle: $vehicleTitle | Ex-Showroom: ₹$exShowroomFormatted
        Karnataka 15-Yr Upfront Tax: ₹$kaUpfrontFormatted
        BH-Series 2-Yr Installment: ₹$bhInstallmentFormatted (Est. ₹$bhCumulativeFormatted over $years yrs)
        Note: Confirm BH eligibility (Form 60 / 4+ states or Govt/PSU) & 12-month re-registration rule if status changes.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Tax Comparison via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
