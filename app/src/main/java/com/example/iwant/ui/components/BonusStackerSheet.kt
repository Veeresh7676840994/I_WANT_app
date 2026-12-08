package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Redeem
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BonusStackerBottomSheet(
    vehicleTitle: String,
    currentOnRoadInr: Int,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var corporateBonus by remember { mutableStateOf(true) }
    var loyaltyBonus by remember { mutableStateOf(false) }
    var exchangeBonus by remember { mutableStateOf(true) }
    var oldVehicleTradeInInput by remember { mutableStateOf("45000") }

    val corporateAmount = if (corporateBonus) 8000 else 0
    val loyaltyAmount = if (loyaltyBonus) 10000 else 0
    val exchangeBonusAmount = if (exchangeBonus) 15000 else 0
    val oldVehicleValue = if (exchangeBonus) (oldVehicleTradeInInput.toIntOrNull() ?: 0) else 0

    val totalCombinedDeduction = corporateAmount + loyaltyAmount + exchangeBonusAmount + oldVehicleValue
    val effectiveNetPayableInr = (currentOnRoadInr - totalCombinedDeduction).coerceAtLeast(0)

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
                Icon(Icons.Rounded.Redeem, contentDescription = null, tint = Gold)
                Text(
                    text = "Corporate, Loyalty & Exchange Stacker",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Check stackable manufacturer schemes before final billing:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            BonusToggleItem(
                title = "Bengaluru IT / MNC Corporate Bonus (+₹8,000)",
                subtitle = "Requires company email verification or employee ID copy",
                checked = corporateBonus,
                onCheckedChange = { corporateBonus = it },
            )

            BonusToggleItem(
                title = "Existing Brand Loyalty Bonus (+₹10,000)",
                subtitle = "Requires existing RC copy in buyer or immediate family name",
                checked = loyaltyBonus,
                onCheckedChange = { loyaltyBonus = it },
            )

            BonusToggleItem(
                title = "Old Vehicle Exchange Bonus (+₹15,000)",
                subtitle = "Additional manufacturer top-up over your old vehicle valuation",
                checked = exchangeBonus,
                onCheckedChange = { exchangeBonus = it },
            )

            if (exchangeBonus) {
                OutlinedTextField(
                    value = oldVehicleTradeInInput,
                    onValueChange = { oldVehicleTradeInInput = it.filter(Char::isDigit) },
                    label = { Text("Estimated Old Bike / Car Trade-In Value (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF1B1B1B),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BonusSummaryRow("Quoted On-Road Price", "₹${inrFormat.format(currentOnRoadInr)}", Color.White)
                    BonusSummaryRow(
                        label = "Stacked Bonuses + Trade-In",
                        value = "-₹${inrFormat.format(totalCombinedDeduction)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    BonusSummaryRow("Effective Net Outflow", "₹${inrFormat.format(effectiveNetPayableInr)}", Gold)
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
private fun BonusToggleItem(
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
private fun BonusSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
