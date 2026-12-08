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

private enum class CancellationTrigger(
    val label: String,
    val permittedDeductionInr: Int,
    val refundSlaDays: Int,
    val buyerRightsNote: String,
) {
    DEALER_DELAY_OR_HIKE(
        label = "Dealer Missed Delivery ETA / Changed Quoted Price",
        permittedDeductionInr = 0,
        refundSlaDays = 7,
        buyerRightsNote = "100% zero-deduction refund mandatory when showroom breaches committed ETA or locked quote.",
    ),
    PRE_INVOICE_BUYER_CANCEL(
        label = "Buyer Cancelled Before Tax Invoice / Vahan Filing",
        permittedDeductionInr = 500,
        refundSlaDays = 14,
        buyerRightsNote = "OEM standard caps admin fee at ₹0–₹500 before invoicing; reject ₹5,000+ dealer penalties.",
    ),
    POST_INVOICE_BEFORE_RTO(
        label = "Cancelled After Invoice Issued (Before RTO Tax Paid)",
        permittedDeductionInr = 2500,
        refundSlaDays = 21,
        buyerRightsNote = "Dealer must issue GST Credit Note; full RTO & insurance amounts remain 100% refundable.",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingCancellationAuditBottomSheet(
    vehicleTitle: String = "Selected Vehicle",
    dealershipName: String = "Bengaluru Dealership",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var tokenPaidInput by remember { mutableStateOf("25000") }
    var bookingDocketInput by remember { mutableStateOf("SOB-BLR-2026-9041") }
    var trigger by remember { mutableStateOf(CancellationTrigger.DEALER_DELAY_OR_HIKE) }
    var paidViaDigitalTrace by remember { mutableStateOf(true) }

    val tokenPaidInr = (tokenPaidInput.toIntOrNull() ?: 25000).coerceAtLeast(1000)
    val netRefundableInr = (tokenPaidInr - trigger.permittedDeductionInr).coerceAtLeast(0)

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
                    text = "Booking Token & Refund SLA Auditor",
                    color = Gold,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Audit cancellation deductions & generate formal OEM refund notice:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            OutlinedTextField(
                value = bookingDocketInput,
                onValueChange = { bookingDocketInput = it.uppercase() },
                label = { Text("OEM Order Booking / SOB Docket Number") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Gold,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                ),
            )

            OutlinedTextField(
                value = tokenPaidInput,
                onValueChange = { tokenPaidInput = it.filter(Char::isDigit) },
                label = { Text("Booking Token Paid (₹)") },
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
                CancellationTrigger.entries.forEach { option ->
                    FilterChip(
                        selected = trigger == option,
                        onClick = { trigger = option },
                        label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Paid via UPI / NEFT / Card (UTR Tracked)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Enables bank chargeback & OEM grievance escalation if SLA lapses", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = paidViaDigitalTrace,
                    onCheckedChange = { paidViaDigitalTrace = it },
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
                    RefundMetricRow("Booking Token Deposited", "₹${inrFormat.format(tokenPaidInr)}", Color.White)
                    RefundMetricRow("Max Permitted Admin Deduction", "-₹${inrFormat.format(trigger.permittedDeductionInr)}", Color(0xFF90CAF9))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    RefundMetricRow(
                        label = "Guaranteed Net Refund (${trigger.refundSlaDays}-Day SLA)",
                        value = "₹${inrFormat.format(netRefundableInr)}",
                        valueColor = Color(0xFF66BB6A),
                    )
                    Text(
                        text = trigger.buyerRightsNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareFormalCancellationNotice(
                        context = context,
                        dealershipName = dealershipName,
                        vehicleTitle = vehicleTitle,
                        bookingDocket = bookingDocketInput,
                        netRefundFormatted = inrFormat.format(netRefundableInr),
                        slaDays = trigger.refundSlaDays,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Send Formal Refund Notice to Dealer / OEM", color = Gold, fontWeight = FontWeight.Bold)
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
private fun RefundMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareFormalCancellationNotice(
    context: Context,
    dealershipName: String,
    vehicleTitle: String,
    bookingDocket: String,
    netRefundFormatted: String,
    slaDays: Int,
) {
    val notice = """
        Booking Cancellation & Refund Request — Docket: $bookingDocket
        Dealership: $dealershipName | Vehicle: $vehicleTitle
        Please cancel the above booking prior to Vahan registration and process the net refund of ₹$netRefundFormatted to my source bank account within $slaDays working days per OEM customer refund guidelines. Kindly share the cancellation acknowledgement and UTR reference.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, notice)
    }
    val chooser = Intent.createChooser(sendIntent, "Send Cancellation Notice via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
