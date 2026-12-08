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

private enum class RoadTaxVehicleSegment(
    val label: String,
    val gstFactor: Double,
    val bhBaseSlabRate: Double,
) {
    TWO_WHEELER_ICE(
        label = "Two-Wheeler (Petrol)",
        gstFactor = 1.28,
        bhBaseSlabRate = 0.08,
    ),
    CAR_PETROL_CNG(
        label = "Car / SUV (Petrol / CNG)",
        gstFactor = 1.29,
        bhBaseSlabRate = 0.10,
    ),
    CAR_DIESEL(
        label = "Car / SUV (Diesel)",
        gstFactor = 1.31,
        bhBaseSlabRate = 0.12,
    ),
    ELECTRIC_EV(
        label = "Electric Vehicle (EV)",
        gstFactor = 1.05,
        bhBaseSlabRate = 0.06,
    ),
}

private enum class BhEligibilityCategory(
    val label: String,
    val isEligible: Boolean,
    val eligibilityGuidance: String,
) {
    PRIVATE_FOUR_STATES(
        label = "Private Firm (Offices in 4+ States/UTs)",
        isEligible = true,
        eligibilityGuidance = "Eligible under CMVR Rule 47: submit employer Working Certificate in Form 60 confirming offices in 4 or more States/UTs + official ID.",
    ),
    GOVT_OR_PSU_EMPLOYEE(
        label = "Central / State Govt / PSU / Defense",
        isEligible = true,
        eligibilityGuidance = "Eligible under CMVR Rule 47: attach official service identity card / department certificate during Vahan dealer registration.",
    ),
    NOT_ELIGIBLE_STANDARD_KA(
        label = "Self-Employed / Firm Under 4 States",
        isEligible = false,
        eligibilityGuidance = "Not eligible for BH-Series; register under Karnataka (KA-01–KA-53) lifetime road tax and preserve invoice + tax receipt for future pro-rata refund if relocated.",
    ),
}

