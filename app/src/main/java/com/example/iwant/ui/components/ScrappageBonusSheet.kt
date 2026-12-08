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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScrappageBonusCalculatorSheet(
    newVehicleExShowroomInr: Int,
    newVehicleKaRtoInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var oldVehicleExShowroomInput by remember { mutableStateOf("450000") }
    var hasValidRvsfCod by remember { mutableStateOf(true) }
    var includeOemBonus by remember { mutableStateOf(true) }

    val oldExShowroomInr = (oldVehicleExShowroomInput.toIntOrNull() ?: 450000).coerceAtLeast(30000)

    val rvsfScrapPayoutInr = (oldExShowroomInr * 0.05).roundToInt()
    val roadTaxRebateInr = if (hasValidRvsfCod) (newVehicleKaRtoInr * 0.25).roundToInt() else 0
    val registrationFeeWaiverInr = if (hasValidRvsfCod) 1500 else 0
    val oemScrappageDiscountInr = if (hasValidRvsfCod && includeOemBonus) {
        (newVehicleExShowroomInr * 0.015).roundToInt().coerceAtMost(25000)
    } else {
        0
    }

    val totalScrappageBenefitInr = rvsfScrapPayoutInr + roadTaxRebateInr + registrationFeeWaiverInr + oemScrappageDiscountInr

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
                    text = "RVSF Scrappage & CoD Tax Rebate",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "Scrap an old vehicle at a Vahan-registered RVSF to stack scrap cash, RTO tax rebate, and OEM discount:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = oldVehicleExShowroomInput,
                onValueChange = { oldVehicleExShowroomInput = it.filter(Char::isDigit) },
                label = { Text("Old Vehicle Original Ex-Showroom Price (₹)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Registered RVSF Certificate of Deposit (CoD)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Required at KA RTO for up to 25% MV tax rebate & reg fee waiver", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hasValidRvsfCod,
                    onCheckedChange = { hasValidRvsfCod = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("OEM Manufacturer Scrappage Top-Up (~1.5%)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Additional showroom discount on submitting CoD copy", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = includeOemBonus,
                    onCheckedChange = { includeOemBonus = it },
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
                    ScrappageRow("RVSF Direct Scrap Value (~5%)", "₹${inrFormat.format(rvsfScrapPayoutInr)}", Color.White)
                    ScrappageRow("KA Road-Tax Rebate (Up to 25%)", "₹${inrFormat.format(roadTaxRebateInr)}", Color(0xFF66BB6A))
                    ScrappageRow("New Reg Fee Waiver + OEM Top-Up", "₹${inrFormat.format(registrationFeeWaiverInr + oemScrappageDiscountInr)}", Color(0xFF90CAF9))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    ScrappageRow("Total Combined Scrappage Savings", "₹${inrFormat.format(totalScrappageBenefitInr)}", Gold)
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
private fun ScrappageRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
