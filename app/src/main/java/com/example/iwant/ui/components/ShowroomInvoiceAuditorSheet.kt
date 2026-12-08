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
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowroomInvoiceAuditorBottomSheet(
    vehicleTitle: String = "Quoted Vehicle Variant",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var dealerInsuranceQuoteInput by remember { mutableStateOf("54000") }
    var directMarketInsuranceInput by remember { mutableStateOf("31500") }
    var dealerAccessoryPackInput by remember { mutableStateOf("24000") }
    var tcsOrFastagMarkupInput by remember { mutableStateOf("14500") }

    var dropOptionalAccessories by remember { mutableStateOf(true) }
    var buyInsuranceIndependently by remember { mutableStateOf(true) }

    val dealerInsInr = (dealerInsuranceQuoteInput.toIntOrNull() ?: 54000).coerceAtLeast(0)
    val directInsInr = (directMarketInsuranceInput.toIntOrNull() ?: 31500).coerceAtLeast(0)
    val accessoryPackInr = (dealerAccessoryPackInput.toIntOrNull() ?: 24000).coerceAtLeast(0)
    val miscMarkupInr = (tcsOrFastagMarkupInput.toIntOrNull() ?: 14500).coerceAtLeast(0)

    val insuranceSavingsInr = if (buyInsuranceIndependently) {
        (dealerInsInr - directInsInr).coerceAtLeast(0)
    } else {
        0
    }
    val accessorySavingsInr = if (dropOptionalAccessories) accessoryPackInr else 0
    val totalInvoiceTrimInr = insuranceSavingsInr + accessorySavingsInr

    val quotedExtrasTotalInr = dealerInsInr + accessoryPackInr + miscMarkupInr
    val optimizedExtrasTotalInr = (quotedExtrasTotalInr - totalInvoiceTrimInr).coerceAtLeast(0)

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
                Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = Gold)
                Text(
                    text = "Showroom Invoice & Add-On Auditor",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Strip inflated dealer insurance & optional add-on packs:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = dealerInsuranceQuoteInput,
                    onValueChange = { dealerInsuranceQuoteInput = it.filter(Char::isDigit) },
                    label = { Text("Dealer Ins. Quote (₹)") },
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
                    value = directMarketInsuranceInput,
                    onValueChange = { directMarketInsuranceInput = it.filter(Char::isDigit) },
                    label = { Text("Direct Ins. Rate (₹)") },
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
                OutlinedTextField(
                    value = dealerAccessoryPackInput,
                    onValueChange = { dealerAccessoryPackInput = it.filter(Char::isDigit) },
                    label = { Text("Accessory Pack (₹)") },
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
                    value = tcsOrFastagMarkupInput,
                    onValueChange = { tcsOrFastagMarkupInput = it.filter(Char::isDigit) },
                    label = { Text("TCS / Other Fees (₹)") },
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Source Motor Insurance Independently", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Match exact IDV, Zero-Dep, Consumables & Engine cover directly", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = buyInsuranceIndependently,
                    onCheckedChange = { buyInsuranceIndependently = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Decline Mandatory-Framed Accessory Bundles", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Buy floor mats, sunshades, or ceramic coatings separately at fair cost", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = dropOptionalAccessories,
                    onCheckedChange = { dropOptionalAccessories = it },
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
                    InvoiceMetricRow("Quoted Non-RTO Add-Ons & Insurance", "₹${inrFormat.format(quotedExtrasTotalInr)}", Color.White)
                    InvoiceMetricRow("Insurance Markup Saved", "-₹${inrFormat.format(insuranceSavingsInr)}", Color(0xFF66BB6A))
                    InvoiceMetricRow("Optional Accessory Pack Saved", "-₹${inrFormat.format(accessorySavingsInr)}", Color(0xFF90CAF9))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    InvoiceMetricRow("Total Upfront Invoice Savings", "₹${inrFormat.format(totalInvoiceTrimInr)}", Gold)
                    Text(
                        text = "Revised Add-Ons & Insurance Subtotal: ₹${inrFormat.format(optimizedExtrasTotalInr)} (Note: 1% TCS applies on vehicles priced above ₹10 Lakh).",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareRevisedQuoteRequest(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        savingsFormatted = inrFormat.format(totalInvoiceTrimInr),
                        optimizedExtrasFormatted = inrFormat.format(optimizedExtrasTotalInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Revised On-Road Worksheet with Dealer", color = Gold, fontWeight = FontWeight.Bold)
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
private fun InvoiceMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareRevisedQuoteRequest(
    context: Context,
    vehicleTitle: String,
    savingsFormatted: String,
    optimizedExtrasFormatted: String,
) {
    val message = """
        Revised Proforma Worksheet — $vehicleTitle
        Target Upfront Savings (Insurance + Optional Accessories): ₹$savingsFormatted
        Revised Insurance & Extras Target: ₹$optimizedExtrasFormatted
        Please share the ex-showroom discount breakup, statutory KA road tax receipt, and final net on-road payable so we can lock the booking.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message)
    }
    val chooser = Intent.createChooser(sendIntent, "Send Revised Worksheet via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
