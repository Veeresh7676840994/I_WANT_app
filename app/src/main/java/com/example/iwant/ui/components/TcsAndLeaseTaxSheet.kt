package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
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

private enum class IncomeTaxSlab(val label: String, val marginalRate: Double) {
    SLAB_20("20% Tax Bracket", 0.20),
    SLAB_30("30% Tax Bracket (Bengaluru IT/MNC)", 0.30),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TcsAndLeaseTaxBottomSheet(
    vehicleTitle: String,
    exShowroomInr: Int,
    onRoadInr: Int,
    isElectricFourWheeler: Boolean = false,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var panProvided by remember { mutableStateOf(true) }
    var useCorporateLease by remember { mutableStateOf(false) }
    var taxSlab by remember { mutableStateOf(IncomeTaxSlab.SLAB_30) }

    val tcsApplicable = exShowroomInr > 1_000_000
    val tcsRate = when {
        !tcsApplicable -> 0.0
        panProvided -> 0.01
        else -> 0.02
    }
    val tcsCollectedInr = (exShowroomInr * tcsRate).roundToInt()

    val kaEvTaxRatePercent = when {
        !isElectricFourWheeler -> null
        exShowroomInr <= 1_000_000 -> 5
        exShowroomInr <= 2_500_000 -> 8
        else -> 10
    }

    val annualLeaseEligibleExpenseInr = (onRoadInr * 0.32).roundToInt()
    val threeYearTaxShieldInr = if (useCorporateLease) {
        (annualLeaseEligibleExpenseInr * 3 * taxSlab.marginalRate).roundToInt()
    } else {
        0
    }

    val netEffectiveOutflowInr = (onRoadInr - tcsCollectedInr - threeYearTaxShieldInr).coerceAtLeast(0)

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
                Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, tint = Gold)
                Text(
                    text = "TCS Credit & Corporate Lease Shield",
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Valid PAN Linked at Billing", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Keeps TCS at 1% (avoids 2% higher rate) for Form 133 ITR credit", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = panProvided,
                    onCheckedChange = { panProvided = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Company Car Lease Policy (3-Yr)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Estimate income-tax savings via employer salary-sacrifice lease", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = useCorporateLease,
                    onCheckedChange = { useCorporateLease = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            if (useCorporateLease) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IncomeTaxSlab.entries.forEach { slab ->
                        FilterChip(
                            selected = taxSlab == slab,
                            onClick = { taxSlab = slab },
                            label = { Text(slab.label, style = MaterialTheme.typography.labelSmall) },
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
                    TaxSummaryRow(
                        label = if (tcsApplicable) "1% TCS Reclaimable via Form 133" else "TCS Status (Ex-Showroom ≤ ₹10L)",
                        value = if (tcsApplicable) "₹${inrFormat.format(tcsCollectedInr)} Credit" else "₹0 (Exempt)",
                        valueColor = Color(0xFF66BB6A),
                    )

                    if (kaEvTaxRatePercent != null) {
                        TaxSummaryRow(
                            label = "2026 KA Electric Car Road-Tax Slab",
                            value = "$kaEvTaxRatePercent% Lifetime Tax",
                            valueColor = Color(0xFF90CAF9),
                        )
                    }

                    if (useCorporateLease) {
                        TaxSummaryRow(
                            label = "Est. 3-Yr Corporate Lease Tax Shield",
                            value = "-₹${inrFormat.format(threeYearTaxShieldInr)}",
                            valueColor = Color(0xFF66BB6A),
                        )
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    TaxSummaryRow(
                        label = "Effective Net Cost After Tax Credits",
                        value = "₹${inrFormat.format(netEffectiveOutflowInr)}",
                        valueColor = Gold,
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
private fun TaxSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