private data class RoadTaxCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaVsBhRoadTaxBottomSheet(
    vehicleTitle: String = "KA Lifetime Tax vs. BH-Series Guard",
    defaultExShowroomInr: Int = 1150000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var segment by remember { mutableStateOf(RoadTaxVehicleSegment.CAR_PETROL_CNG) }
    var bhEligibility by remember { mutableStateOf(BhEligibilityCategory.PRIVATE_FOUR_STATES) }
    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var likelyToRelocateStates by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                RoadTaxCheckItem(
                    id = "tax_invoice_gst_split",
                    title = "Verify Ex-Showroom Invoice Price Excluding GST (BH Tax Base)",
                    detail = "BH-Series tax is computed on pre-GST invoice value, whereas KA tax applies on ex-showroom slab",
                    ready = true,
                ),
                RoadTaxCheckItem(
                    id = "tax_form60_employer",
                    title = "Collect Signed Form 60 Working Certificate & Official ID (If BH-Series)",
                    detail = "Ensure company GSTIN/office proof across 4+ States/UTs matches Vahan dealer upload",
                    ready = true,
                ),
                RoadTaxCheckItem(
                    id = "tax_2yr_renewal_reminder",
                    title = "Track 2-Year BH Tax Renewal Window & Archive KA Tax Challan",
                    detail = "BH-Series renews every 2 years (then annually after year 14) online via Parivahan Vahan",
                    ready = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(30000)

    // Indicative Karnataka lifetime road tax + cess benchmark across common KA slabs
    val kaEffectiveTaxRate = when (segment) {
        RoadTaxVehicleSegment.TWO_WHEELER_ICE -> if (exShowroomInr <= 100000) 0.115 else 0.135
        RoadTaxVehicleSegment.CAR_PETROL_CNG -> when {
            exShowroomInr <= 500000 -> 0.145
            exShowroomInr <= 1000000 -> 0.160
            exShowroomInr <= 2000000 -> 0.185
            else -> 0.200
        }
        RoadTaxVehicleSegment.CAR_DIESEL -> when {
            exShowroomInr <= 500000 -> 0.155
            exShowroomInr <= 1000000 -> 0.170
            exShowroomInr <= 2000000 -> 0.195
            else -> 0.210
        }
        RoadTaxVehicleSegment.ELECTRIC_EV -> if (exShowroomInr <= 2500000) 0.00 else 0.110
    }
    val estKaLifetimeTaxInr = (exShowroomInr * kaEffectiveTaxRate).roundToInt()

    // Indicative BH-Series 2-year installment on GST-exclusive invoice price (x 1.25 multiplier)
    val preGstInvoiceInr = (exShowroomInr / segment.gstFactor).roundToInt()
    val effectiveBhRate = when {
        preGstInvoiceInr <= 1000000 -> segment.bhBaseSlabRate
        preGstInvoiceInr <= 2000000 -> segment.bhBaseSlabRate + 0.02
        else -> segment.bhBaseSlabRate + 0.04
    }
    val estBhTwoYearInstallmentInr = ((preGstInvoiceInr * effectiveBhRate * 2.0) / 15.0 * 1.25).roundToInt()
    val estBhFourteenYearOutlayInr = estBhTwoYearInstallmentInr * 7
    val upfrontCashSavedWithBhInr = (estKaLifetimeTaxInr - estBhTwoYearInstallmentInr).coerceAtLeast(0)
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
                        text = "KA Road Tax vs. BH-Series",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = if (bhEligibility.isEligible) "BH ELIGIBLE" else "KA LIFETIME",
                    color = if (bhEligibility.isEligible) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Upfront KA lifetime tax vs. BH 2-year installment & Form 60 check:",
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
                RoadTaxVehicleSegment.entries.forEach { item ->
                    FilterChip(
                        selected = segment == item,
                        onClick = { segment = item },
                        label = { Text(item.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                BhEligibilityCategory.entries.forEach { category ->
                    FilterChip(
                        selected = bhEligibility == category,
                        onClick = { bhEligibility = category },
                        label = { Text(category.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Expect Interstate Job Relocation Within 5 Years", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("BH-Series avoids Form 28 NOC & destination state tax re-payment on transfer", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = likelyToRelocateStates,
                    onCheckedChange = { likelyToRelocateStates = it },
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
                    RoadTaxMetricRow(
                        label = "Est. KA Lifetime Tax vs. BH 2-Yr Installment",
                        value = "₹${inrFormat.format(estKaLifetimeTaxInr)} vs. ₹${inrFormat.format(estBhTwoYearInstallmentInr)} / 2yr",
                        valueColor = Gold,
                    )
                    RoadTaxMetricRow(
                        label = if (bhEligibility.isEligible && estKaLifetimeTaxInr > 0) {
                            "Day-1 Cash Outflow Relief (14-Yr BH Total)"
                        } else {
                            "Recommended Registration Path"
                        },
                        value = if (bhEligibility.isEligible && estKaLifetimeTaxInr > 0) {
                            "~₹${inrFormat.format(upfrontCashSavedWithBhInr)} saved upfront (~₹${inrFormat.format(estBhFourteenYearOutlayInr)} / 14yr)"
                        } else {
                            "Karnataka (KA) Lifetime Registration ($readyCount/${checklist.size} ready)"
                        },
                        valueColor = Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = bhEligibility.eligibilityGuidance,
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
                    onClick = { openParivahanTaxPortal(context) },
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
                            kaTaxFormatted = inrFormat.format(estKaLifetimeTaxInr),
                            bhTwoYearFormatted = inrFormat.format(estBhTwoYearInstallmentInr),
                            eligible = bhEligibility.isEligible,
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
private fun RoadTaxMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanTaxPortal(context: Context) {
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
    eligible: Boolean,
) {
    val summary = """
        I WANT — Karnataka Lifetime Tax vs. BH-Series Audit
        Vehicle: $vehicleTitle | Ex-Showroom: ₹$exShowroomFormatted
        Est. KA Lifetime Road Tax: ~₹$kaTaxFormatted | Est. BH-Series 2-Yr Installment: ~₹$bhTwoYearFormatted
        BH-Series Eligibility: ${if (eligible) "Eligible (Form 60 Working Certificate)" else "Standard KA Registration"}
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Road Tax Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
