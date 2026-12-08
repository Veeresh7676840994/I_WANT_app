package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private enum class TaxPowertrainSlab(
    val label: String,
    val bhRateAdjustment: Double,
) {
    PETROL_CNG_HYBRID("Petrol / CNG / Hybrid", 0.0),
    DIESEL("Diesel (+2% BH Surcharge)", 0.02),
    ELECTRIC_EV("Electric Vehicle (-2% BH / 2026 KA Tiered)", -0.02),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KarnatakaVsBhTaxBottomSheet(
    vehicleTitle: String = "Shortlisted Vehicle (KA vs BH)",
    defaultExShowroomInr: Int = 1250000,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var powertrain by remember { mutableStateOf(TaxPowertrainSlab.PETROL_CNG_HYBRID) }
    var isTwoWheeler by remember { mutableStateOf(false) }
    var eligibleEmployerForm60 by remember { mutableStateOf(true) }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(60000)

    val gstDivisor = if (powertrain == TaxPowertrainSlab.ELECTRIC_EV) 1.05 else 1.28
    val invoiceExGstInr = (exShowroomInr / gstDivisor).roundToInt()

    val kaEffectiveRate = when {
        isTwoWheeler && (powertrain == TaxPowertrainSlab.ELECTRIC_EV) -> 0.0
        isTwoWheeler && exShowroomInr <= 100000 -> 0.111
        isTwoWheeler -> 0.1332
        (powertrain == TaxPowertrainSlab.ELECTRIC_EV) && exShowroomInr <= 1000000 -> 0.0555
        (powertrain == TaxPowertrainSlab.ELECTRIC_EV) && exShowroomInr <= 2500000 -> 0.0888
        powertrain == TaxPowertrainSlab.ELECTRIC_EV -> 0.111
        exShowroomInr <= 500000 -> 0.1443
        exShowroomInr <= 1000000 -> 0.1554
        exShowroomInr <= 2000000 -> 0.1887
        else -> 0.222
    }
    val kaLifetimeTaxInr = (exShowroomInr * kaEffectiveRate).roundToInt()

    val bhBaseSlab = when {
        invoiceExGstInr < 1000000 -> 0.08
        invoiceExGstInr <= 2000000 -> 0.10
        else -> 0.12
    }
    val bhAdjustedRate = (bhBaseSlab + powertrain.bhRateAdjustment).coerceAtLeast(0.06)
    val bhTwoYearBlockInr = ((invoiceExGstInr * bhAdjustedRate * 1.25 * 2.0) / 15.0).roundToInt()
    val bhFourteenYearTotalInr = bhTwoYearBlockInr * 7
    val upfrontCashFlowSavedInr = (kaLifetimeTaxInr - bhTwoYearBlockInr).coerceAtLeast(0)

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
                Icon(Icons.AutoMirrored.Rounded.CompareArrows, contentDescription = null, tint = Gold)
                Text(
                    text = "Karnataka vs. BH-Series Road Tax Audit",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • 2026 KA lifetime slabs vs. MoRTH Rule 51B (1.25× factor):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = exShowroomInput,
                onValueChange = { exShowroomInput = it.filter(Char::isDigit) },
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isTwoWheeler,
                    onClick = { isTwoWheeler = false },
                    label = { Text("4-Wheeler Car / SUV") },
                )
                FilterChip(
                    selected = isTwoWheeler,
                    onClick = { isTwoWheeler = true },
                    label = { Text("2-Wheeler Bike / Scooter") },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TaxPowertrainSlab.entries.forEach { option ->
                    FilterChip(
                        selected = powertrain == option,
                        onClick = { powertrain = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Employer Issues Form 60 (Govt / PSU / 4+ States Private Firm)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Mandatory for BH-Series; self-employed & <4-state firms must register KA", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = eligibleEmployerForm60,
                    onCheckedChange = { eligibleEmployerForm60 = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaxComparisonRow("Karnataka 15-Yr Lifetime Road Tax", "₹${inrFormat.format(kaLifetimeTaxInr)}", Color.White)
                    TaxComparisonRow("BH-Series First 2-Yr Installment (Rule 51B)", "₹${inrFormat.format(bhTwoYearBlockInr)}", Color(0xFF90CAF9))
                    TaxComparisonRow("BH-Series Cumulative 14-Yr Outlay (7 Blocks)", "₹${inrFormat.format(bhFourteenYearTotalInr)}", Color.LightGray)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    TaxComparisonRow(
                        label = "Upfront Day-1 Cash Saved via BH Plate",
                        value = if (eligibleEmployerForm60 && upfrontCashFlowSavedInr > 0) "₹${inrFormat.format(upfrontCashFlowSavedInr)}" else "₹0 (Use KA Plate)",
                        valueColor = if (eligibleEmployerForm60 && upfrontCashFlowSavedInr > 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    Text(
                        text = when {
                            !eligibleEmployerForm60 -> "Not Eligible for BH: Register KA-01..KA-53 directly; dealers cannot override Form 60 rules."
                            else -> "Verdict: BH saves ₹${inrFormat.format(upfrontCashFlowSavedInr)} upfront & avoids interstate NOC re-registration—renew every 2 yrs on Vahan."
                        },
                        color = Gold,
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
private fun TaxComparisonRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
