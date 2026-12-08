package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Recycling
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

private enum class ScrappedVehicleType(
    val label: String,
    val avgScrapValueInr: Int,
    val oemBonusInr: Int,
    val regFeeWaiverInr: Int,
) {
    TWO_WHEELER("Old Scooter / Bike (15–20+ Yrs)", 4500, 3000, 1150),
    HATCHBACK_SEDAN("Old Hatchback / Sedan (15–20+ Yrs)", 24000, 20000, 2100),
    SUV_MPV("Old SUV / MPV (15–20+ Yrs)", 38000, 30000, 2100),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScrappageCodBottomSheet(
    newVehicleTitle: String = "New Vehicle Purchase",
    newVehicleKaRoadTaxInr: Int = 148000,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var scrappedType by remember { mutableStateOf(ScrappedVehicleType.HATCHBACK_SEDAN) }
    var codReferenceInput by remember { mutableStateOf("COD-KA-RVSF-2026-19402") }
    var hypothecationCleared by remember { mutableStateOf(true) }
    var stateTaxRebatePercent by remember { mutableIntStateOf(25) }

    val roadTaxConcessionInr = ((newVehicleKaRoadTaxInr * stateTaxRebatePercent) / 100.0).roundToInt()
    val totalStackedScrappageBenefitInr = scrappedType.avgScrapValueInr +
        roadTaxConcessionInr +
        scrappedType.regFeeWaiverInr +
        scrappedType.oemBonusInr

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
                Icon(Icons.Rounded.Recycling, contentDescription = null, tint = Color(0xFF66BB6A))
                Text(
                    text = "RVSF Scrappage & CoD Rebate Stacker",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$newVehicleTitle • Stack Certificate of Deposit (CoD) tax & OEM benefits:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ScrappedVehicleType.entries.forEach { type ->
                    FilterChip(
                        selected = scrappedType == type,
                        onClick = { scrappedType = type },
                        label = { Text(type.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = codReferenceInput,
                onValueChange = { codReferenceInput = it.uppercase() },
                label = { Text("RVSF Certificate of Deposit (CoD) Number") },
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
                listOf(15, 25).forEach { rebatePct ->
                    FilterChip(
                        selected = stateTaxRebatePercent == rebatePct,
                        onClick = { stateTaxRebatePercent = rebatePct },
                        label = {
                            Text(
                                text = if (rebatePct == 25) "25% Private Tax Rebate" else "15% Commercial Rebate",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Old RC Loan Hypothecation / NOC Cleared", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Mandatory before Bengaluru RVSF cancels RC on Vahan", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hypothecationCleared,
                    onCheckedChange = { hypothecationCleared = it },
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
                    CodMetricRow("1. RVSF Metal Scrap Payout (NEFT)", "₹${inrFormat.format(scrappedType.avgScrapValueInr)}", Color.White)
                    CodMetricRow("2. New Vehicle Road-Tax Cut ($stateTaxRebatePercent%)", "₹${inrFormat.format(roadTaxConcessionInr)}", Color(0xFF90CAF9))
                    CodMetricRow("3. Vahan Registration Fee Waiver", "₹${inrFormat.format(scrappedType.regFeeWaiverInr)}", Color(0xFF90CAF9))
                    CodMetricRow("4. OEM CoD Scrappage Discount", "₹${inrFormat.format(scrappedType.oemBonusInr)}", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    CodMetricRow(
                        label = "Total Stacked CoD Value",
                        value = "₹${inrFormat.format(totalStackedScrappageBenefitInr)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    Text(
                        text = if (hypothecationCleared) {
                            "Rule: Ensure showroom enters $codReferenceInput on the sale invoice & Vahan portal."
                        } else {
                            "Action Required: Obtain bank NOC / Form 35 before handing over vehicle to RVSF."
                        },
                        color = if (hypothecationCleared) Color.Gray else Color(0xFFFFB74D),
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
private fun CodMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
