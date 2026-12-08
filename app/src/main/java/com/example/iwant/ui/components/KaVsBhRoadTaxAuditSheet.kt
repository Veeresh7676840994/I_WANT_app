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

private enum class AuditTaxVehicleCategory(
    val label: String,
    val defaultExShowroomInr: String,
) {
    TWO_WHEELER("Two-Wheeler (Bike / Scooter)", "115000"),
    PRIVATE_CAR_LMV("Private Car / SUV (LMV)", "1150000"),
}

private enum class AuditTaxFuelPowertrain(
    val label: String,
    val bhRateAdjustmentPct: Double,
    val fuelTaxNote: String,
) {
    PETROL_CNG(
        label = "Petrol / CNG",
        bhRateAdjustmentPct = 0.0,
        fuelTaxNote = "Standard BH slab (8% under ₹10L, 10% for ₹10L–₹20L, 12% above ₹20L on invoice price excl. GST).",
    ),
    DIESEL(
        label = "Diesel (+2% BH)",
        bhRateAdjustmentPct = 0.02,
        fuelTaxNote = "Diesel vehicles attract +2% surcharge on BH series slabs (10% / 12% / 14% across invoice tiers).",
    ),
    PURE_ELECTRIC_EV(
        label = "Pure EV (-2% BH / KA EV Slab)",
        bhRateAdjustmentPct = -0.02,
        fuelTaxNote = "Pure EVs receive a 2% concession on BH slabs; in Karnataka, EVs up to ₹25L enjoy lifetime tax exemption while EVs above ₹25L attract 10% tax + cess.",
    ),
}

