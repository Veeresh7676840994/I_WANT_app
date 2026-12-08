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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iwant.ui.theme.Gold
import java.text.NumberFormat
import java.util.Locale

private data class QuotationAuditLine(
    val id: String,
    val title: String,
    val detail: String,
    val amountInr: Int,
    val negotiableOrInflated: Boolean,
    val keepInFinalQuote: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceAndAccessoryAuditBottomSheet(
    vehicleTitle: String = "Shortlisted Car Quotation",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var exShowroomInput by remember { mutableStateOf("1250000") }
    var kaRtoTaxInput by remember { mutableStateOf("235875") }

    var quotationLines by remember {
        mutableStateOf(
            listOf(
                QuotationAuditLine(
                    id = "inv_handling",
                    title = "Dealer Logistics / Incidental / RTO Agent Fee",
                    detail = "Often padded above actual Vahan fee; negotiate to ₹0 or actual receipt cost",
                    amountInr = 14500,
                    negotiableOrInflated = true,
                    keepInFinalQuote = false,
                ),
                QuotationAuditLine(
                    id = "inv_acc_pack",
                    title = "Mandatory Dealer Accessory Pack (Floor Mats / Mudflaps / Scuff)",
                    detail = "Compare against OEM catalogue & external detailing/accessory pricing",
                    amountInr = 18000,
                    negotiableOrInflated = true,
                    keepInFinalQuote = false,
                ),
                QuotationAuditLine(
                    id = "inv_coating",
                    title = "Ceramic / Teflon / Anti-Rust Underbody Coating Package",
                    detail = "Frequently marked up 2x–3x at showroom; optional unless negotiated free",
                    amountInr = 16000,
                    negotiableOrInflated = true,
                    keepInFinalQuote = false,
                ),
                QuotationAuditLine(
                    id = "inv_ext_warr",
                    title = "OEM Extended Warranty (4th + 5th Yr) & RSA Cover",
                    detail = "High value for electronics/sensors/gearbox—verify official OEM price list",
                    amountInr = 15500,
                    negotiableOrInflated = false,
                    keepInFinalQuote = true,
                ),
                QuotationAuditLine(
                    id = "inv_fastag",
                    title = "NHAI FASTag & Hypothecation / Smart Card Statutory Charges",
                    detail = "Verify exact Vahan receipt & bank hypothecation charge",
                    amountInr = 1500,
                    negotiableOrInflated = false,
                    keepInFinalQuote = true,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: 1250000).coerceAtLeast(50000)
    val rtoTaxInr = (kaRtoTaxInput.toIntOrNull() ?: 235875).coerceAtLeast(0)

    val initialQuoteTotalInr = exShowroomInr + rtoTaxInr + quotationLines.sumOf { it.amountInr }
    val auditedQuoteTotalInr = exShowroomInr + rtoTaxInr + quotationLines.filter { it.keepInFinalQuote }.sumOf { it.amountInr }
    val totalSavingsTrimmedInr = (initialQuoteTotalInr - auditedQuoteTotalInr).coerceAtLeast(0)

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
                        text = "Quotation & Accessory Auditor",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "-₹${inrFormat.format(totalSavingsTrimmedInr)}",
                    color = if (totalSavingsTrimmedInr > 0) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Toggle optional charges to audit dealer markup before final billing:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = exShowroomInput,
                    onValueChange = { exShowroomInput = it.filter(Char::isDigit) },
                    label = { Text("Ex-Showroom (₹)") },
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
                    value = kaRtoTaxInput,
                    onValueChange = { kaRtoTaxInput = it.filter(Char::isDigit) },
                    label = { Text("KA RTO Tax (₹)") },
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

            LazyColumn(
                modifier = Modifier.heightIn(max = 220.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(quotationLines, key = { it.id }) { line ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            when {
                                line.keepInFinalQuote -> Color(0xFF66BB6A).copy(alpha = 0.55f)
                                line.negotiableOrInflated -> Color(0xFFFFB74D).copy(alpha = 0.45f)
                                else -> Color.White.copy(alpha = 0.08f)
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = line.keepInFinalQuote,
                                onCheckedChange = { checked ->
                                    quotationLines = quotationLines.map {
                                        if (it.id == line.id) it.copy(keepInFinalQuote = checked) else it
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(line.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(line.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                text = "₹${inrFormat.format(line.amountInr)}",
                                color = if (line.keepInFinalQuote) Gold else Color.LightGray,
                                style = MaterialTheme.typography.labelMedium,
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
                    InvoiceMetricRow("Initial Dealer Quotation Total", "₹${inrFormat.format(initialQuoteTotalInr)}", Color.LightGray)
                    InvoiceMetricRow("Audited Target On-Road Total", "₹${inrFormat.format(auditedQuoteTotalInr)}", Gold)
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    InvoiceMetricRow("Trimmed / Negotiable Markup Saved", "₹${inrFormat.format(totalSavingsTrimmedInr)}", Color(0xFF66BB6A))
                }
            }

            OutlinedButton(
                onClick = {
                    shareQuotationAudit(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        initialTotalFormatted = inrFormat.format(initialQuoteTotalInr),
                        auditedTotalFormatted = inrFormat.format(auditedQuoteTotalInr),
                        savedFormatted = inrFormat.format(totalSavingsTrimmedInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Audited Quotation Counter-Sheet", color = Gold, fontWeight = FontWeight.Bold)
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

private fun shareQuotationAudit(
    context: Context,
    vehicleTitle: String,
    initialTotalFormatted: String,
    auditedTotalFormatted: String,
    savedFormatted: String,
) {
    val text = """
        I WANT — Dealership Quotation Audit
        Vehicle: $vehicleTitle
        Initial Dealer Quote: ₹$initialTotalFormatted
        Audited Target Total: ₹$auditedTotalFormatted
        Potential Markup Trimmed: ₹$savedFormatted
        Request: Itemize statutory Vahan/RTO receipts separately and remove unrequested add-ons/handling markups.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Quotation Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
