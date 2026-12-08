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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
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

private enum class UsedVehicleCategorySegment(
    val label: String,
    val baseReconditioningReserveInr: Int,
    val segmentGuidance: String,
) {
    TWO_WHEELER(
        label = "Used Two-Wheeler (Bike / Scooter)",
        baseReconditioningReserveInr = 4500,
        segmentGuidance = "Match stamped chassis/engine numbers against Smart Card RC, check fork alignment, steering cone play, cold-start smoke, chain/sprocket wear, tyre DOT dates & pending BTP e-challans.",
    ),
    CAR_SUV_LMV(
        label = "Used Car / SUV (LMV)",
        baseReconditioningReserveInr = 18500,
        segmentGuidance = "Pull OEM service-center odometer records, inspect apron/pillar weld seams & underbody rust for flood/accident repairs, run OBD2 fault scan, and verify Vahan hypothecation/NCRB status.",
    ),
}

private enum class UsedSellerChannelType(
    val label: String,
    val priceAdjustmentFactor: Double,
) {
    DIRECT_INDIVIDUAL_OWNER("Direct Individual Owner", 1.00),
    CERTIFIED_DEALER_WARRANTY("Organized Dealer (+Warranty)", 1.06),
    MULTI_OWNER_OR_NO_HISTORY("3rd+ Owner / Partial Service Log", 0.91),
}

