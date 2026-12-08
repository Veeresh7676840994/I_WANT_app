package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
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

private enum class PlateRegistrationMode(val label: String) {
    KA_LIFETIME("KA State Plate (15-Yr Lifetime Tax)"),
    BH_SERIES("BH-Series Plate (2-Yr Upfront Slab)"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaRtoTaxAuditorBottomSheet(
    vehicleTitle: String,
    exShowroomInr: Int,
    quotedRtoTotalInr: Int,
    isElectric: Boolean = false,
    isTwoWheeler: Boolean = false,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var regMode by remember { mutableStateOf(PlateRegistrationMode.KA_LIFETIME) }
    var employerHasFourStates by remember { mutableStateOf(true) }

    val statutoryTaxInr = remember(exShowroomInr, regMode, isElectric, isTwoWheeler) {
        when (regMode) {
            PlateRegistrationMode.KA_LIFETIME -> {
                val taxRate = when {
                    isElectric && isTwoWheeler -> 0.0
                    isElectric && exShowroomInr <= 1_000_000 -> 0.05
                    isElectric && exShowroomInr <= 2_500_000 -> 0.08
                    isElectric -> 0.10
                    isTwoWheeler && exShowroomInr <= 100_000 -> 0.10
                    isTwoWheeler -> 0.12
                    exShowroomInr <= 500_000 -> 0.13
                    exShowroomInr <= 1_000_000 -> 0.14
                    exShowroomInr <= 2_000_000 -> 0.17
                    else -> 0.18
                }
                val baseTax = (exShowroomInr * taxRate).roundToInt()
                val infraCess = (baseTax * 0.11).roundToInt()
                baseTax + infraCess
            }
            PlateRegistrationMode.BH_SERIES -> {
                val preGstInvoiceEstimate = (exShowroomInr / 1.28)
                val bhAnnualRate = when {
                    exShowroomInr <= 1_000_000 -> 0.08
                    exShowroomInr <= 2_000_000 -> 0.10
                    else -> 0.12
                }
                val adjustedRate = if (isElectric) (bhAnnualRate - 0.02).coerceAtLeast(0.04) else bhAnnualRate
                ((preGstInvoiceEstimate * adjustedRate * 1.25 / 15.0) * 2.0).roundToInt()
            }
        }
    }

    val officialVahanFeesInr = if (isTwoWheeler) 1150 else 2100
    val trueStatutoryRtoTotalInr = statutoryTaxInr + officialVahanFeesInr
    val unexplainedDealerPaddingInr = if (regMode == PlateRegistrationMode.KA_LIFETIME) {
        (quotedRtoTotalInr - trueStatutoryRtoTotalInr).coerceAtLeast(0)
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
                Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = Gold)
                Text(
                    text = "KA RTO & BH-Series Tax Auditor",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Ex-Showroom: ₹${inrFormat.format(exShowroomInr)}",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PlateRegistrationMode.entries.forEach { mode ->
                    FilterChip(
                        selected = regMode == mode,
                        onClick = { regMode = mode },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            if (regMode == PlateRegistrationMode.BH_SERIES) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Employer Offices in 4+ States/UTs", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text("Verify Form 60 eligibility with HR before choosing BH plate", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                    }
                    Switch(
                        checked = employerHasFourStates,
                        onCheckedChange = { employerHasFourStates = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RtoAuditRow("Statutory Road Tax + Cess", "₹${inrFormat.format(statutoryTaxInr)}", Color.White)
                    RtoAuditRow("Official Vahan RC + HSRP Fees", "₹${inrFormat.format(officialVahanFeesInr)}", Color(0xFF90CAF9))
                    RtoAuditRow("True Official RTO Total", "₹${inrFormat.format(trueStatutoryRtoTotalInr)}", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                    if (regMode == PlateRegistrationMode.KA_LIFETIME) {
                        RtoAuditRow("Showroom Quoted RTO", "₹${inrFormat.format(quotedRtoTotalInr)}", Color.LightGray)
                        RtoAuditRow(
                            label = "Unexplained Handling / Agent Fee",
                            value = if (unexplainedDealerPaddingInr > 0) "₹${inrFormat.format(unexplainedDealerPaddingInr)} Overcharge" else "₹0 (Clean Quote)",
                            valueColor = if (unexplainedDealerPaddingInr > 0) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                        )
                    } else {
                        val upfrontSavings = (quotedRtoTotalInr - trueStatutoryRtoTotalInr).coerceAtLeast(0)
                        RtoAuditRow("Upfront Cash Saved vs. KA LTT", "₹${inrFormat.format(upfrontSavings)}", Color(0xFF66BB6A))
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
private fun RtoAuditRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
