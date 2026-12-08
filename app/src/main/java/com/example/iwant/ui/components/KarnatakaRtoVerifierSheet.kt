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

private enum class VehicleTaxCategory(val label: String) {
    CAR_ICE("Car (Petrol / Diesel / CNG)"),
    CAR_EV("Car (Electric - 2026 KA Slab)"),
    TWO_WHEELER("Two-Wheeler (Bike / Scooter)"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KarnatakaRtoVerifierBottomSheet(
    exShowroomInr: Int,
    quotedRtoInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var category by remember { mutableStateOf(VehicleTaxCategory.CAR_ICE) }
    var isFinanced by remember { mutableStateOf(true) }

    val baseRatePercent = remember(exShowroomInr, category) {
        when (category) {
            VehicleTaxCategory.CAR_ICE -> when {
                exShowroomInr <= 500_000 -> 13.0
                exShowroomInr <= 1_000_000 -> 14.0
                exShowroomInr <= 2_000_000 -> 17.0
                else -> 18.0
            }
            VehicleTaxCategory.CAR_EV -> when {
                exShowroomInr <= 1_000_000 -> 5.0
                exShowroomInr <= 2_500_000 -> 8.0
                else -> 10.0
            }
            VehicleTaxCategory.TWO_WHEELER -> 13.0
        }
    }

    val baseLifetimeTax = (exShowroomInr * (baseRatePercent / 100.0)).roundToInt()
    val cessOnTax = (baseLifetimeTax * 0.11).roundToInt()
    val fixedFees = (if (category == VehicleTaxCategory.TWO_WHEELER) 1000 else 2700) +
        (if (isFinanced) 1500 else 0)
    val expectedKaRtoInr = baseLifetimeTax + cessOnTax + fixedFees
    val differenceInr = quotedRtoInr - expectedKaRtoInr

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121212),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = Gold)
                Text(
                    text = "KA RTO & Road Tax Verifier (2026)",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                VehicleTaxCategory.entries.forEach { option ->
                    FilterChip(
                        selected = category == option,
                        onClick = { category = option },
                        label = { Text(option.label) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Hypothecation (Bank Loan +₹1,500)", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                Switch(
                    checked = isFinanced,
                    onCheckedChange = { isFinanced = it },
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
                    RtoVerifyRow("Ex-Showroom Price", "₹${inrFormat.format(exShowroomInr)}")
                    RtoVerifyRow("KA Base Lifetime Tax ($baseRatePercent%)", "₹${inrFormat.format(baseLifetimeTax)}")
                    RtoVerifyRow("KA Road Tax Cess (11%)", "₹${inrFormat.format(cessOnTax)}")
                    RtoVerifyRow("Reg, HSRP, Smart Card & Hypothecation", "₹${inrFormat.format(fixedFees)}")
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    RtoVerifyRow("Expected KA RTO Total", "₹${inrFormat.format(expectedKaRtoInr)}", Gold)
                    RtoVerifyRow("Dealer Quoted RTO", "₹${inrFormat.format(quotedRtoInr)}", Color.White)

                    val statusText = when {
                        differenceInr > 3000 -> "Dealer RTO is ₹${inrFormat.format(differenceInr)} higher than standard KA estimate — ask for handling fee breakup."
                        differenceInr < -3000 -> "Dealer RTO is ₹${inrFormat.format(-differenceInr)} lower (check if EV/corporate concession applies)."
                        else -> "Matches standard 2026 Karnataka RTO & registration charges."
                    }
                    Text(
                        text = statusText,
                        color = if (differenceInr > 3000) Color(0xFFFFB74D) else Color(0xFF66BB6A),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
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
private fun RtoVerifyRow(label: String, value: String, valueColor: Color = Color.LightGray) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
