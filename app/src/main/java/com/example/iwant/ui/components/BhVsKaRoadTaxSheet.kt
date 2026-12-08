package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CompareArrows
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

private enum class RegistrationPowertrain(val label: String) {
    PETROL_DIESEL_HYBRID("Petrol / Diesel / Strong Hybrid"),
    ELECTRIC_CAR("Electric Car (2026 KA Slab)"),
    TWO_WHEELER("Two-Wheeler (ICE / EV)"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BhVsKaRoadTaxBottomSheet(
    vehicleTitle: String = "Selected Vehicle",
    defaultExShowroomInr: Int = 1350000,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var powertrain by remember { mutableStateOf(RegistrationPowertrain.PETROL_DIESEL_HYBRID) }
    var plannedYearsInKarnataka by remember { mutableIntStateOf(4) }
    var worksInFourPlusStatesFirm by remember { mutableStateOf(true) }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(45000)

    val kaBaseRate = when (powertrain) {
        RegistrationPowertrain.ELECTRIC_CAR -> when {
            exShowroomInr <= 1_000_000 -> 0.05
            exShowroomInr <= 2_500_000 -> 0.08
            else -> 0.10
        }
        RegistrationPowertrain.TWO_WHEELER -> when {
            exShowroomInr <= 100_000 -> 0.10
            else -> 0.12
        }
        RegistrationPowertrain.PETROL_DIESEL_HYBRID -> when {
            exShowroomInr <= 500_000 -> 0.13
            exShowroomInr <= 1_000_000 -> 0.14
            exShowroomInr <= 2_000_000 -> 0.17
            else -> 0.18
        }
    }
    val kaBaseTaxInr = (exShowroomInr * kaBaseRate).roundToInt()
    val kaTotalLumpSumInr = (kaBaseTaxInr * 1.11).roundToInt() + 1000

    val taxableInvoiceApproxInr = if (powertrain == RegistrationPowertrain.ELECTRIC_CAR) {
        (exShowroomInr * 0.95).roundToInt()
    } else {
        (exShowroomInr * 0.78).roundToInt()
    }
    val bhBaseRate = when {
        exShowroomInr < 1_000_000 -> 0.08
        exShowroomInr <= 2_000_000 -> 0.10
        else -> 0.12
    } - (if (powertrain == RegistrationPowertrain.ELECTRIC_CAR) 0.02 else 0.0)

    val bhTwoYearInstallmentInr = ((taxableInvoiceApproxInr * bhBaseRate * 1.25) * (2.0 / 15.0)).roundToInt()
    val twoYearBlocksNeeded = (plannedYearsInKarnataka + 1) / 2
    val bhCumulativeOutlayInr = bhTwoYearInstallmentInr * twoYearBlocksNeeded
    val upfrontCashFlowSavedInr = (kaTotalLumpSumInr - bhTwoYearInstallmentInr).coerceAtLeast(0)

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
                Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = Gold)
                Text(
                    text = "KA Lifetime vs. BH-Series Tax Audit",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Compare 2026 Karnataka 15-yr lump-sum vs. BH 2-yr blocks:",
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

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                RegistrationPowertrain.entries.forEach { option ->
                    FilterChip(
                        selected = powertrain == option,
                        onClick = { powertrain = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 4, 6, 10).forEach { yrs ->
                    FilterChip(
                        selected = plannedYearsInKarnataka == yrs,
                        onClick = { plannedYearsInKarnataka = yrs },
                        label = { Text("$yrs Yrs in KA") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Employer Has Offices in 4+ States / Govt / PSU", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Requires Form 60 + Official Employee ID on Vahan", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = worksInFourPlusStatesFirm,
                    onCheckedChange = { worksInFourPlusStatesFirm = it },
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
                    TaxCompareRow("KA 15-Yr Lifetime Tax (Incl. 11% Cess)", "₹${inrFormat.format(kaTotalLumpSumInr)}", Color.White)
                    TaxCompareRow("BH-Series First 2-Yr Installment", "₹${inrFormat.format(bhTwoYearInstallmentInr)}", Color(0xFF90CAF9))
                    TaxCompareRow("BH Outlay Over $plannedYearsInKarnataka Years ($twoYearBlocksNeeded blocks)", "₹${inrFormat.format(bhCumulativeOutlayInr)}", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    TaxCompareRow(
                        label = "Upfront Delivery Cash Saved with BH",
                        value = if (worksInFourPlusStatesFirm) "₹${inrFormat.format(upfrontCashFlowSavedInr)}" else "Ineligible (Needs 4+ States)",
                        valueColor = if (worksInFourPlusStatesFirm) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    Text(
                        text = when {
                            !worksInFourPlusStatesFirm -> "Go with KA Plate: Private employees need a 4-state employer Form 60 for BH-Series."
                            plannedYearsInKarnataka <= 6 -> "BH-Series Wins: Saves upfront cash & avoids Form 28 NOC when relocating out of Bengaluru."
                            else -> "KA Plate Wins for 8+ Yr Stay: Avoids biennial renewals & simplifies resale to any KA buyer."
                        },
                        color = Color.LightGray,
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
private fun TaxCompareRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
