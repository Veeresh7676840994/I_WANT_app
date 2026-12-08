package com.example.iwant.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ConfirmationNumber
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

private enum class KaNumberTier(
    val label: String,
    val examples: String,
    val fourWheelerReserveInr: Int,
    val twoWheelerReserveInr: Int,
) {
    STANDARD_RANDOM("Standard Running Series", "Auto-allotted by KA RTO", 0, 0),
    SEMI_CHOICE("Semi-Choice Pattern", "e.g., 0101, 0202, 5005, 5500", 15000, 3000),
    POPULAR_DOUBLE("Double / Sequential Choice", "e.g., 0011, 0789, 1001, 1234, 9009", 40000, 6000),
    QUAD_REPEAT("Quadruple Repeating Digits", "e.g., 1111, 4444, 7777, 8888", 100000, 15000),
    ELITE_9999("Elite Heritage Digits", "e.g., 0009, 0786, 0999, 9999", 200000, 50000),
    SUPER_ELITE_0001("Super Elite 0001", "0001 (Competitive Auction Base)", 500000, 100000),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FancyNumberAndHsrpSheet(
    vehicleTitle: String,
    isTwoWheeler: Boolean = false,
    onDismiss: () -> Unit,
) {
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var selectedTier by remember { mutableStateOf(KaNumberTier.STANDARD_RANDOM) }
    var rtoCodeInput by remember { mutableStateOf("KA-01 (Koramangala)") }

    val officialHsrpFeeInr = if (isTwoWheeler) 420 else 720
    val numberReserveFeeInr = if (isTwoWheeler) {
        selectedTier.twoWheelerReserveInr
    } else {
        selectedTier.fourWheelerReserveInr
    }
    val totalPlateAndChoiceOutflowInr = officialHsrpFeeInr + numberReserveFeeInr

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
                Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = Gold)
                Text(
                    text = "KA Choice Number & HSRP Verifier",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Verify official Karnataka plate & choice number reserve slabs:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = rtoCodeInput,
                onValueChange = { rtoCodeInput = it },
                label = { Text("Bengaluru RTO Jurisdiction (e.g., KA-01, KA-03, KA-05, KA-51, KA-53)") },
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
                KaNumberTier.entries.forEach { tier ->
                    val fee = if (isTwoWheeler) tier.twoWheelerReserveInr else tier.fourWheelerReserveInr
                    FilterChip(
                        selected = selectedTier == tier,
                        onClick = { selectedTier = tier },
                        label = {
                            Text(
                                text = if (fee == 0) "${tier.label} (₹0)" else "${tier.label} (₹${inrFormat.format(fee)}+)",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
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
                    PlateSummaryRow("Selected Series Examples", selectedTier.examples, Color.LightGray)
                    PlateSummaryRow("Official Choice Number Reserve", "₹${inrFormat.format(numberReserveFeeInr)}", Gold)
                    PlateSummaryRow("Mandatory HSRP + 3rd Sticker", "₹${inrFormat.format(officialHsrpFeeInr)}", Color(0xFF90CAF9))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    PlateSummaryRow("Total Official Plate Cost", "₹${inrFormat.format(totalPlateAndChoiceOutflowInr)}", Color(0xFF66BB6A))
                    Text(
                        text = "Rule: Dealer must pre-fit HSRP before delivery; choice allotment letters stay valid for 90 days.",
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
private fun PlateSummaryRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}
