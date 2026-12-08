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
import androidx.compose.material.icons.rounded.CurrencyExchange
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

private enum class TradeInConditionTier(
    val label: String,
    val retentionFactor: Double,
    val valuationNote: String,
) {
    MINT_SERVICE_LOG(
        label = "Clean Service Log & Original Paint",
        retentionFactor = 1.00,
        valuationNote = "Full authorized service records, clean body panels & intact HSRP support top-end Bengaluru exchange valuation.",
    ),
    AVERAGE_WEAR(
        label = "Normal City Wear / Minor Scuffs",
        retentionFactor = 0.90,
        valuationNote = "Expect cosmetic/tyre/battery wear deductions; negotiate exchange bonus separately from base vehicle valuation.",
    ),
    HEAVY_REPAIR_OR_CLAIM(
        label = "Panel Repaint / Claim / Pending Work",
        retentionFactor = 0.78,
        valuationNote = "Inspect workshop deductions carefully & compare direct buyer vs. dealership trade-in net proceeds after transfer.",
    ),
}

private data class TradeInAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleTradeInAuditBottomSheet(
    vehicleTitle: String = "Trade-In & Exchange Audit (BLR)",
    defaultBaseValuationInr: Int = 420000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var conditionTier by remember { mutableStateOf(TradeInConditionTier.MINT_SERVICE_LOG) }
    var baseValuationInput by remember { mutableStateOf(defaultBaseValuationInr.toString()) }
    var exchangeBonusInput by remember { mutableStateOf("25000") }
    var deductionsInput by remember { mutableStateOf("8500") }
    var transferReceiptClauseVerified by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                TradeInAuditCheckItem(
                    id = "trd_valuation_bonus_split",
                    title = "Separate Base Trade-In Value From Dealer Exchange Bonus",
                    detail = "Ensure exchange bonus isn't masked by cutting base vehicle valuation",
                    ready = true,
                ),
                TradeInAuditCheckItem(
                    id = "trd_rc_hpt_challan",
                    title = "Verify Original RC, Active Insurance/PUCC, Zero Challans & Lender NOC",
                    detail = "Clear pending BTP e-challans & hypothecation (Form 35) before final handover",
                    ready = true,
                ),
                TradeInAuditCheckItem(
                    id = "trd_form2930_fastag",
                    title = "Log Delivery Receipt, Form 29/30 Intimation & FASTag Closure",
                    detail = "Protect against post-handover traffic challans, tolls, or delayed RC transfer",
                    ready = false,
                ),
            ),
        )
    }

    val rawValuationInr = (baseValuationInput.toIntOrNull() ?: defaultBaseValuationInr).coerceAtLeast(10000)
    val adjustedValuationInr = (rawValuationInr * conditionTier.retentionFactor).roundToInt()
    val exchangeBonusInr = (exchangeBonusInput.toIntOrNull() ?: 25000).coerceAtLeast(0)
    val deductionsInr = (deductionsInput.toIntOrNull() ?: 8500).coerceAtLeast(0)

    val netTradeInCreditInr = (adjustedValuationInr + exchangeBonusInr - deductionsInr).coerceAtLeast(0)
    val netGainVsRawValuationInr = netTradeInCreditInr - rawValuationInr
    val readyCount = checklist.count { it.ready }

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
                    Icon(Icons.Rounded.CurrencyExchange, contentDescription = null, tint = Gold)
                    Text(
                        text = "Trade-In & Exchange Auditor",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$readyCount / ${checklist.size} Ready",
                    color = if (readyCount == checklist.size) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Net exchange credit, deductions & Form 29/30 handover safety:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TradeInConditionTier.entries.forEach { tier ->
                    FilterChip(
                        selected = conditionTier == tier,
                        onClick = { conditionTier = tier },
                        label = { Text(tier.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = baseValuationInput,
                    onValueChange = { baseValuationInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Base Value (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = exchangeBonusInput,
                    onValueChange = { exchangeBonusInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Bonus (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(0.95f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Color.DarkGray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                    ),
                )
                OutlinedTextField(
                    value = deductionsInput,
                    onValueChange = { deductionsInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Deductions (₹)") },
                    singleLine = true,
                    modifier = Modifier.weight(0.95f),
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
                    Text("Stamped Handover Receipt & Transfer Clause", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Records exact handover date, odometer & buyer/dealer transfer responsibility", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = transferReceiptClauseVerified,
                    onCheckedChange = { transferReceiptClauseVerified = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 165.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.ready) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.ready,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(ready = checked) else it }
                                },
                                colors = CheckboxDefaults.colors(checkedColor = Gold, checkmarkColor = Color.Black),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(item.detail, color = Color.Gray, style = MaterialTheme.typography.labelSmall)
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
                    TradeInMetricRow(
                        label = "Estimated Net Trade-In Credit",
                        value = "₹${inrFormat.format(netTradeInCreditInr)}",
                        valueColor = Gold,
                    )
                    TradeInMetricRow(
                        label = "Adjusted Value + Bonus vs. Base Ask",
                        value = "₹${inrFormat.format(adjustedValuationInr)} + ₹${inrFormat.format(exchangeBonusInr)} (${if (netGainVsRawValuationInr >= 0) "+" else ""}₹${inrFormat.format(netGainVsRawValuationInr)} net)",
                        valueColor = if (netGainVsRawValuationInr >= 0) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = conditionTier.valuationNote,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareTradeInSummary(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        netCreditFormatted = inrFormat.format(netTradeInCreditInr),
                        bonusFormatted = inrFormat.format(exchangeBonusInr),
                        deductionsFormatted = inrFormat.format(deductionsInr),
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Trade-In Audit", color = Gold, fontWeight = FontWeight.Bold)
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

private fun shareTradeInSummary(
    context: Context,
    vehicleTitle: String,
    netCreditFormatted: String,
    bonusFormatted: String,
    deductionsFormatted: String,
) {
    val summary = """
        I WANT — Vehicle Trade-In & Exchange Audit
        Vehicle: $vehicleTitle
        Est. Net Trade-In Credit: ₹$netCreditFormatted (Exchange Bonus: ₹$bonusFormatted | Deductions: ₹$deductionsFormatted)
        Checklist: Separate base valuation from exchange bonus, clear challans/HPT, close FASTag & retain handover + Form 29/30 proof.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Trade-In Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
