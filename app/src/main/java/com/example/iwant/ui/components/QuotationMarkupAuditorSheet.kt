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

private data class QuotationMarkupAuditorItem(
    val id: String,
    val title: String,
    val detail: String,
    val quotedAmountInr: Int,
    val fairBenchmarkInr: Int,
    val stripOrNegotiate: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuotationMarkupAuditorBottomSheet(
    vehicleTitle: String = "Showroom Pro-Forma Quote (Bengaluru)",
    defaultExShowroomInr: Int = 1250000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var exShowroomInput by remember { mutableStateOf(defaultExShowroomInr.toString()) }
    var kaRoadTaxAndRegInput by remember { mutableStateOf("218000") }
    var includeTcsCreditNote by remember { mutableStateOf(true) }

    var lineItems by remember {
        mutableStateOf(
            listOf(
                QuotationMarkupAuditorItem(
                    id = "qt_handling",
                    title = "Handling / Logistic / Yard PDI Charges",
                    detail = "Prohibited under Supreme Court & MoRTH directives—must be ₹0",
                    quotedAmountInr = 6500,
                    fairBenchmarkInr = 0,
                    stripOrNegotiate = true,
                ),
                QuotationMarkupAuditorItem(
                    id = "qt_insurance",
                    title = "Dealer Insurance (1-Yr OD + 3-Yr TP + Zero-Dep + RTI)",
                    detail = "Buy direct from IRDAI insurer with exact same add-ons & cashless network",
                    quotedAmountInr = 54000,
                    fairBenchmarkInr = 33500,
                    stripOrNegotiate = true,
                ),
                QuotationMarkupAuditorItem(
                    id = "qt_accessories",
                    title = "Essential Accessory Pack (Mats, Mudflaps, Chrome Garnish, Perfume)",
                    detail = "Optional dealer bundle—pick only OEM 3D mats & mudflaps separately",
                    quotedAmountInr = 24500,
                    fairBenchmarkInr = 5500,
                    stripOrNegotiate = true,
                ),
                QuotationMarkupAuditorItem(
                    id = "qt_ext_warranty",
                    title = "Extended Warranty (4th & 5th Year OEM Coverage)",
                    detail = "Worth keeping at official OEM price list (verify zero dealer markup)",
                    quotedAmountInr = 16500,
                    fairBenchmarkInr = 16500,
                    stripOrNegotiate = false,
                ),
            ),
        )
    }

    val exShowroomInr = (exShowroomInput.toIntOrNull() ?: defaultExShowroomInr).coerceAtLeast(50000)
    val rtoTaxInr = (kaRoadTaxAndRegInput.toIntOrNull() ?: 218000).coerceAtLeast(0)
    val tcsOnePercentInr = if (exShowroomInr > 1000000) (exShowroomInr * 0.01).toInt() else 0

    val dealerQuotedOnRoadInr = exShowroomInr + rtoTaxInr + tcsOnePercentInr + lineItems.sumOf { it.quotedAmountInr }
    val auditedCleanOnRoadInr = exShowroomInr + rtoTaxInr + tcsOnePercentInr + lineItems.sumOf {
        if (it.stripOrNegotiate) it.fairBenchmarkInr else it.quotedAmountInr
    }
    val totalSavingsInr = (dealerQuotedOnRoadInr - auditedCleanOnRoadInr).coerceAtLeast(0)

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
                        text = "Showroom Quotation & Markup Audit",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "-₹${inrFormat.format(totalSavingsInr)}",
                    color = if (totalSavingsInr > 0) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Strip illegal handling fees, accessory packs & insurance markups:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = exShowroomInput,
                    onValueChange = { exShowroomInput = it.filter(Char::isDigit).take(8) },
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
                    value = kaRoadTaxAndRegInput,
                    onValueChange = { kaRoadTaxAndRegInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("KA Road Tax + Reg (₹)") },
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
                    Text("Collect Form 27D Certificate for 1% TCS (>₹10L Ex-Showroom)", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("1% TCS (₹${inrFormat.format(tcsOnePercentInr)}) is an Income Tax credit—claimable in your ITR", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = includeTcsCreditNote,
                    onCheckedChange = { includeTcsCreditNote = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 205.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(lineItems, key = { it.id }) { item ->
                    val itemSaving = (item.quotedAmountInr - item.fairBenchmarkInr).coerceAtLeast(0)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.stripOrNegotiate) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.stripOrNegotiate,
                                onCheckedChange = { checked ->
                                    lineItems = lineItems.map {
                                        if (it.id == item.id) it.copy(stripOrNegotiate = checked) else it
                                    }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹${inrFormat.format(item.quotedAmountInr)}",
                                    color = Color.LightGray,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                                if (itemSaving > 0) {
                                    Text(
                                        text = "Save ₹${inrFormat.format(itemSaving)}",
                                        color = if (item.stripOrNegotiate) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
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
                    QuoteMetricRow("Dealer Quoted On-Road (BLR)", "₹${inrFormat.format(dealerQuotedOnRoadInr)}", Color.LightGray)
                    QuoteMetricRow("Audited Clean On-Road Target", "₹${inrFormat.format(auditedCleanOnRoadInr)}", Gold)
                    QuoteMetricRow("Immediate On-Road Cash Saved", "₹${inrFormat.format(totalSavingsInr)}", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = "Tip: Insist on exact Vahan road-tax receipt + Form 20/21 breakup; never pay cash handling charges.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareCleanQuotationCounter(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        quotedFormatted = inrFormat.format(dealerQuotedOnRoadInr),
                        targetFormatted = inrFormat.format(auditedCleanOnRoadInr),
                        savingsFormatted = inrFormat.format(totalSavingsInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Audited Counter-Offer with Dealer", color = Gold, fontWeight = FontWeight.Bold)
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
private fun QuoteMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareCleanQuotationCounter(
    context: Context,
    vehicleTitle: String,
    quotedFormatted: String,
    targetFormatted: String,
    savingsFormatted: String,
) {
    val counterOffer = """
        I WANT — Audited On-Road Quotation Counter-Offer
        Vehicle: $vehicleTitle
        Initial Dealer Quote: ₹$quotedFormatted
        Target Clean On-Road Price: ₹$targetFormatted (Savings: ₹$savingsFormatted)
        Requested Adjustments:
        1. Remove handling / logistic / yard PDI charges (₹0 per MoRTH rules).
        2. Match direct IRDAI Zero-Dep + RTI insurance quote or allow self-arranged policy.
        3. Remove mandatory accessory bundle; invoice only selected OEM accessories.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, counterOffer)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Counter-Offer via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
