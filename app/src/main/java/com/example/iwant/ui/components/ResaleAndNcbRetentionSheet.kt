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
import androidx.compose.material.icons.rounded.Sell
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

private enum class VehicleConditionGrade(
    val label: String,
    val conditionMultiplier: Double,
) {
    MINT_FULL_OEM_HISTORY("Mint + Full Authorized Service History", 1.04),
    GOOD_CLEAN_RC("Good Condition + Clean Insurance History", 1.00),
    AVERAGE_WEAR_TYRES("Average (Needs Tyres / Minor Bodywork)", 0.92),
    HIGH_ODO_OR_CLAIM_HISTORY("High Odo (>80k km) / Major Claim Record", 0.85),
}

private data class SellerProtectionItem(
    val id: String,
    val title: String,
    val detail: String,
    val ready: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResaleAndNcbRetentionBottomSheet(
    vehicleTitle: String = "Existing Vehicle for Sale / Exchange",
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var originalOnRoadInput by remember { mutableStateOf("1150000") }
    var vehicleAgeYears by remember { mutableIntStateOf(4) }
    var conditionGrade by remember { mutableStateOf(VehicleConditionGrade.GOOD_CLEAN_RC) }
    var dealerExchangeBonusInput by remember { mutableStateOf("35000") }
    var accumulatedNcbPct by remember { mutableIntStateOf(45) }
    var nextCarOdPremiumInput by remember { mutableStateOf("24000") }

    var checklist by remember {
        mutableStateOf(
            listOf(
                SellerProtectionItem(
                    id = "sell_ncb_cert",
                    title = "Request NCB Retention Letter from Current Motor Insurer Before Cancelling OD",
                    detail = "NCB belongs to the owner (not the vehicle) and stays valid for 3 years on your next vehicle",
                    ready = true,
                ),
                SellerProtectionItem(
                    id = "sell_f29_30",
                    title = "Complete Parivahan Form 29 & 30 Aadhaar e-Sign / Receipt Before Final Handover",
                    detail = "Never hand over keys on a blank delivery note without Vahan transfer acknowledgment",
                    ready = true,
                ),
                SellerProtectionItem(
                    id = "sell_fastag_close",
                    title = "Deactivate Old FASTag & Remove Vehicle from mParivahan / MyGate",
                    detail = "Prevents highway toll deductions from your bank wallet after buyer drives away",
                    ready = false,
                ),
            ),
        )
    }

    val originalOnRoadInr = (originalOnRoadInput.toIntOrNull() ?: 1150000).coerceAtLeast(45000)
    val exchangeBonusInr = (dealerExchangeBonusInput.toIntOrNull() ?: 0).coerceAtLeast(0)
    val nextCarOdPremiumInr = (nextCarOdPremiumInput.toIntOrNull() ?: 24000).coerceAtLeast(0)

    val baseResidualRatio = when (vehicleAgeYears) {
        1 -> 0.84
        2 -> 0.74
        3 -> 0.65
        4 -> 0.57
        5 -> 0.50
        6 -> 0.44
        7 -> 0.38
        else -> 0.30
    }

    val directPrivateSaleBenchmarkInr = (originalOnRoadInr * baseResidualRatio * conditionGrade.conditionMultiplier).roundToInt()
    val dealerBaseTradeInOfferInr = (directPrivateSaleBenchmarkInr * 0.85).roundToInt()
    val effectiveExchangePackageInr = dealerBaseTradeInOfferInr + exchangeBonusInr
    val ncbThreeYearTransferSavingsInr = (nextCarOdPremiumInr * (accumulatedNcbPct / 100.0) * 2.5).roundToInt()
    val privateSaleAdvantageInr = directPrivateSaleBenchmarkInr - effectiveExchangePackageInr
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
                    Icon(Icons.Rounded.Sell, contentDescription = null, tint = Gold)
                    Text(
                        text = "Resale Value, Exchange & NCB Guard",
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
                text = "$vehicleTitle • Direct sale vs. dealer exchange spread & NCB transfer savings:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = originalOnRoadInput,
                    onValueChange = { originalOnRoadInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Original On-Road (₹)") },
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
                    value = dealerExchangeBonusInput,
                    onValueChange = { dealerExchangeBonusInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("Exchange Bonus (₹)") },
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
                listOf(2, 4, 6, 8).forEach { yrs ->
                    FilterChip(
                        selected = vehicleAgeYears == yrs,
                        onClick = { vehicleAgeYears = yrs },
                        label = { Text("$yrs Yrs Old", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                VehicleConditionGrade.entries.forEach { grade ->
                    FilterChip(
                        selected = conditionGrade == grade,
                        onClick = { conditionGrade = grade },
                        label = { Text(grade.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(20, 25, 35, 45, 50).forEach { ncb ->
                    FilterChip(
                        selected = accumulatedNcbPct == ncb,
                        onClick = { accumulatedNcbPct = ncb },
                        label = { Text("$ncb% NCB", style = MaterialTheme.typography.labelSmall) },
                    )
                }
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
                    ResaleMetricRow("Direct Private-Party Benchmark (BLR)", "₹${inrFormat.format(directPrivateSaleBenchmarkInr)}", Gold)
                    ResaleMetricRow("Dealer Trade-In + ₹${inrFormat.format(exchangeBonusInr)} Bonus", "₹${inrFormat.format(effectiveExchangePackageInr)}", Color.White)
                    ResaleMetricRow("Retained $accumulatedNcbPct% NCB Discount Value", "+₹${inrFormat.format(ncbThreeYearTransferSavingsInr)}", Color(0xFF66BB6A))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = if (privateSaleAdvantageInr > 0) {
                            "Verdict: Direct sale beats dealer exchange by ~₹${inrFormat.format(privateSaleAdvantageInr)}—demand higher base trade-in valuation."
                        } else {
                            "Verdict: Exchange bonus bridges the trade-in gap—lock valuation in writing with Form 29/30 transfer proof."
                        },
                        color = Color(0xFF90CAF9),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    shareResaleBenchmark(
                        context = context,
                        vehicleTitle = vehicleTitle,
                        privateBenchmarkFormatted = inrFormat.format(directPrivateSaleBenchmarkInr),
                        exchangePackageFormatted = inrFormat.format(effectiveExchangePackageInr),
                        ncbPct = accumulatedNcbPct,
                    )
                },
                border = BorderStroke(1.dp, Gold),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Share Resale & Exchange Valuation Sheet", color = Gold, fontWeight = FontWeight.Bold)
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
private fun ResaleMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun shareResaleBenchmark(
    context: Context,
    vehicleTitle: String,
    privateBenchmarkFormatted: String,
    exchangePackageFormatted: String,
    ncbPct: Int,
) {
    val summary = """
        I WANT — Pre-Owned Valuation & NCB Retention Sheet
        Vehicle: $vehicleTitle
        Bengaluru Private-Party Benchmark: ₹$privateBenchmarkFormatted
        Dealer Trade-In + Exchange Bonus Target: ₹$exchangePackageFormatted
        Insurance NCB to Retain: $ncbPct% (Request NCB Retention Certificate upon sale/cancellation)
        Mandatory Handover Rule: Complete Parivahan Form 29 & 30 transfer acknowledgment before final delivery.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Valuation Sheet via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
