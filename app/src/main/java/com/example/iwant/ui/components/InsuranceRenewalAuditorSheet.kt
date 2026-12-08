package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private enum class VehicleAgeForIdv(
    val label: String,
    val standardIdvRetentionFactor: Double,
    val rtiEligible: Boolean,
) {
    YEAR_1_TO_2("1–2 Years Old (80% IDV)", 0.80, true),
    YEAR_2_TO_3("2–3 Years Old (70% IDV)", 0.70, true),
    YEAR_3_TO_4("3–4 Years Old (60% IDV)", 0.60, true),
    YEAR_4_TO_5("4–5 Years Old (50% IDV)", 0.50, false),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsuranceRenewalAuditorBottomSheet(
    vehicleTitle: String = "Owned Vehicle (KA-01)",
    originalExShowroomInr: Int = 980000,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var vehicleAge by remember { mutableStateOf(VehicleAgeForIdv.YEAR_1_TO_2) }
    var ncbPercent by remember { mutableIntStateOf(20) }
    var includeZeroDepAndConsumables by remember { mutableStateOf(true) }
    var includeEngineHydrostatic by remember { mutableStateOf(true) }
    var includeReturnToInvoice by remember { mutableStateOf(true) }

    val recommendedIdvInr = (originalExShowroomInr * vehicleAge.standardIdvRetentionFactor).roundToInt()

    val grossOdInr = (recommendedIdvInr * 0.0215).roundToInt()
    val ncbDiscountInr = (grossOdInr * (ncbPercent / 100.0)).roundToInt()
    val netOdInr = (grossOdInr - ncbDiscountInr).coerceAtLeast(1200)

    val addOnsInr = (if (includeZeroDepAndConsumables) (recommendedIdvInr * 0.0055).roundToInt() else 0) +
        (if (includeEngineHydrostatic) 1650 else 0) +
        (if (includeReturnToInvoice && vehicleAge.rtiEligible) (recommendedIdvInr * 0.0035).roundToInt() else 0)

    val thirdPartyInr = 3416
    val subtotalBeforeGst = netOdInr + addOnsInr + thirdPartyInr
    val finalRenewalPremiumInr = (subtotalBeforeGst * 1.18).roundToInt()

    val estimatedOnRoadReplacementInr = (originalExShowroomInr * 1.16).roundToInt()
    val rtiPayoutShieldInr = if (includeReturnToInvoice && vehicleAge.rtiEligible) {
        (estimatedOnRoadReplacementInr - recommendedIdvInr).coerceAtLeast(0)
    } else {
        0
    }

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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color(0xFF66BB6A))
                Text(
                    text = "Motor Insurance Renewal & IDV Auditor",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Prevent IDV under-valuation & monsoon engine-lock exclusions:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VehicleAgeForIdv.entries.forEach { age ->
                    FilterChip(
                        selected = vehicleAge == age,
                        onClick = { vehicleAge = age },
                        label = { Text(age.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 20, 25, 35, 50).forEach { ncb ->
                    FilterChip(
                        selected = ncbPercent == ncb,
                        onClick = { ncbPercent = ncb },
                        label = { Text("$ncb% NCB") },
                    )
                }
            }

            InsuranceAddonRow(
                title = "Zero Depreciation + Consumables Cover",
                subtitle = "Pays 100% on fiber/glass/metal parts + nuts, bolts, engine oil & coolant",
                checked = includeZeroDepAndConsumables,
                onCheckedChange = { includeZeroDepAndConsumables = it },
            )

            InsuranceAddonRow(
                title = "Engine & Hydrostatic Lock Protection",
                subtitle = "Essential for Bengaluru ORR / underpass monsoon waterlogging claims",
                checked = includeEngineHydrostatic,
                onCheckedChange = { includeEngineHydrostatic = it },
            )

            InsuranceAddonRow(
                title = "Return-to-Invoice (RTI) Gap Shield",
                subtitle = if (vehicleAge.rtiEligible) {
                    "Bridges ₹${inrFormat.format(rtiPayoutShieldInr)} gap between IDV & full on-road invoice + KA tax"
                } else {
                    "Typically capped at 3–4 years by most insurers"
                },
                checked = includeReturnToInvoice && vehicleAge.rtiEligible,
                onCheckedChange = { includeReturnToInvoice = it },
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RenewalMetricRow("Correct IRDAI Insured Declared Value (IDV)", "₹${inrFormat.format(recommendedIdvInr)}", Gold)
                    RenewalMetricRow("NCB Discount Applied ($ncbPercent% on OD)", "-₹${inrFormat.format(ncbDiscountInr)}", Color(0xFF66BB6A))
                    RenewalMetricRow("Total-Loss / Theft RTI Payout Boost", "+₹${inrFormat.format(rtiPayoutShieldInr)}", Color(0xFF90CAF9))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    RenewalMetricRow("Fair Direct-Insurer Renewal Benchmark (Incl. 18% GST)", "₹${inrFormat.format(finalRenewalPremiumInr)}", Gold)
                    Text(
                        text = "Tip: Renew at least 5 days before expiry to avoid physical video inspection & NCB lapse.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall,
                    )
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
private fun InsuranceAddonRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
        )
    }
}

@Composable
private fun RenewalMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