private data class KaVsBhTaxAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaVsBhRoadTaxAuditBottomSheet(
    vehicleTitle: String = "KA vs. BH Road Tax & Eligibility Audit",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleCategory by remember { mutableStateOf(AuditTaxVehicleCategory.PRIVATE_CAR_LMV) }
    var fuelPowertrain by remember { mutableStateOf(AuditTaxFuelPowertrain.PETROL_CNG) }
    var exShowroomInput by remember { mutableStateOf(vehicleCategory.defaultExShowroomInr) }
    var expectedHoldingYears by remember { mutableIntStateOf(6) }
    var bhSeriesEligible by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                KaVsBhTaxAuditCheckItem(
                    id = "tax_bh_form60_eligibility",
                    title = "Verify BH Eligibility: Govt / PSU ID OR Private Form 60 (4+ States/UT Offices)",
                    detail = "Private-sector applicants must submit employer-signed Form 60 + official employee ID card",
                    ready = true,
                ),
                KaVsBhTaxAuditCheckItem(
                    id = "tax_invoice_base_vs_gst",
                    title = "Cross-Check Tax Calculation Base (Ex-Showroom vs. Invoice Excl. GST for BH)",
                    detail = "BH tax is computed on invoice price excluding GST in 2-year cycles; KA tax uses ex-showroom + cess",
                    ready = true,
                ),
                KaVsBhTaxAuditCheckItem(
                    id = "tax_bh_2yr_renewal_resale",
                    title = "Track Every 2-Year BH Tax Renewal & Buyer Eligibility Before Resale",
                    detail = "If selling a BH-series vehicle to a non-BH-eligible buyer, regular state tax rules apply on transfer",
                    ready = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: 1150000).coerceAtLeast(35000)

    // Karnataka Lifetime Tax + Cess Benchmark (15-Year Upfront)
    val kaLifetimeTaxInr = when {
        fuelPowertrain == AuditTaxFuelPowertrain.PURE_ELECTRIC_EV -> {
            if (exShowroomInr <= 2500000) 0 else (exShowroomInr * 0.111).roundToInt()
        }
        vehicleCategory == AuditTaxVehicleCategory.TWO_WHEELER -> {
            val rate = when {
                exShowroomInr <= 50000 -> 0.111
                exShowroomInr <= 100000 -> 0.133
                else -> 0.199
            }
            (exShowroomInr * rate).roundToInt()
        }
        else -> {
            val rate = when {
                exShowroomInr <= 500000 -> 0.144
                exShowroomInr <= 1000000 -> 0.155
                exShowroomInr <= 2000000 -> 0.188
                else -> 0.200
            }
            (exShowroomInr * rate).roundToInt()
        }
    }

    // BH Series 2-Year Installment Benchmark (on approx. pre-GST base ~78% of ex-showroom)
    val approxPreGstBaseInr = (exShowroomInr * 0.78).roundToInt()
    val baseBhSlabPct = when {
        approxPreGstBaseInr < 1000000 -> 0.08
        approxPreGstBaseInr <= 2000000 -> 0.10
        else -> 0.12
    }
    val effectiveBhPct = (baseBhSlabPct + fuelPowertrain.bhRateAdjustmentPct).coerceAtLeast(0.06)
    val bhTwoYearInstallmentInr = ((approxPreGstBaseInr * effectiveBhPct * 1.25) * (2.0 / 15.0)).roundToInt()
    val bhInstallmentsCount = ((expectedHoldingYears + 1) / 2).coerceAtLeast(1)
    val bhCumulativeOutlayInr = bhTwoYearInstallmentInr * bhInstallmentsCount
    val upfrontLiquiditySavedInr = (kaLifetimeTaxInr - bhTwoYearInstallmentInr).coerceAtLeast(0)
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
                    Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = Gold)
                    Text(
                        text = "KA vs. BH Road Tax Auditor",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (bhSeriesEligible) "BH ELIGIBLE" else "KA LIFETIME",
                    color = if (bhSeriesEligible) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Karnataka 15-yr lifetime tax vs. Bharat (BH) 2-yr slabs & Form 60 check:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuditTaxVehicleCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = vehicleCategory == cat,
                        onClick = {
                            vehicleCategory = cat
                            exShowroomInput = cat.defaultExShowroomInr
                        },
                        label = { Text(cat.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AuditTaxFuelPowertrain.entries.forEach { fuel ->
                    FilterChip(
                        selected = fuelPowertrain == fuel,
                        onClick = { fuelPowertrain = fuel },
                        label = { Text(fuel.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = exShowroomInput,
                    onValueChange = { exShowroomInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Ex-Showroom (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.15f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                listOf(4, 6, 10, 14).forEach { yrs ->
                    FilterChip(
                        selected = expectedHoldingYears == yrs,
                        onClick = { expectedHoldingYears = yrs },
                        label = { Text("${yrs}y", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("BH Series Eligible (Govt / PSU / Private 4+ States Form 60)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Eliminates interstate Form 28 NOC & road tax re-payment on job transfers", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = bhSeriesEligible,
                    onCheckedChange = { bhSeriesEligible = it },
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
                    TaxMetricRow(
                        label = "KA 15-Yr Lifetime Tax vs. BH 2-Yr Slab",
                        value = "~₹${inrFormat.format(kaLifetimeTaxInr)} KA vs. ~₹${inrFormat.format(bhTwoYearInstallmentInr)} / 2 Yrs",
                        valueColor = Gold,
                    )
                    TaxMetricRow(
                        label = "$expectedHoldingYears-Yr BH Total vs. Day-1 Cash Saved",
                        value = "~₹${inrFormat.format(bhCumulativeOutlayInr)} ($bhInstallmentsCount slabs) • Day-1 Save ~₹${inrFormat.format(upfrontLiquiditySavedInr)}",
                        valueColor = if (bhSeriesEligible) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "${fuelPowertrain.fuelTaxNote} ($readyCount/${checklist.size} checks verified)",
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
                    onClick = { openParivahanBhTaxPortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vahan Tax / BH", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareRoadTaxComparison(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            exShowroomFormatted = inrFormat.format(exShowroomInr),
                            kaTaxFormatted = inrFormat.format(kaLifetimeTaxInr),
                            bhTwoYearFormatted = inrFormat.format(bhTwoYearInstallmentInr),
                            holdingYears = expectedHoldingYears,
                            bhTotalFormatted = inrFormat.format(bhCumulativeOutlayInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Tax Audit", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun TaxMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanBhTaxPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/vahanservice/vahan/ui/statevalidation/homepage.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareRoadTaxComparison(
    context: Context,
    vehicleTitle: String,
    exShowroomFormatted: String,
    kaTaxFormatted: String,
    bhTwoYearFormatted: String,
    holdingYears: Int,
    bhTotalFormatted: String,
) {
    val summary = """
        I WANT — Karnataka (KA) vs. Bharat (BH) Road Tax Audit
        Vehicle: $vehicleTitle | Ex-Showroom: ₹$exShowroomFormatted
        KA 15-Yr Lifetime Tax: ~₹$kaTaxFormatted vs. BH 2-Yr Slab: ~₹$bhTwoYearFormatted ($holdingYears-Yr BH Total: ~₹$bhTotalFormatted)
        Checklist: Verify Form 60 (4+ states/UTs) or Govt/PSU ID, compare EV/Diesel slabs & track 2-year BH renewals.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share KA vs. BH Tax Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
