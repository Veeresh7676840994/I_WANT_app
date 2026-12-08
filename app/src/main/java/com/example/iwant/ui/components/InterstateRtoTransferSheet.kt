package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoveUp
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

private enum class VehicleAgeSlab(
    val label: String,
    val kaTaxRetentionMultiplier: Double,
    val oldStateRefundEstimatePercent: Double,
) {
    UNDER_2_YRS("Under 2 Years Old", 0.93, 0.80),
    AGE_2_TO_3("2 to 3 Years Old", 0.87, 0.72),
    AGE_3_TO_4("3 to 4 Years Old", 0.81, 0.64),
    AGE_4_TO_5("4 to 5 Years Old", 0.75, 0.56),
    AGE_5_TO_7("5 to 7 Years Old", 0.64, 0.42),
    AGE_8_TO_10("8 to 10 Years Old", 0.49, 0.25),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterstateRtoTransferBottomSheet(
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var originalInvoiceInput by remember { mutableStateOf("1150000") }
    var oldStateTaxPaidInput by remember { mutableStateOf("115000") }
    var ageSlab by remember { mutableStateOf(VehicleAgeSlab.AGE_2_TO_3) }
    var isElectricCar by remember { mutableStateOf(false) }
    var isTwoWheeler by remember { mutableStateOf(false) }
    var isBhSeriesPlate by remember { mutableStateOf(false) }

    val invoiceInr = (originalInvoiceInput.toIntOrNull() ?: 1150000).coerceAtLeast(40000)
    val oldStateTaxInr = (oldStateTaxPaidInput.toIntOrNull() ?: 115000).coerceAtLeast(0)

    val freshKaTaxRate = when {
        isElectricCar && isTwoWheeler -> 0.0
        isElectricCar && invoiceInr <= 1_000_000 -> 0.05
        isElectricCar && invoiceInr <= 2_500_000 -> 0.08
        isElectricCar -> 0.10
        isTwoWheeler && invoiceInr <= 100_000 -> 0.10
        isTwoWheeler -> 0.12
        invoiceInr <= 500_000 -> 0.13
        invoiceInr <= 1_000_000 -> 0.14
        invoiceInr <= 2_000_000 -> 0.17
        else -> 0.18
    }

    val freshKaTotalWithCessInr = ((invoiceInr * freshKaTaxRate) * 1.11).roundToInt()
    val payableKaReRegTaxInr = if (isBhSeriesPlate) {
        0
    } else {
        (freshKaTotalWithCessInr * ageSlab.kaTaxRetentionMultiplier).roundToInt()
    }

    val estimatedOldStateRefundInr = if (isBhSeriesPlate) {
        0
    } else {
        (oldStateTaxInr * ageSlab.oldStateRefundEstimatePercent).roundToInt()
    }

    val netOutOfPocketTaxDeltaInr = (payableKaReRegTaxInr - estimatedOldStateRefundInr).coerceAtLeast(0)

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
                Icon(Icons.Rounded.MoveUp, contentDescription = null, tint = Gold)
                Text(
                    text = "Interstate NOC & KA Re-Registration",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Moving to Bengaluru (>12 months) • Estimate KA age-depreciated tax & old-state refund:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !isBhSeriesPlate && !isTwoWheeler && !isElectricCar,
                    onClick = {
                        isBhSeriesPlate = false
                        isTwoWheeler = false
                        isElectricCar = false
                    },
                    label = { Text("ICE Car") },
                )
                FilterChip(
                    selected = !isBhSeriesPlate && isElectricCar,
                    onClick = {
                        isBhSeriesPlate = false
                        isTwoWheeler = false
                        isElectricCar = true
                    },
                    label = { Text("EV Car (2026 Slab)") },
                )
                FilterChip(
                    selected = !isBhSeriesPlate && isTwoWheeler,
                    onClick = {
                        isBhSeriesPlate = false
                        isTwoWheeler = true
                        isElectricCar = false
                    },
                    label = { Text("2-Wheeler") },
                )
                FilterChip(
                    selected = isBhSeriesPlate,
                    onClick = { isBhSeriesPlate = true },
                    label = { Text("BH Plate") },
                )
            }

            if (!isBhSeriesPlate) {
                OutlinedTextField(
                    value = originalInvoiceInput,
                    onValueChange = { originalInvoiceInput = it.filter(Char::isDigit) },
                    label = { Text("Original Purchase Invoice Price (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )

                OutlinedTextField(
                    value = oldStateTaxPaidInput,
                    onValueChange = { oldStateTaxPaidInput = it.filter(Char::isDigit) },
                    label = { Text("Road Tax Paid in Previous State (₹)") },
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
                    VehicleAgeSlab.entries.take(4).forEach { slab ->
                        FilterChip(
                            selected = ageSlab == slab,
                            onClick = { ageSlab = slab },
                            label = {
                                Text(
                                    text = "${slab.label.substringBefore(" Old")} (${(slab.kaTaxRetentionMultiplier * 100).roundToInt()}%)",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                        )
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
                    if (isBhSeriesPlate) {
                        TransferMetricRow("KA Re-Registration Requirement", "Exempt (BH Plate)", Color(0xFF66BB6A))
                        TransferMetricRow("Required Vahan Filing", "Form 33 (Within 30 Days)", Gold)
                        Text(
                            text = "BH-Series vehicles do not need Form 28 NOC or KA lifetime tax—only update your Bengaluru address via Form 33 on Parivahan.",
                            color = Color.LightGray,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    } else {
                        TransferMetricRow("Payable KA Age-Adjusted Tax", "₹${inrFormat.format(payableKaReRegTaxInr)}", Gold)
                        TransferMetricRow("Est. Refund from Previous State", "-₹${inrFormat.format(estimatedOldStateRefundInr)}", Color(0xFF90CAF9))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                        TransferMetricRow("Net Interstate Tax Difference", "₹${inrFormat.format(netOutOfPocketTaxDeltaInr)}", Color(0xFF66BB6A))
                        Text(
                            text = "Workflow: 1) Clear e-challans & FASTag tolls -> 2) Form 28 NOC (valid 6 mos) -> 3) Form 27 at KA RTO -> 4) Claim old-state refund with new KA RC.",
                            color = Color.Gray,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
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
private fun TransferMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
