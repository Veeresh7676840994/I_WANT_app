package com.example.iwant.ui.components

import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapHoriz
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
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradeInAndNcbBottomSheet(
    oldVehicleTitle: String = "Existing Trade-In Vehicle (KA-01)",
    newVehicleOdPremiumInr: Int = 28000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var dealerBaseQuoteInput by remember { mutableStateOf("380000") }
    var oemExchangeBonusInput by remember { mutableStateOf("25000") }
    var currentNcbPercent by remember { mutableIntStateOf(35) }
    var getIndemnityAndDeliveryNote by remember { mutableStateOf(true) }
    var retainNcbCertificate by remember { mutableStateOf(true) }

    val dealerBaseQuoteInr = (dealerBaseQuoteInput.toIntOrNull() ?: 380000).coerceAtLeast(10000)
    val oemExchangeBonusInr = (oemExchangeBonusInput.toIntOrNull() ?: 25000).coerceAtLeast(0)

    val directSaleBenchmarkInr = (dealerBaseQuoteInr * 1.11).roundToInt()
    val totalDealerExchangeValueInr = dealerBaseQuoteInr + oemExchangeBonusInr
    val ncbTransferSavingsOnNewCarInr = if (retainNcbCertificate) {
        (newVehicleOdPremiumInr * (currentNcbPercent / 100.0)).roundToInt()
    } else {
        0
    }
    val effectiveCombinedExchangeBenefitInr = totalDealerExchangeValueInr + ncbTransferSavingsOnNewCarInr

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
                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = Gold)
                Text(
                    text = "Trade-In Value & NCB Retention Audit",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$oldVehicleTitle • Benchmark exchange quote, OEM bonus & NCB transfer:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dealerBaseQuoteInput,
                    onValueChange = { dealerBaseQuoteInput = it.filter(Char::isDigit) },
                    label = { Text("Dealer Base Valuation (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = oemExchangeBonusInput,
                    onValueChange = { oemExchangeBonusInput = it.filter(Char::isDigit) },
                    label = { Text("OEM Exchange Bonus (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0, 20, 25, 35, 50).forEach { ncb ->
                    FilterChip(
                        selected = currentNcbPercent == ncb,
                        onClick = { currentNcbPercent = ncb },
                        label = { Text("$ncb% NCB") },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Request Insurer NCB Retention Letter (Valid 3 Yrs)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Transfers your $currentNcbPercent% OD discount to your new car via Sale Deed + Form 29/30", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = retainNcbCertificate,
                    onCheckedChange = { retainNcbCertificate = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Collect Stamped Delivery Note & Form 29/30 Copy", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Protects seller from BTP challans/accidents until Vahan RC transfer completes", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = getIndemnityAndDeliveryNote,
                    onCheckedChange = { getIndemnityAndDeliveryNote = it },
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
                    TradeInMetricRow("Dealer Exchange + OEM Bonus", "₹${inrFormat.format(totalDealerExchangeValueInr)}", Color.White)
                    TradeInMetricRow("Direct / Online Market Benchmark", "₹${inrFormat.format(directSaleBenchmarkInr)}", Color(0xFF90CAF9))
                    TradeInMetricRow("New Car Insurance NCB Discount ($currentNcbPercent%)", "+₹${inrFormat.format(ncbTransferSavingsOnNewCarInr)}", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    TradeInMetricRow("Total Combined Trade-In + NCB Benefit", "₹${inrFormat.format(effectiveCombinedExchangeBenefitInr)}", Gold)
                    Text(
                        text = if (totalDealerExchangeValueInr >= directSaleBenchmarkInr) {
                            "Strong Deal: Dealer base + OEM bonus beats direct market resale without RC transfer hassle."
                        } else {
                            "Negotiate +₹${inrFormat.format(directSaleBenchmarkInr - totalDealerExchangeValueInr)} extra on base valuation using direct market benchmark."
                        },
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareTradeInChecklist(
                        context = context,
                        vehicleTitle = oldVehicleTitle,
                        totalExchangeFormatted = inrFormat.format(totalDealerExchangeValueInr),
                        ncbPercent = currentNcbPercent,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Trade-In Handover & NCB Checklist", color = Gold, fontWeight = FontWeight.Bold)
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
private fun TradeInMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareTradeInChecklist(
    context: Context,
    vehicleTitle: String,
    totalExchangeFormatted: String,
    ncbPercent: Int,
) {
    val summary = """
        Vehicle Exchange & NCB Transfer Handover — $vehicleTitle
        Agreed Exchange Credit (Incl. OEM Bonus): ₹$totalExchangeFormatted
        Required Handover Documents:
        1. Stamped Dealership Delivery Note with exact date & time
        2. Signed Form 29 (x2), Form 30 & Vahan RC Transfer acknowledgement
        3. Sale Deed + Form 29/30 copy for Insurer $ncbPercent% NCB Retention Certificate
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Exchange Handover Note via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