private data class UsedInspectionAuditCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val cleared: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsedVehicleAuditBottomSheet(
    vehicleTitle: String = "Used Vehicle Inspection & Valuation (BLR)",
    defaultOriginalExShowroomInr: Int = 950000,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val inrFormat = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("en-IN")) }

    var segment by remember { mutableStateOf(UsedVehicleCategorySegment.CAR_SUV_LMV) }
    var sellerChannel by remember { mutableStateOf(UsedSellerChannelType.DIRECT_INDIVIDUAL_OWNER) }
    var originalExShowroomInput by remember { mutableStateOf(defaultOriginalExShowroomInr.toString()) }
    var sellerAskingPriceInput by remember { mutableStateOf("565000") }
    var vehicleAgeYears by remember { mutableIntStateOf(4) }
    var vahanAndChallanClean by remember { mutableStateOf(true) }

    var checklist by remember {
        mutableStateOf(
            listOf(
                UsedInspectionAuditCheckItem(
                    id = "usd_vahan_chassis_ncrb",
                    title = "Verify Vahan Owner Serial, Chassis/Engine Stamp, NCRB & Zero BTP Challans",
                    detail = "Confirm seller name matches RC & check if active hypothecation requires Form 35 NOC",
                    cleared = true,
                ),
                UsedInspectionAuditCheckItem(
                    id = "usd_odo_service_flood",
                    title = "Cross-Check OEM Service History Odometer, Structural Pillars & Flood Signs",
                    detail = "Inspect seat-rail bolts, seatbelt date tags, spare wheel well & OBD2 error codes",
                    cleared = true,
                ),
                UsedInspectionAuditCheckItem(
                    id = "usd_tyres_insurance_transfer",
                    title = "Budget Tyre/Battery Wear, Form 29/30 Filing & Sec 157 Insurance NCB Diff",
                    detail = "Hold final balance until Vahan Form 29/30 application receipt is generated on handover",
                    cleared = false,
                ),
            ),
        )
    }

    val originalExShowroomInr = (originalExShowroomInput.toIntOrNull() ?: defaultOriginalExShowroomInr).coerceAtLeast(30000)
    val sellerAskingInr = (sellerAskingPriceInput.toIntOrNull() ?: 565000).coerceAtLeast(10000)

    val depreciationRetentionFactor = when {
        vehicleAgeYears <= 1 -> 0.82
        vehicleAgeYears == 2 -> 0.73
        vehicleAgeYears == 3 -> 0.65
        vehicleAgeYears == 4 -> 0.58
        vehicleAgeYears == 5 -> 0.51
        vehicleAgeYears <= 7 -> 0.41
        else -> 0.30
    }
    val benchmarkFairValueInr = (originalExShowroomInr * depreciationRetentionFactor * sellerChannel.priceAdjustmentFactor).roundToInt()
    val effectiveAllInBuyerCostInr = sellerAskingInr + segment.baseReconditioningReserveInr
    val askVsBenchmarkDeltaInr = sellerAskingInr - benchmarkFairValueInr
    val clearedCount = checklist.count { it.cleared }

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
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = Gold)
                    Text(
                        text = "Used Vehicle Audit & Valuation",
                        color = Gold,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "$clearedCount / ${checklist.size} Cleared",
                    color = if (clearedCount == checklist.size && vahanAndChallanClean) Color(0xFF66BB6A) else Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Text(
                text = "$vehicleTitle • Fair-value benchmark, Vahan/chassis check & reconditioning reserve:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodySmall,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UsedVehicleCategorySegment.entries.forEach { item ->
                    FilterChip(
                        selected = segment == item,
                        onClick = { segment = item },
                        label = { Text(item.label.substringBefore(" ("), style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                UsedSellerChannelType.entries.forEach { channel ->
                    FilterChip(
                        selected = sellerChannel == channel,
                        onClick = { sellerChannel = channel },
                        label = { Text(channel.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = originalExShowroomInput,
                    onValueChange = { originalExShowroomInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Orig. Ex-Showroom (₹)") },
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
                    value = sellerAskingPriceInput,
                    onValueChange = { sellerAskingPriceInput = it.filter(Char::isDigit).take(8) },
                    label = { Text("Seller Ask (₹)") },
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
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Vehicle Age:", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                listOf(2, 4, 6, 9).forEach { yrs ->
                    FilterChip(
                        selected = vehicleAgeYears == yrs,
                        onClick = { vehicleAgeYears = yrs },
                        label = { Text("${yrs}y", style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Vahan Owner Record, Lien & BTP Challans Verified", color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("Never pay token advance before checking Vahan status & chassis stamp", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                }
                Switch(
                    checked = vahanAndChallanClean,
                    onCheckedChange = { vahanAndChallanClean = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Gold),
                )
            }

            LazyColumn(
                modifier = Modifier.heightIn(max = 155.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(checklist, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF1B1B1B),
                        border = BorderStroke(
                            1.dp,
                            if (item.cleared) Color(0xFF66BB6A).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f),
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = item.cleared,
                                onCheckedChange = { checked ->
                                    checklist = checklist.map { if (it.id == item.id) it.copy(cleared = checked) else it }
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
                    UsedAuditMetricRow(
                        label = "Fair Valuation ($vehicleAgeYears Yr) vs. Seller Ask",
                        value = "~₹${inrFormat.format(benchmarkFairValueInr)} (${if (askVsBenchmarkDeltaInr <= 0) "Fair / -₹${inrFormat.format(-askVsBenchmarkDeltaInr)}" else "+₹${inrFormat.format(askVsBenchmarkDeltaInr)} Above"})",
                        valueColor = if (askVsBenchmarkDeltaInr <= 15000) Color(0xFF66BB6A) else Color(0xFFFFB74D),
                    )
                    UsedAuditMetricRow(
                        label = "Est. All-In Outlay (+₹${inrFormat.format(segment.baseReconditioningReserveInr)} Service Reserve)",
                        value = "~₹${inrFormat.format(effectiveAllInBuyerCostInr)}",
                        valueColor = Gold,
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.12f))
                    Text(
                        text = segment.segmentGuidance,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = { openVahanKnowYourVehiclePortal(context) },
                    border = BorderStroke(1.dp, Color(0xFF90CAF9)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color(0xFF90CAF9), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Vahan RC Check", color = Color(0xFF90CAF9), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        shareUsedVehicleAudit(
                            context = context,
                            vehicleTitle = vehicleTitle,
                            askingFormatted = inrFormat.format(sellerAskingInr),
                            benchmarkFormatted = inrFormat.format(benchmarkFairValueInr),
                            allInFormatted = inrFormat.format(effectiveAllInBuyerCostInr),
                        )
                    },
                    border = BorderStroke(1.dp, Gold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = Gold, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Audit", color = Gold, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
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
private fun UsedAuditMetricRow(label: String, value: String, valueColor: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(value, color = valueColor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

private fun openVahanKnowYourVehiclePortal(context: Context) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://vahan.parivahan.gov.in/nrservices/faces/user/citizen/citizenlogin.xhtml"))
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    } else {
        Toast.makeText(context, "No browser found to open Parivahan Vahan", Toast.LENGTH_SHORT).show()
    }
}

private fun shareUsedVehicleAudit(
    context: Context,
    vehicleTitle: String,
    askingFormatted: String,
    benchmarkFormatted: String,
    allInFormatted: String,
) {
    val summary = """
        I WANT — Used Vehicle Inspection & Valuation Audit
        Vehicle: $vehicleTitle | Seller Ask: ₹$askingFormatted | Fair Benchmark: ~₹$benchmarkFormatted
        Est. All-In Outlay (With Service Reserve): ~₹$allInFormatted
        Checklist: Verify Vahan RC/lien/challans, OEM service odometer, structural pillars, tyre DOT codes & Form 29/30 filing.
    """.trimIndent()

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, summary)
    }
    val chooser = Intent.createChooser(sendIntent, "Share Used Vehicle Audit via")
    if (chooser.resolveActivity(context.packageManager) != null) {
        context.startActivity(chooser)
    } else {
        Toast.makeText(context, "No messaging or email app found", Toast.LENGTH_SHORT).show()
    }
}
