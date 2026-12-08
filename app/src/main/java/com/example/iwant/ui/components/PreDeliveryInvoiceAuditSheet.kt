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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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

private enum class InvoiceVehicleSegment(
    val label: String,
    val kaTaxRate: Double,
    val baseInsuranceEstimateInr: Int,
) {
    TWO_WHEELER("Two-Wheeler (110–160cc)", 0.125, 6200),
    PETROL_CAR("Petrol / CNG Car (LMV)", 0.173, 28500),
    ELECTRIC_CAR("Electric Vehicle (EV)", 0.0, 24000),
}

private data class DealerInvoiceLineItem(
    val id: String,
    val title: String,
    val detail: String,
    val amountInr: Int,
    val mandatoryOrApproved: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreDeliveryInvoiceAuditBottomSheet(
    vehicleTitle: String = "Pre-Delivery Quotation Audit (BLR)",
    defaultExShowroomInr: Int = 1150000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var segment by remember { mutableStateOf(InvoiceVehicleSegment.PETROL_CAR) }
    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var applyTcsAbove10Lakh by remember { mutableStateOf(true) }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(30000)
    val statutoryRtoTaxInr = (exShowroomInr * segment.kaTaxRate).roundToInt()
    val tcsAmountInr = if (applyTcsAbove10Lakh && exShowroomInr > 1000000) {
        (exShowroomInr * 0.01).roundToInt()
    } else {
        0
    }

    var quoteItems by remember {
        mutableStateOf(
            listOf(
                DealerInvoiceLineItem(
                    id = "inv_ex_showroom",
                    title = "Ex-Showroom Price (OEM Base)",
                    detail = "Core vehicle price before taxes, insurance & optional add-ons",
                    amountInr = defaultExShowroomInr,
                    mandatoryOrApproved = true,
                ),
                DealerInvoiceLineItem(
                    id = "inv_rto_tax",
                    title = "Karnataka Road Tax & Registration Charges",
                    detail = "State registration & lifetime/applicable tax slab",
                    amountInr = (defaultExShowroomInr * 0.173).roundToInt(),
                    mandatoryOrApproved = true,
                ),
                DealerInvoiceLineItem(
                    id = "inv_tcs",
                    title = "1% TCS (Motor Vehicles > ₹10 Lakh Ex-Showroom)",
                    detail = "Tax Collected at Source when ex-showroom crosses ₹10,00,000",
                    amountInr = if (defaultExShowroomInr > 1000000) (defaultExShowroomInr * 0.01).roundToInt() else 0,
                    mandatoryOrApproved = true,
                ),
                DealerInvoiceLineItem(
                    id = "inv_dealer_ins",
                    title = "Dealer-Quoted Motor Insurance Pack",
                    detail = "Compare directly against independent quotes with matching IDV & add-ons",
                    amountInr = 36000,
                    mandatoryOrApproved = true,
                ),
                DealerInvoiceLineItem(
                    id = "inv_coating_acc",
                    title = "Paint Protection / Ceramic Coating & Accessory Kit",
                    detail = "Often optional or available at lower cost outside dealer bundle",
                    amountInr = 16500,
                    mandatoryOrApproved = false,
                ),
            ),
        )
    }

    val syncedItems = remember(quoteItems, exShowroomInr, statutoryRtoTaxInr, tcsAmountInr) {
        quoteItems.map { item ->
            when (item.id) {
                "inv_ex_showroom" -> item.copy(amountInr = exShowroomInr)
                "inv_rto_tax" -> item.copy(amountInr = statutoryRtoTaxInr)
                "inv_tcs" -> item.copy(amountInr = tcsAmountInr)
                else -> item
            }
        }
    }

    val dealerQuotedTotalInr = syncedItems.sumOf { it.amountInr }
    val approvedOnRoadTotalInr = syncedItems.filter { it.mandatoryOrApproved }.sumOf { it.amountInr }
    val trimmedOverchargeInr = (dealerQuotedTotalInr - approvedOnRoadTotalInr).coerceAtLeast(0)
    val approvedCount = syncedItems.count { it.mandatoryOrApproved }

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
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = Gold)
                    Text(
                        text = "Pre-Delivery Quotation Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "-₹${inrFormat.format(trimmedOverchargeInr)}",
                    color = if (trimmedOverchargeInr > 0) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Audit ex-showroom, KA tax, 1% TCS (>₹10L) & optional add-ons ($approvedCount/${syncedItems.size} kept):",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                InvoiceVehicleSegment.entries.forEach { option ->
                    FilterChip(
                        selected = segment == option,
                        onClick = { segment = option },
                        label = { Text(option.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            OutlinedTextField(
                value = exShowroomInput,
                onValueChange = { exShowroomInput = it.filter(Char::isDigit).take(8) },
                label = { Text("Ex-Showroom Price (₹)") },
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
                    Text("Include 1% TCS When Ex-Showroom > ₹10,00,000", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Applies automatically only when ex-showroom exceeds ₹10 lakh", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = applyTcsAbove10Lakh,
                    onCheckedChange = { applyTcsAbove10Lakh = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 180.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(syncedItems, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.mandatoryOrApproved) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.mandatoryOrApproved,
                                onCheckedChange = { checked ->
                                    quoteItems = quoteItems.map {
                                        if (it.id == item.id) it.copy(mandatoryOrApproved = checked) else it
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = "₹${inrFormat.format(item.amountInr)}",
                                color = if (item.mandatoryOrApproved) Gold else Color.Gray,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        }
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
                    InvoiceAuditRow(
                        label = "Approved On-Road Benchmark",
                        value = "₹${inrFormat.format(approvedOnRoadTotalInr)}",
                        valueColor = Gold,
                    )
                    InvoiceAuditRow(
                        label = "Dealer Quoted Total vs. Trimmed Items",
                        value = "₹${inrFormat.format(dealerQuotedTotalInr)} (-₹${inrFormat.format(trimmedOverchargeInr)})",
                        valueColor = if (trimmedOverchargeInr > 0) Color(0xFF66BB6A) else Color.White,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "Buying Tip: Request an itemized proforma invoice separating ex-showroom, RTO tax, TCS, insurance & accessories before disbursing loan/balance funds.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareInvoiceAuditSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        approvedFormatted = inrFormat.format(approvedOnRoadTotalInr),
                        quotedFormatted = inrFormat.format(dealerQuotedTotalInr),
                        trimmedFormatted = inrFormat.format(trimmedOverchargeInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Itemized Quotation Audit", color = Gold, fontWeight = FontWeight.Bold)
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
private fun InvoiceAuditRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareInvoiceAuditSummary(
    context: Context,
    vehicleTitle: String,
    approvedFormatted: String,
    quotedFormatted: String,
    trimmedFormatted: String,
) {
    val summary = """
        I WANT — Pre-Delivery Quotation Audit
        Vehicle: $vehicleTitle
        Dealer Quote: ₹$quotedFormatted | Approved On-Road Benchmark: ₹$approvedFormatted
        Trimmed Optional / Excess Items: ₹$trimmedFormatted
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Quotation Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
