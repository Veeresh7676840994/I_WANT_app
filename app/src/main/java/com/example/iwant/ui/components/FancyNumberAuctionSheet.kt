package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

private enum class FancyNumberTier(
    val label: String,
    val carReserveInr: Int,
    val twoWheelerReserveInr: Int,
    val bidStepInr: Int,
) {
    SUPER_ELITE("Super Elite (0001)", 500000, 100000, 10000),
    VIP_SINGLE_QUAD("VIP Quad / Single (0009, 0786, 9999)", 200000, 50000, 10000),
    REPEATING_1111("Repeating Digits (1111, 5555, 7777)", 100000, 15000, 5000),
    SEMI_FANCY("Semi-Fancy (0100, 1001, 1234, 7007)", 35000, 6000, 5000),
    CHOICE_NUMBER("Choice / Birthdate Combination", 15000, 3000, 1000),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FancyNumberAuctionBottomSheet(
    defaultRtoCode: String = "KA-01 (Koramangala)",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var desiredDigitsInput by remember { mutableStateOf("0007") }
    var selectedTier by remember { mutableStateOf(FancyNumberTier.SEMI_FANCY) }
    var isTwoWheeler by remember { mutableStateOf(false) }
    var competingBidders by remember { mutableIntStateOf(2) }
    var hsrpStandardCompliant by remember { mutableStateOf(true) }

    val nonRefundableRegFeeInr = 1000
    val baseReserveInr = if (isTwoWheeler) {
        selectedTier.twoWheelerReserveInr
    } else {
        selectedTier.carReserveInr
    }

    val estimatedCompetitionPremiumInr = ((competingBidders - 1).coerceAtLeast(0) * selectedTier.bidStepInr * 2)
    val estimatedWinningBidInr = baseReserveInr + estimatedCompetitionPremiumInr
    val balancePayableOnWinInr = (estimatedWinningBidInr - baseReserveInr).coerceAtLeast(0)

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
                    text = "KA Fancy / VIP Number Auction Planner",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$defaultRtoCode • Parivahan Fancy Number EMD, bidding increments & 90-day allotment rules:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = desiredDigitsInput,
                    onValueChange = { desiredDigitsInput = it.filter(Char::isDigit).take(4) },
                    label = { Text("4-Digit Choice (e.g., 0007)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                FilterChip(
                    selected = !isTwoWheeler,
                    onClick = { isTwoWheeler = false },
                    label = { Text("4-Wheeler") },
                )
                FilterChip(
                    selected = isTwoWheeler,
                    onClick = { isTwoWheeler = true },
                    label = { Text("2-Wheeler") },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FancyNumberTier.entries.forEach { tier ->
                    FilterChip(
                        selected = selectedTier == tier,
                        onClick = { selectedTier = tier },
                        label = { Text(tier.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 4, 6).forEach { bidders ->
                    FilterChip(
                        selected = competingBidders == bidders,
                        onClick = { competingBidders = bidders },
                        label = {
                            Text(
                                text = if (bidders == 1) "No Contest (Base Fee)" else "$bidders Bidders",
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
                    Text("Standard Laser-Etched HSRP Plate Only", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Stylized fonts, altered spacing, or custom logos invite BTP fines", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = hsrpStandardCompliant,
                    onCheckedChange = { hsrpStandardCompliant = it },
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
                    FancyNumberMetricRow("Non-Refundable Application Fee", "₹${inrFormat.format(nonRefundableRegFeeInr)}", Color.LightGray)
                    FancyNumberMetricRow("Refundable Reserve / EMD Deposit", "₹${inrFormat.format(baseReserveInr)}", Color(0xFF90CAF9))
                    FancyNumberMetricRow("Est. Balance Payable Within 2–5 Days of Win", "₹${inrFormat.format(balancePayableOnWinInr)}", Color.White)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    FancyNumberMetricRow(
                        label = "Total Estimated Plate Outlay (${desiredDigitsInput.padStart(4, '0')})",
                        value = "₹${inrFormat.format(estimatedWinningBidInr + nonRefundableRegFeeInr)}",
                        valueColor = Gold,
                    )
                    Text(
                        text = "Deadline: Settle balance within 2–5 days of winning & complete Vahan registration within 90 days to prevent forfeiture.",
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = { openParivahanFancyPortal(context) },
                border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Check Live Availability on Parivahan Fancy Portal", color = Color(0xFF90CAF9), fontWeight = FontWeight.Bold)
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
private fun FancyNumberMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openParivahanFancyPortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://fancy.parivahan.gov.in/"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Fancy portal", Toast.LENGTH_SHORT).show()
    }
}
